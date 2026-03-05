package com.api.remitGuru.webapi.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.json.JSONArray;
import org.json.JSONObject;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.IFRIntegrations;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.WiseIntegrations;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.TransactionReconciliationController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.IntegrationsRequestDTO;
import com.api.remitGuru.webapi.entity.LoginRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.SenderAccountAddRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;



public class IntegrationService {

	public RemitAPIResponseDTO createWebhookSubscriptions(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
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
		
		siteValidation.checkMandatoryTxtbox("webhookName", "webhookName", remitAPIReqDTO.getWebhookName());
		siteValidation.checkSpaceValueEntered("webhookName", "webhookName", remitAPIReqDTO.getWebhookName());

		siteValidation.checkMandatoryTxtbox("triggerOn", "triggerOn", remitAPIReqDTO.getTriggerOn());
		siteValidation.checkSpaceValueEntered("triggerOn", "triggerOn", remitAPIReqDTO.getTriggerOn());
		
		siteValidation.checkMandatoryTxtbox("redirectUrl", "redirectUrl", remitAPIReqDTO.getRedirectUrl());
		siteValidation.checkSpaceValueEntered("redirectUrl", "redirectUrl", remitAPIReqDTO.getRedirectUrl());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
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
		WiseIntegrations wiseIntg = new WiseIntegrations();
		
		try 
		{
			resultMap = wiseIntg.createWebhookSubscription(remitAPIReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling createWebhookSubscription ", "IntegrationService.java","createWebhookSubscriptions_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0 && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage((resultMap.containsKey("id") ? (String)resultMap.get("id") : "").trim());
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage((resultMap.containsKey("responseData") ? (String)resultMap.get("responseData") : "Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO get_kyc_review_id(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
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
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIReqDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", remitAPIReqDTO.getUserId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
			
		TransactionQueriesController txnQryCntrl = new TransactionQueriesController();
			
		try
		{
			ArrayList userDetails = txnQryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(),"", remitAPIReqDTO.getRgtn());
		
			if(null != userDetails && userDetails.size() > 0)
			{
				String [] temp = (String []) userDetails.get(0);
				
				remitAPIReqDTO.setLoginId((temp[150] == null ? "" : temp[150]).trim());				
				remitAPIReqDTO.setProfileId((temp[197] == null ? "" : temp[197]).trim());
				remitAPIReqDTO.setRegistrationCode((temp[198] == null ? "" : temp[198]).trim());
				remitAPIReqDTO.setTransferId((temp[99] == null ? "" : temp[99]).trim());
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getSenderDetails ", "IntegrationService.java","get_kyc_review_id_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if("".equals((remitAPIReqDTO.getTransferId() == null ? "" : remitAPIReqDTO.getTransferId()).trim()))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setMessage("Invalid data");
			
			return remitAPIResDTO;
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		WiseIntegrations wiseIntg = new WiseIntegrations();
		ArrayList tokenDetails = new ArrayList();
		
		tokenDetails.add(remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId());
		tokenDetails.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
		tokenDetails.add(remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId());
		tokenDetails.add(remitAPIReqDTO.getRegistrationCode() == null ? "" : remitAPIReqDTO.getRegistrationCode());
		
		try 
		{
			resultMap = wiseIntg.getUsertToken(tokenDetails);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getUsertToken ", "IntegrationService.java","get_kyc_review_id_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			String access_token = resultMap.containsKey("access_token") ? (String)resultMap.get("access_token") : "";
			remitAPIReqDTO.setAccessToken(access_token.trim());
			
			if(!"".equals(access_token))
			{				
				try 
				{
					resultMap = new HashMap<String, String>();	
					
					resultMap = wiseIntg.getKycReviewId(remitAPIReqDTO);
					
					if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
					{
						remitAPIResDTO.setStatus("S");
						remitAPIResDTO.setMessage((resultMap.containsKey("apiStatus") ? (String)resultMap.get("apiStatus") : "").trim());
						remitAPIResDTO.setToken((resultMap.containsKey("id") ? (String)resultMap.get("id") : "").trim());
					}
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in calling getKycReviewId ", "IntegrationService.java","get_kyc_review_id_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage((resultMap.containsKey("error") ? (String)resultMap.get("error") : "Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}

	public UserDataListResponseDTO wiseKycReviews(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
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
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIReqDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", remitAPIReqDTO.getUserId());
		
		//siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		
		if(!"".equals(remitAPIReqDTO.getRgtn() == null ? "" : remitAPIReqDTO.getRgtn()))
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		TransactionQueriesController txnQryCntrl = new TransactionQueriesController();
		WiseIntegrationsController wiseIntgCntrl = new WiseIntegrationsController();
		String apiStatus = "", kycCount = "";
		
		ArrayList userData = new ArrayList();
		ArrayList userLists = new ArrayList();
		
		userData.add(remitAPIReqDTO.getGroupId().trim());
		userData.add(remitAPIReqDTO.getUserId().trim());
		userData.add("webhookData");
		userData.add(remitAPIReqDTO.getRgtn().trim());
		
		try
		{
			userLists = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling method webhookData getWiseWebhookKycReview : ", "IntegrationService.java", "wiseKycReviews_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
				
		if(null != userLists && userLists.size() > 0)
		{
			String [] temp = (String []) userLists.get(0);
			
			remitAPIReqDTO.setKycReviewId((temp[0] == null ? "" : temp[0]).trim());
			remitAPIReqDTO.setProfileId((temp[2] == null ? "" : temp[2]).trim());
			remitAPIReqDTO.setRegistrationCode((temp[3] == null ? "" : temp[3]).trim());
			remitAPIReqDTO.setLoginId((temp[4] == null ? "" : temp[4]).trim());
			apiStatus = (temp[1] == null ? "" : temp[1]).trim();
			kycCount = (temp[5] == null ? "0" : temp[5]).trim();
		}
		
		Logger.log("remitAPIReqDTO.getKycReviewId() : " + remitAPIReqDTO.getKycReviewId() + " :: getProfileId : " + remitAPIReqDTO.getProfileId() + " :: getRegistrationCode : " + remitAPIReqDTO.getRegistrationCode() + " :: getLoginId : " + remitAPIReqDTO.getLoginId() + " :: apiStatus : " + apiStatus + " :: kycCount : " + kycCount + " :: userId : " + remitAPIReqDTO.getUserId(), "IntegrationService.java","wiseKycReviews_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		if(!"".equals(kycCount) && Integer.valueOf(kycCount) > 3)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Kyc count limit exceeded.");
			
			return remitAPIResDTO;
		}
		
		if(!"".equals(apiStatus) && !"WAITING_CUSTOMER_INPUT".equalsIgnoreCase(apiStatus))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(apiStatus);
			
			return remitAPIResDTO;
		}
		
		if(!"".equals(apiStatus) && "CHECKCALL".equalsIgnoreCase(remitAPIReqDTO.getRequestType()))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(apiStatus);
			
			return remitAPIResDTO;
		}
		
		if(!"".equals(remitAPIReqDTO.getRgtn() == null ? "" : remitAPIReqDTO.getRgtn()))
		{
			try
			{
				ArrayList userDetails = txnQryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(),"", remitAPIReqDTO.getRgtn());
			
				if(null != userDetails && userDetails.size() > 0)
				{
					String [] temp = (String []) userDetails.get(0);
					
					remitAPIReqDTO.setLoginId((temp[150] == null ? "" : temp[150]).trim());				
					remitAPIReqDTO.setProfileId((temp[197] == null ? "" : temp[197]).trim());
					remitAPIReqDTO.setRegistrationCode((temp[198] == null ? "" : temp[198]).trim());
					remitAPIReqDTO.setTransferId((temp[99] == null ? "" : temp[99]).trim());
				}
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling getTransactionDtl ", "IntegrationService.java","wiseKycReviews_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if("".equals((remitAPIReqDTO.getTransferId() == null ? "" : remitAPIReqDTO.getTransferId()).trim()))
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setMessage("Invalid data");
				
				return remitAPIResDTO;
			}
		}
		else if("".equals(apiStatus))
		{
			userData = new ArrayList();
			userLists = new ArrayList();
			
			userData.add(remitAPIReqDTO.getGroupId().trim());
			userData.add(remitAPIReqDTO.getUserId().trim());
			userData.add("sender");
			
			try
			{
				userLists = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
				
				if(null != userLists && userLists.size() > 0)
				{
					String [] temp = (String []) userLists.get(0);
					
					remitAPIReqDTO.setLoginId((temp[0] == null ? "" : temp[0]).trim());				
					remitAPIReqDTO.setProfileId((temp[1] == null ? "" : temp[1]).trim());
					remitAPIReqDTO.setRegistrationCode((temp[2] == null ? "" : temp[2]).trim());
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling method getWiseWebhookKycReview : ", "IntegrationService.java", "wiseKycReviews_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}			
		}
			
		if("".equals((remitAPIReqDTO.getRegistrationCode() == null ? "" : remitAPIReqDTO.getRegistrationCode()).trim()))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setMessage("Registartion code not found.");
			
			return remitAPIResDTO;
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		WiseIntegrations wiseIntg = new WiseIntegrations();
		ArrayList tokenDetails = new ArrayList();
		
		tokenDetails.add(remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId());
		tokenDetails.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
		tokenDetails.add(remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId());
		tokenDetails.add(remitAPIReqDTO.getRegistrationCode() == null ? "" : remitAPIReqDTO.getRegistrationCode());
		
		try 
		{
			resultMap = wiseIntg.getUsertToken(tokenDetails);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getUsertToken ", "IntegrationService.java","wiseKycReviews_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			String access_token = resultMap.containsKey("access_token") ? (String)resultMap.get("access_token") : "";
			remitAPIReqDTO.setAccessToken(access_token.trim());
						
			if(!"".equals(access_token))
			{	
				wiseIntgCntrl = new WiseIntegrationsController();
				ArrayList dataList = new ArrayList();
				
				String kycStatus = "";
				
				if("".equals(remitAPIReqDTO.getKycReviewId() == null ? "" : remitAPIReqDTO.getKycReviewId()))
				{
					try
					{
						userData = new ArrayList();
						
						userData.add(remitAPIReqDTO.getGroupId());
						userData.add(remitAPIReqDTO.getUserId());
						userData.add(remitAPIReqDTO.getRgtn());
						
						//dataList = wiseIntgCntrl.getWebhookKycReviewDtls(userData);					
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in calling getWebhookKycReviewDtls ", "IntegrationService.java","wiseKycReviews_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
					
					if(null != dataList && dataList.size() > 0)
					{
						String [] temp = (String []) dataList.get(0);
						
						remitAPIReqDTO.setKycReviewId((temp[0] == null ? "" : temp[0]).trim());
					}
					else
					{
						try 
						{
							resultMap = new HashMap<String, String>();	
							
							resultMap = wiseIntg.getKycReviewId(remitAPIReqDTO);
							
							if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
							{
								kycStatus = ((resultMap.containsKey("kycStatus") ? (String)resultMap.get("kycStatus") : "").trim());
								remitAPIReqDTO.setKycReviewId("");
										
								if("WAITING_CUSTOMER_INPUT".equalsIgnoreCase((resultMap.containsKey("kycStatus") ? (String)resultMap.get("kycStatus") : "")))
									remitAPIReqDTO.setKycReviewId((resultMap.containsKey("id") ? (String)resultMap.get("id") : "").trim());
								
								if(!"".equals(kycStatus.trim()))
								{
									//update kyc state in workflowpage column of table TransactionStatusDetails
									try
									{
										TransactionReconciliationController txnCntrl = new TransactionReconciliationController();
										
										int updRes = txnCntrl.updateTransactionQueueName(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getRgtn(), "TransactionReconciliation",kycStatus.trim());							
									}
									catch(Throwable t)
									{
										Logger.log("Error while calling updateTransactionQueueName method in id", "IntegrationService.java", "wiseKycReviews_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
									}
								}
							
								if(!"".equals(kycStatus == null ? "" : kycStatus) && "CHECKCALL".equalsIgnoreCase(remitAPIReqDTO.getRequestType()))
								{
									remitAPIResDTO.setStatus("S");
									remitAPIResDTO.setMessage(kycStatus);
									
									return remitAPIResDTO;
								}
							}
						} 
						catch(Throwable t)
						{	
							Logger.log("4003 Error in calling getKycReviewId ", "IntegrationService.java","wiseKycReviews_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
						}
					}
				}
				
				if(!"".equals(remitAPIReqDTO.getKycReviewId() == null ? "" : remitAPIReqDTO.getKycReviewId()))
				{
					try 
					{
						resultMap = new HashMap<String, String>();	
						
						resultMap = wiseIntg.kycReviewCheck(remitAPIReqDTO);
						
						if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
						{
							Map<String, String> userMap = new HashMap<String, String>();
							String isKycReq = "FALSE";
							
							if("WAITING_CUSTOMER_INPUT".equalsIgnoreCase((resultMap.containsKey("apiStatus") ? (String)resultMap.get("apiStatus") : "")))
								isKycReq = "TRUE";
							
							if("false".equalsIgnoreCase((resultMap.containsKey("findData") ? (String)resultMap.get("findData") : "")))
								isKycReq = "FALSE";
							
							userMap.put("redirectUrl", (resultMap.containsKey("urlLink") ? (String)resultMap.get("urlLink") : ""));
							userMap.put("expiresAt", (resultMap.containsKey("expiresAt") ? (String)resultMap.get("expiresAt") : ""));
							userMap.put("status", (resultMap.containsKey("apiStatus") ? (String)resultMap.get("apiStatus") : ""));
							userMap.put("kyc_review_id", remitAPIReqDTO.getKycReviewId().trim());
							userMap.put("kyc_review_check_id", (resultMap.containsKey("id") ? (String)resultMap.get("id") : ""));
							userMap.put("transfer_id", (resultMap.containsKey("transferId") ? (String)resultMap.get("transferId") : ""));
							userMap.put("isKycReuired", isKycReq);
																  
							userList.add(userMap);
							
							remitAPIResDTO.setStatus("S");
							remitAPIResDTO.setMessage("PENDING");
							remitAPIResDTO.setResponseData(userList);
							
							if(!"".equals((resultMap.containsKey("apiStatus") ? (String)resultMap.get("apiStatus") : "").trim()))
							{
								//update kyc state in workflowpage column of table TransactionStatusDetails
								try
								{
									TransactionReconciliationController txnCntrl = new TransactionReconciliationController();
									
									int updRes = txnCntrl.updateTransactionQueueName(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getRgtn(), "TransactionReconciliation",(resultMap.containsKey("apiStatus") ? (String)resultMap.get("apiStatus") : "").trim());							
								}
								catch(Throwable t)
								{
									Logger.log("Error while calling updateTransactionQueueName method", "IntegrationService.java", "wiseKycReviews_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
								}
							}
						}
						else
						{
							remitAPIResDTO.setStatus("F");
							remitAPIResDTO.setErrorMessage("Failed in getting link.");
						}
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in calling getKycReviewId ", "IntegrationService.java","wiseKycReviews_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				else
				{
					if(!"".equals(kycStatus))
					{
						remitAPIResDTO.setStatus("S");
						remitAPIResDTO.setMessage(kycStatus);
					}
					else
					{
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorMessage(("Error in getting review id, please try again later.").trim());
					}
				}
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage((resultMap.containsKey("error") ? (String)resultMap.get("error") : "Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO getKycReviewStateChange(String requestData) 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		IntegrationsRequestDTO remitAPIReqDTO = new IntegrationsRequestDTO();
		remitAPIReqDTO.setGroupId("SCB");
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();	

		ArrayList<String> reqData = new ArrayList<String>();
		Map<String,String> resultHM = null;
		String triggerReferences = "";
		
		if(null != requestData && !"".equals(requestData))
		{
			Logger.log("======================getKycReviewStateChange starts========================" + requestData, "IntegrationService.java", "getKycReviewStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			try
			{
				reqData = new ArrayList<String>();
				reqData.add(requestData);			
				resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("resultHM : " + resultHM, "IntegrationService.java", "getKycReviewStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(null != resultHM)
				{
					String data = (resultHM.containsKey("data") ? (String)resultHM.get("data") : "").trim();
					String subscription_id = (resultHM.containsKey("subscription_id") ? (String)resultHM.get("subscription_id") : "").trim();
					String event_type = (resultHM.containsKey("event_type") ? (String)resultHM.get("event_type") : "").trim();

					Logger.log("data : " + data + "\n subscription_id : " + subscription_id + " :: event_type :: " + event_type, "IntegrationService.java", "getKycReviewStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					remitAPIReqDTO.setSubscription_id(subscription_id);
					remitAPIReqDTO.setWebhookName(event_type);
					
					if(!"".equals(data == null ? "" : data))
					{
						reqData = new ArrayList<String>();
						reqData.add(data);			
						resultHM = trjsonp.readJSONRequestData(reqData);	
						
						Logger.log("resultHM 1 : " + resultHM, "IntegrationService.java", "getKycReviewStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
						if(null != resultHM)
						{
							String resource = (resultHM.containsKey("resource") ? (String)resultHM.get("resource") : "").trim();
							
							Logger.log("resource : " + resource, "IntegrationService.java", "getKycReviewStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
							
							if(!"".equals(resource == null ? "" : resource))
							{
								reqData = new ArrayList<String>();
								reqData.add(resource);			
								resultHM = trjsonp.readJSONRequestData(reqData);	
								
								if(null != resultHM)
								{
									String id = (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
									String state = (resultHM.containsKey("state") ? (String)resultHM.get("state") : "").trim();
									String profileId = (resultHM.containsKey("profileId") ? (String)resultHM.get("profileId") : "").trim();
									triggerReferences = (resultHM.containsKey("triggerReferences") ? (String)resultHM.get("triggerReferences") : "").trim();
									
									Logger.log("id : " + id + " :: state : " + state + " :: profileId : " + profileId + " :: triggerReferences : " + triggerReferences, "IntegrationService.java", "getKycReviewStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
									
									remitAPIReqDTO.setKycReviewId(id);
									remitAPIReqDTO.setProfileId(profileId);
									remitAPIReqDTO.setState(state);
								}
							}
						}
					}					
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while parsing response : " + requestData, "IntegrationService.java", "getKycReviewStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		if(!"".equals(triggerReferences) && triggerReferences.startsWith("["))
		{
			try
			{
				org.json.JSONArray arrJson1 = new org.json.JSONArray(triggerReferences.trim());
				
				for (int j=0; j<arrJson1.length(); j++) //arrJson.length()
				{
					String jsonData1 = String.valueOf(arrJson1.get(j));
					
					Logger.log("jsonData1 : " + jsonData1, "IntegrationService.java", "getKycReviewStateChange_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
					
					reqData = new ArrayList<String>();			
					reqData.add(jsonData1);			
					resultHM = trjsonp.readJSONRequestData(reqData);
					
					if(null != resultHM)
					{
						String type = (resultHM.containsKey("type") ? (String)resultHM.get("type") : "").trim();
						String triggerData = (resultHM.containsKey("triggerData") ? (String)resultHM.get("triggerData") : "").trim();
						
						Logger.log("type : " + type + " : triggerData : " + triggerData, "IntegrationService.java", "getKycReviewStateChange_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
						
						if(null != triggerData && !"".equals(triggerData) && "TRANSFER".equalsIgnoreCase(type))
						{
							reqData = new ArrayList<String>();			
							reqData.add(triggerData);			
							resultHM = trjsonp.readJSONRequestData(reqData);
							
							String id =  (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
							
							remitAPIReqDTO.setTransferId(id);
						}
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while parsing triggerReferences : " + triggerReferences, "IntegrationService.java", "getKycReviewStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		WiseIntegrationsController wiseIntgCntrl = new WiseIntegrationsController();
		
		if(null != remitAPIReqDTO.getKycReviewId() && !"".equals(remitAPIReqDTO.getKycReviewId()))
		{
			ArrayList userData = new ArrayList();
			ArrayList userList = new ArrayList();
			
			userData.add(remitAPIReqDTO.getGroupId().trim());
			userData.add(remitAPIReqDTO.getKycReviewId().trim());
			userData.add("wiseWebhookKycReview");
			
			try
			{
				userList = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling method getWiseWebhookKycReview : ", "IntegrationService.java", "getKycReviewStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(!(null != userList && userList.size() > 0))
			{
				userData = new ArrayList();
				userList = new ArrayList();
				
				userData.add(remitAPIReqDTO.getGroupId().trim());
				userData.add(remitAPIReqDTO.getTransferId().trim());
				userData.add("transactions");
				
				try
				{
					userList = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling method getWiseWebhookKycReview else : ", "IntegrationService.java", "getKycReviewStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			if(null != userList && userList.size() > 0)
			{
				String [] temp = (String []) userList.get(0);
				
				remitAPIReqDTO.setGroupId((temp[0] == null ? "" : temp[0]).trim());
				remitAPIReqDTO.setUserId((temp[1] == null ? "" : temp[1]).trim());
				remitAPIReqDTO.setRgtn((temp[2] == null ? "" : temp[2]).trim());
			}
		}
		
		String requestType = "WEBHOOK_KYC_REVIEWS";
		
		if("kyc-reviews#state-change".equalsIgnoreCase(remitAPIReqDTO.getWebhookName()))
			requestType = "WEBHOOK_KYC_REVIEWS";
		
		WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

		int updateResult = -1;
		
		if(!"".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
		{
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(requestType);					//2 requestType
			insData.add("");							//3 request
			insData.add(remitAPIReqDTO.getRgtn()); 		//4 rgtn
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 

			try
			{
				insertResult = intgCntrl.insertWiseWebhookKycReview(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertWiseWebhookKycReview : " + insData, "IntegrationService.java", "getKycReviewStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(insertResult > 0)
			{
				insData.add(""+insertResult);	//6 insertResult
				insData.add(requestData);		//7 response
				insData.add("S");				//8 status
				insData.add("");				//9 reviewId	
				insData.add(remitAPIReqDTO.getState());			//10 apiStatus
				insData.add(remitAPIReqDTO.getKycReviewId());	//11 kycReviewCheckId
				insData.add(remitAPIReqDTO.getSubscription_id() == null ? "" : remitAPIReqDTO.getSubscription_id());	//12 subscription_id
									
				try
				{
					updateResult = intgCntrl.updateWiseWebhookKycReview(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateWiseWebhookKycReview method", "IntegrationService.java", "getKycReviewStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				//update kyc state in workflowpage column of table TransactionStatusDetails
				try
				{
					TransactionReconciliationController txnCntrl = new TransactionReconciliationController();
					
					int updRes = txnCntrl.updateTransactionQueueName(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getRgtn(), "TransactionReconciliation",remitAPIReqDTO.getState());							
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransactionQueueName method", "IntegrationService.java", "getKycReviewStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				String kycState = (remitAPIReqDTO.getState() == null ? "" : remitAPIReqDTO.getState()).toUpperCase().trim();
				
				if(!"".equals(kycState == null ? "" : kycState) && ("WAITING_CUSTOMER_INPUT".equalsIgnoreCase(kycState) || "PROCESSING".equalsIgnoreCase(kycState) || "PASSED".equalsIgnoreCase(kycState) || "PASSED_WITH_REQUIREMENTS".equalsIgnoreCase(kycState)))
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId(remitAPIReqDTO.getGroupId()); //Group Id
					eh.setUserId(remitAPIReqDTO.getUserId());	//User Id
					eh.setRgtn(remitAPIReqDTO.getRgtn());		//RGTN

					eh.setEventName(kycState+"_KYC_STATE_MAIL");
					eh.raiseEvent();

					eh.setEventName(kycState+"_KYC_STATE_SMS");
					eh.raiseEvent();
				}
			}
		}
		
		if(updateResult > -1)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Success");
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Fail");
		}
		
		Logger.log("======================getKycReviewStateChange ends========================", "IntegrationService.java", "getKycReviewStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		return remitAPIResDTO;
	}

	public UserDataListResponseDTO getWebhookNotification(IntegrationsRequestDTO remitAPIReqDTO)  throws Throwable
	{
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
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
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIReqDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", remitAPIReqDTO.getUserId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
			
		ArrayList userData = new ArrayList();
		ArrayList userLists = new ArrayList();
		WiseIntegrationsController wiseIntgCntrl = new WiseIntegrationsController();
		
		//check if kyc status is not received
		userData.add(remitAPIReqDTO.getGroupId().trim());
		userData.add(remitAPIReqDTO.getUserId().trim());
		userData.add("kycNoResponse");
		
		Logger.log("call for kycNoResponse : " + remitAPIReqDTO.getUserId(), "IntegrationService.java", "getWebhookNotification_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		Boolean checkFunds = true;
		
		try
		{
			userLists = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling method getWiseWebhookKycReview : ", "IntegrationService.java", "getWebhookNotification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != userLists && userLists.size() > 0)
		{
			for(int j=0; j < userLists.size(); j++)
			{
				String [] temp = (String []) userLists.get(j);
				
				Logger.log("in kycNoResponse : " + remitAPIReqDTO.getUserId() + "\n check response kyc : " + (temp[7] == null ? "" : temp[7]).trim() + " :: rgtn :: " + (temp[2] == null ? "" : temp[2]).trim(), "IntegrationService.java", "getWebhookNotification_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if("".equals((temp[7] == null ? "" : temp[7]).trim()))
				{
					IntegrationsRequestDTO remitAPIReqDTO1 = new IntegrationsRequestDTO();
					
					remitAPIReqDTO1.setUserId(remitAPIReqDTO.getUserId().trim());
					remitAPIReqDTO1.setRgtn((temp[2] == null ? "" : temp[2]).trim());
					remitAPIReqDTO1.setGroupId(remitAPIReqDTO.getGroupId().trim());
					remitAPIReqDTO1.setRequestType("CHECKCALL");
					
					UserDataListResponseDTO userListResDto = wiseKycReviews(remitAPIReqDTO1);
					
					Logger.log("in kycNoResponse : " + remitAPIReqDTO.getUserId() + "\n userListResDto : " + userListResDto, "IntegrationService.java", "getWebhookNotification_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					if(!"S".equals(userListResDto.getStatus() == null ? "" : userListResDto.getStatus()))
					{
						checkFunds = false;
						
						Map<String, String> userMap = new HashMap<String, String>();
						
						userMap.put("apiStatus", (temp[5] == null ? "" : temp[5]).trim());
						userMap.put("rgtn", (temp[2] == null ? "" : temp[2]).trim());
						userMap.put("requestType", "KYC_RESPONSE_PENDING");
						userMap.put("wiseTranferId", (temp[6] == null ? "" : temp[6]).trim());
										
						userList.add(userMap);	
					}
				}
			}
		}
		
		//check if kyc status is WAITING_CUSTOMER_INPUT
		userData = new ArrayList();
		userLists = new ArrayList();
		wiseIntgCntrl = new WiseIntegrationsController();
				
		userData.add(remitAPIReqDTO.getGroupId().trim());
		userData.add(remitAPIReqDTO.getUserId().trim());
		userData.add("userId");
		
		try
		{
			userLists = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling method getWiseWebhookKycReview : ", "IntegrationService.java", "getWebhookNotification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		remitAPIResDTO.setStatus("F");
		remitAPIResDTO.setErrorMessage("No record found.");
		
		String rateExpDate = "";
		
		if(null != userLists && userLists.size() > 0)
		{
			for(int j=0; j < userLists.size(); j++)
			{
				String [] temp = (String []) userLists.get(j);
				
				String status = (temp[4] == null ? "" : temp[4]).trim();
				
				Logger.log("status : " + status, "IntegrationService.java", "getWebhookNotification_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(!"".equals(status == null ? "" : status) && "WAITING_CUSTOMER_INPUT".equalsIgnoreCase(status))
				{
					Map<String, String> userMap = new HashMap<String, String>();
					
					userMap.put("isKycReuired", "TRUE");
					userMap.put("apiStatus", (temp[4] == null ? "" : temp[4]).trim());
					userMap.put("rgtn", (temp[2] == null ? "" : temp[2]).trim());
					userMap.put("requestType", "WEBHOOK_KYC_REVIEWS"); //(temp[3] == null ? "" : temp[3]).trim());
					userMap.put("reviewId", (temp[5] == null ? "" : temp[5]).trim());
					userMap.put("updatedDate", (temp[6] == null ? "" : temp[6]).trim());
					userMap.put("kycReviewCheckId", (temp[7] == null ? "" : temp[7]).trim());
					userMap.put("wiseTranferId", (temp[8] == null ? "" : temp[8]).trim());
					userMap.put("sendCountryCode", (temp[9] == null ? "" : temp[9]).trim());
					userMap.put("sendCurrencyCode", (temp[10] == null ? "" : temp[10]).trim());
					userMap.put("conversionRate", (temp[12] == null ? "" : temp[12]).trim());
					  
					rateExpDate = (temp[11] == null ? "" : temp[11]).trim();
					
					if(!"".equals(rateExpDate))
					{
						try
						{
							Instant instant = Instant.parse(rateExpDate);
							
							ZonedDateTime zonedDateTime = instant.atZone(ZoneOffset.UTC);
			
							DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
			
							// Format the ZonedDateTime
							String formatted = formatter.format(zonedDateTime);
			
							String rateExpirationTimeCnv = RGUtil.convertDateCountryWise((temp[9] == null ? "" : temp[9]).trim(), formatted);
							userMap.put("rateExpirationTime", rateExpirationTimeCnv);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling WAITING_CUSTOMER_INPUT rateExpirationTime : ", "IntegrationService.java", "getWebhookNotification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
						}
					}
					
					userList.add(userMap);
				}
			}	
		}
		
		userData = new ArrayList();
		userLists = new ArrayList();
		TransactionQueriesController txnCntrl = new TransactionQueriesController();
			
		Logger.log("checkFunds : " + checkFunds, "IntegrationService.java", "getWebhookNotification_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		try
		{
			userLists = txnCntrl.getAlertTxnData(remitAPIReqDTO.getGroupId().trim(), remitAPIReqDTO.getUserId().trim(), 0);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling method getWiseWebhookKycReview : ", "IntegrationService.java", "getWebhookNotification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != userLists && userLists.size() > 0)
		{
			for(int j=0; j < userLists.size(); j++)
			{
				String [] temp = (String []) userLists.get(j);
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("isKycReuired", "");
				userMap.put("apiStatus", (temp[3] == null ? "" : temp[3]).trim());
				userMap.put("rgtn", (temp[0] == null ? "" : temp[0]).trim());
				userMap.put("requestType", "FUNDS_CONVERTED_PENDING");
				userMap.put("reviewId", "");
				userMap.put("updatedDate", (temp[2] == null ? "" : temp[2]).trim());
				userMap.put("kycReviewCheckId", "");
				userMap.put("wiseTranferId", (temp[9] == null ? "" : temp[9]).trim());
				userMap.put("sendCountryCode", (temp[10] == null ? "" : temp[10]).trim());
				userMap.put("sendCurrencyCode", (temp[11] == null ? "" : temp[11]).trim());
				userMap.put("conversionRate", (temp[13] == null ? "" : temp[13]).trim());
				userMap.put("newConversionRate", (temp[14] == null ? "" : temp[14]).trim());
				userMap.put("newRecvAmount", (temp[15] == null ? "" : temp[15]).trim());
				userMap.put("oldRecvAmount", (temp[16] == null ? "" : temp[16]).trim());
				  
				rateExpDate = (temp[12] == null ? "" : temp[12]).trim();
				
				if(!"".equals(rateExpDate))
				{
					try
					{
						Instant instant = Instant.parse(rateExpDate);
						
						ZonedDateTime zonedDateTime = instant.atZone(ZoneOffset.UTC);
		
						DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		
						// Format the ZonedDateTime
						String formatted = formatter.format(zonedDateTime);
		
						String rateExpirationTimeCnv = RGUtil.convertDateCountryWise((temp[10] == null ? "" : temp[10]).trim(), formatted);
						userMap.put("rateExpirationTime", rateExpirationTimeCnv);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling FUNDS_CONVERTED_PENDING rateExpirationTime : ", "IntegrationService.java", "getWebhookNotification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				userList.add(userMap);				
			}
		}
		
		//rate-confirmation data
		userData = new ArrayList();
		userLists = new ArrayList();
		txnCntrl = new TransactionQueriesController();
				
		try
		{
			userLists = txnCntrl.getStatusCommentsList(remitAPIReqDTO.getGroupId().trim(), remitAPIReqDTO.getUserId().trim());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling method getStatusCommentsList : ", "IntegrationService.java", "getWebhookNotification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != userLists && userLists.size() > 0)
		{
			for(int j=0; j < userLists.size(); j++)
			{
				String [] temp = (String []) userLists.get(j);
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("isKycReuired", "");
				userMap.put("apiStatus", (temp[8] == null ? "" : temp[8]).trim());
				userMap.put("rgtn", (temp[0] == null ? "" : temp[0]).trim());
				userMap.put("requestType", "RATE_CONFIRMATION");
				userMap.put("reviewId", "");
				userMap.put("updatedDate", (temp[7] == null ? "" : temp[7]).trim());
				userMap.put("kycReviewCheckId", "");
				userMap.put("wiseTranferId", (temp[5] == null ? "" : temp[5]).trim());
				userMap.put("sendCountryCode", "");
				userMap.put("conversionRate", (temp[1] == null ? "" : temp[1]).trim());
				userMap.put("sendAmount", (temp[2] == null ? "" : temp[2]).trim());
				userMap.put("recvAmount", (temp[3] == null ? "" : temp[3]).trim());
				userMap.put("totalFee", (temp[4] == null ? "" : temp[4]).trim());
				userMap.put("decision", (temp[6] == null ? "" : temp[6]).trim());
				userMap.put("expired_rate", (temp[11] == null ? "" : temp[11]).trim());
				userMap.put("new_rate", (temp[12] == null ? "" : temp[12]).trim());
				userMap.put("new_recvAmount", (temp[13] == null ? "" : temp[13]).trim());
				
				rateExpDate = (temp[9] == null ? "" : temp[9]).trim();

				if(!"".equals(rateExpDate))
				{
					try
					{
						Instant instant = Instant.parse(rateExpDate);
						
						ZonedDateTime zonedDateTime = instant.atZone(ZoneOffset.UTC);
		
						DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		
						// Format the ZonedDateTime
						String formatted = formatter.format(zonedDateTime);
		
						String rateExpirationTimeCnv = RGUtil.convertDateCountryWise((temp[10] == null ? "" : temp[10]).trim(), formatted);
						userMap.put("rateExpirationTime", rateExpirationTimeCnv);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling method rateExpirationTime : ", "IntegrationService.java", "getWebhookNotification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				userList.add(userMap);				
			}
		}
		
		if(null != userList && userList.size() > 0)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Success");
			remitAPIResDTO.setErrorMessage("");
			remitAPIResDTO.setResponseData(userList);	
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO updateKycCount(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		int updResult = -1;	
		IntegrationsController intgCntrl = new IntegrationsController();
		ArrayList resData = new ArrayList();
		
		resData.add(remitAPIReqDTO.getGroupId());
		resData.add(remitAPIReqDTO.getUserId());
		
		try 
		{
			updResult = intgCntrl.updateShuftiProKYCCount(resData);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling updateShuftiProKYCCount ", "IntegrationService.java","updateKycCount_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(updResult > 0)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Record updated successfully.");
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Record updation failed.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO refundAccounts(SenderAccountAddRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		IntegrationsRequestDTO intgRequestDTO = new IntegrationsRequestDTO();
				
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
		
		siteValidation.checkMandatoryTxtbox("accountHolder", "accountHolder", remitAPIReqDTO.getAccountHolder());
		siteValidation.checkSpaceValueEntered("accountHolder", "accountHolder", remitAPIReqDTO.getAccountHolder());
		
		siteValidation.checkMandatoryTxtbox("routingNumber", "routingNumber", remitAPIReqDTO.getRoutingNumber());
		siteValidation.checkSpaceValueEntered("routingNumber", "routingNumber", remitAPIReqDTO.getRoutingNumber());
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", remitAPIReqDTO.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", remitAPIReqDTO.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", remitAPIReqDTO.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", remitAPIReqDTO.getCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("bankCountry", "bankCountry", remitAPIReqDTO.getBankCountry());
		siteValidation.checkSpaceValueEntered("bankCountry", "bankCountry", remitAPIReqDTO.getBankCountry());
		siteValidation.checkStringValue("bankCountry", "bankCountry", remitAPIReqDTO.getBankCountry());
		siteValidation.validateLength("bankCountry", "bankCountry", remitAPIReqDTO.getBankCountry(),2,2);
		
		siteValidation.checkMandatoryTxtbox("currencyCode", "currencyCode", remitAPIReqDTO.getCurrencyCode());
		siteValidation.checkSpaceValueEntered("currencyCode", "sendCountry", remitAPIReqDTO.getCurrencyCode());
		siteValidation.checkStringValue("currencyCode", "currencyCode", remitAPIReqDTO.getCurrencyCode());
		siteValidation.validateLength("currencyCode", "currencyCode", remitAPIReqDTO.getCurrencyCode(), 2 ,3);
		
		siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", remitAPIReqDTO.getAccountNo());
		siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", remitAPIReqDTO.getAccountNo());
		siteValidation.checkNumericValue("accountNo", "label.common.accountNo", remitAPIReqDTO.getAccountNo());
		siteValidation.validateLength("accountNo", "label.common.accountNo", remitAPIReqDTO.getAccountNo(),3,20);
		
		siteValidation.checkMandatoryTxtbox("accountType", "label.common.accountType", remitAPIReqDTO.getAccountType());
		siteValidation.checkSpaceValueEntered("accountType", "label.common.accountType", remitAPIReqDTO.getAccountType());
		siteValidation.checkStringValue("accountType", "label.common.accountType", remitAPIReqDTO.getAccountType());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList userData = new ArrayList();
		ArrayList userLists = new ArrayList();
		WiseIntegrationsController wiseIntgCntrl = new WiseIntegrationsController();
		
		userData.add(remitAPIReqDTO.getGroupId().trim());
		userData.add(remitAPIReqDTO.getUserId().trim());
		userData.add("sender");
		
		String state = "", address = "";
		
		try
		{
			userLists = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
			
			if(null != userLists && userLists.size() > 0)
			{
				String [] temp = (String []) userLists.get(0);
							
				intgRequestDTO.setLoginId((temp[0] == null ? "" : temp[0]).trim());
				intgRequestDTO.setRegistrationCode((temp[2] == null ? "" : temp[2]).trim());
				intgRequestDTO.setProfileId((temp[1] == null ? "" : temp[1]).trim());
				address = (temp[3] == null ? "" : temp[3]).trim();
				state = (temp[4] == null ? "" : temp[4]).trim();
				remitAPIReqDTO.setBankCity((temp[5] == null ? "" : temp[5]).trim());
				remitAPIReqDTO.setPostCode((temp[6] == null ? "" : temp[6]).trim());
			}
			
			RGUserController rguser = new RGUserController();
			
			ArrayList userDetails1 = rguser.getSenderVerificataionKYCDtls(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getUserId(), remitAPIReqDTO.getCountryCode());
			
			if(null != userDetails1 && userDetails1.size() > 0)
			{
				String [] temp = (String []) userDetails1.get(0);
				
				remitAPIReqDTO.setBankAddress((temp[15] == null ? "" : temp[15].trim()));
				state = (temp[14] == null ? "" : temp[14]).trim();
				remitAPIReqDTO.setBankCity((temp[12] == null ? "" : temp[12]).trim());
				remitAPIReqDTO.setPostCode((temp[13] == null ? "" : temp[13]).trim());
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling method getWiseWebhookKycReview : ", "IntegrationService.java", "refundAccounts_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(!"".equals(state))
		{
			ArrayList stateData = new ArrayList();
			ArrayList stateDetails = new ArrayList();
			CountryController countryCntrl = new CountryController();
			
			stateData.add(remitAPIReqDTO.getGroupId());
			stateData.add(remitAPIReqDTO.getCountryCode());
			stateData.add(state);
			
			try
			{
				stateDetails = countryCntrl.getStateDetails(stateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getStateDetails", "IntegrationService.java", "refundAccounts_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			if(stateDetails.size() > 0 && stateDetails != null)
			{
				for(int x = 0; x < stateDetails.size(); x++) // loop for row
				{
					String [] temp = (String [])stateDetails.get(x);
						
					state = (temp[4] == null ? "" : temp[4]).trim();
					
					if(!"".equals(state))
						break;
				}
				
				remitAPIReqDTO.setBankState(state);
			}
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		WiseIntegrations wiseIntg = new WiseIntegrations();
		ArrayList tokenDetails = new ArrayList();
		
		tokenDetails.add(remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId());
		tokenDetails.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
		tokenDetails.add(intgRequestDTO.getLoginId() == null ? "" : intgRequestDTO.getLoginId());
		tokenDetails.add(intgRequestDTO.getRegistrationCode() == null ? "" : intgRequestDTO.getRegistrationCode());
		
		try 
		{
			resultMap = wiseIntg.getUsertToken(tokenDetails);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getUsertToken ", "IntegrationService.java","refundAccounts_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			String access_token = resultMap.containsKey("access_token") ? (String)resultMap.get("access_token") : "";
			intgRequestDTO.setAccessToken(access_token.trim());
			
			if(!"".equals(access_token))
			{
				try 
				{
					resultMap = new HashMap<String, String>();	
					
					resultMap = wiseIntg.refundAccounts(intgRequestDTO,remitAPIReqDTO);
					
					if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
					{
						remitAPIResDTO.setStatus("S");
						remitAPIResDTO.setMessage((resultMap.containsKey("id") ? (String)resultMap.get("id") : "").trim());
					}
					else
					{
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorMessage((resultMap.containsKey("errors") ? (String)resultMap.get("errors") : "").trim());
					}
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in calling refundAccounts ", "IntegrationService.java","refundAccounts_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage((resultMap.containsKey("errors") ? (String)resultMap.get("errors") : "Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO transferStateChange(String requestData, String webhookId) 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		IntegrationsRequestDTO remitAPIReqDTO = new IntegrationsRequestDTO();
		remitAPIReqDTO.setGroupId("SCB");
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();	

		ArrayList<String> reqData = new ArrayList<String>();
		Map<String,String> resultHM = null;
		String triggerReferences = "", previous_state = "", occurred_at = "", currentStatus = "", sent_at = "";
		
		if(null != requestData && !"".equals(requestData))
		{
			Logger.log("======================transferStateChange starts========================" + requestData + "\n webhookId for waiting state : " + webhookId, "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			try
			{
				reqData = new ArrayList<String>();
				reqData.add(requestData);			
				resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("resultHM : " + resultHM, "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(null != resultHM)
				{
					String data = (resultHM.containsKey("data") ? (String)resultHM.get("data") : "").trim();
					String subscription_id = (resultHM.containsKey("subscription_id") ? (String)resultHM.get("subscription_id") : "").trim();
					String event_type = (resultHM.containsKey("event_type") ? (String)resultHM.get("event_type") : "").trim();
					sent_at = (resultHM.containsKey("sent_at") ? (String)resultHM.get("sent_at") : "").trim();

					Logger.log("data : " + data + "\n subscription_id : " + subscription_id + " :: event_type :: " + event_type + " :: sent_at :: " + sent_at, "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					remitAPIReqDTO.setSubscription_id(subscription_id);
					remitAPIReqDTO.setWebhookName(event_type);
					
					if(!"".equals(data == null ? "" : data))
					{
						reqData = new ArrayList<String>();
						reqData.add(data);			
						resultHM = trjsonp.readJSONRequestData(reqData);	
						
						Logger.log("resultHM 1 : " + resultHM, "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
						if(null != resultHM)
						{
							String resource = (resultHM.containsKey("resource") ? (String)resultHM.get("resource") : "").trim();
							String current_state = (resultHM.containsKey("current_state") ? (String)resultHM.get("current_state") : "").trim();
							previous_state = (resultHM.containsKey("previous_state") ? (String)resultHM.get("previous_state") : "").trim();
							occurred_at = (resultHM.containsKey("occurred_at") ? (String)resultHM.get("occurred_at") : "").trim();

							remitAPIReqDTO.setState(current_state);
							
							Logger.log("resource : " + resource + " :: current_state :: " + current_state + " :: previous_state :: " + previous_state + " :: occurred_at :: " + occurred_at, "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
							if(!"".equals(resource == null ? "" : resource))
							{
								reqData = new ArrayList<String>();
								reqData.add(resource);			
								resultHM = trjsonp.readJSONRequestData(reqData);	
								
								if(null != resultHM)
								{
									String id = (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
									String account_id = (resultHM.containsKey("account_id") ? (String)resultHM.get("account_id") : "").trim();
									String profileId = (resultHM.containsKey("profile_id") ? (String)resultHM.get("profile_id") : "").trim();
									
									Logger.log("id : " + id + " :: account_id : " + account_id + " :: profileId : " + profileId , "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
									
									remitAPIReqDTO.setTransferId(id);
									remitAPIReqDTO.setProfileId(profileId);
									remitAPIReqDTO.setAccessToken(account_id);
								}
							}
						}
					}					
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while parsing response : " + requestData, "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		WiseIntegrationsController wiseIntgCntrl = new WiseIntegrationsController();

		String statusCode = "", client_access_token = "";

		Boolean validStatus = false;
		
		WiseIntegrations wiseIntegrations = new WiseIntegrations();
		WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

		if(null != remitAPIReqDTO.getTransferId() && !"".equals(remitAPIReqDTO.getTransferId()))
		{
			ArrayList userData = new ArrayList();
			ArrayList userList = new ArrayList();
						
			userData.add(remitAPIReqDTO.getGroupId().trim());
			userData.add(remitAPIReqDTO.getTransferId().trim());
			userData.add("transactions");
			
			try
			{
				userList = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling method getWiseWebhookKycReview else : ", "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}			
			
			if(null != userList && userList.size() > 0)
			{
				String [] temp = (String []) userList.get(0);
				
				remitAPIReqDTO.setGroupId((temp[0] == null ? "" : temp[0]).trim());
				remitAPIReqDTO.setUserId((temp[1] == null ? "" : temp[1]).trim());
				remitAPIReqDTO.setRgtn((temp[2] == null ? "" : temp[2]).trim());
				remitAPIReqDTO.setLoginId((temp[3] == null ? "" : temp[3]).trim());
				remitAPIReqDTO.setRegistrationCode((temp[4] == null ? "" : temp[4]).trim());
				currentStatus = (temp[5] == null ? "" : temp[5]).trim();
			}			

			//check previous wise status with current scb status
			String statusCodePrevious = "";
			
			if("Incoming_payment_waiting".equalsIgnoreCase(previous_state.trim()))
				statusCodePrevious = "101";
			else if("processing".equalsIgnoreCase(previous_state.trim()))
				statusCodePrevious = "152";
			else if("funds_converted".equalsIgnoreCase(previous_state.trim()))
				statusCodePrevious = "202";
			else if("outgoing_payment_sent".equalsIgnoreCase(previous_state.trim()))
				statusCodePrevious = "203";
			else if("bounced_back".equalsIgnoreCase(previous_state.trim()))
				statusCodePrevious = "302";
			else if("cancelled".equalsIgnoreCase(previous_state.trim()))
				statusCodePrevious = "301";
			else if("funds_refunded".equalsIgnoreCase(previous_state.trim()))
				statusCodePrevious = "307";
			
			if("Incoming_payment_waiting".equalsIgnoreCase(remitAPIReqDTO.getState().trim()) || (!"".equals(statusCodePrevious == null ? "" : statusCodePrevious) && currentStatus.equalsIgnoreCase(statusCodePrevious)))
			{
				validStatus = true;
			}
			
			Logger.log("currentStatus : " + currentStatus + " :: remitAPIReqDTO.getState() : " + remitAPIReqDTO.getState() + " :: statusCodePrevious : " + statusCodePrevious + " :: validStatus :: " + validStatus, "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			if("Incoming_payment_waiting".equalsIgnoreCase(remitAPIReqDTO.getState().trim()))
				statusCode = "101";
			else if("processing".equalsIgnoreCase(remitAPIReqDTO.getState().trim()))
				statusCode = "152";
			else if("funds_converted".equalsIgnoreCase(remitAPIReqDTO.getState().trim()))
				statusCode = "202";
			else if("outgoing_payment_sent".equalsIgnoreCase(remitAPIReqDTO.getState().trim()))
				statusCode = "203";
			else if("bounced_back".equalsIgnoreCase(remitAPIReqDTO.getState().trim()))
				statusCode = "302";
			else if("cancelled".equalsIgnoreCase(remitAPIReqDTO.getState().trim()))
				statusCode = "301";
			else if("funds_refunded".equalsIgnoreCase(remitAPIReqDTO.getState().trim()))
				statusCode = "307";
			
			if(!"".equals(statusCode == null ? "" : statusCode) && !"".equals(remitAPIReqDTO.getRgtn() == null ? "" : remitAPIReqDTO.getRgtn()) && validStatus)
			{
				ArrayList<String> updTxnData = new ArrayList<String>();
				intgCntrl = new WiseIntegrationsController();
				
				updTxnData.add(remitAPIReqDTO.getGroupId());	//0 groupId
				updTxnData.add(statusCode);						//1 Status
				updTxnData.add("");								//2 SubStatus
				updTxnData.add(remitAPIReqDTO.getRgtn());		//3 rgtn
				
				int updateResult1 = -1;
				
				try
				{
					updateResult1 = intgCntrl.updateTransactionStatus(updTxnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData, "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				Logger.log("updateResult1 : " + updateResult1 + " :: webhookId : " + webhookId + " :: rgtn : " + remitAPIReqDTO.getRgtn(), "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(updateResult1 != -1)
				{
					//check if previous data available
					try
					{
						ArrayList<String> insData = new ArrayList<String>();
						intgCntrl = new WiseIntegrationsController();
						
						insData.add(remitAPIReqDTO.getGroupId());		//0 groupId
						insData.add(remitAPIReqDTO.getRgtn());			//1 rgtn				
						insData.add(statusCode);						//2 previousStateCode
						
						ArrayList reqDataRes = intgCntrl.getTxnStatusQueueWiseWebhook(insData);
						
						Logger.log("if reqDataRes : " + reqDataRes + " :: rgtn : " + remitAPIReqDTO.getRgtn(), "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
						if(null != reqDataRes && reqDataRes.size() > 0)
						{
							String [] temp = (String []) reqDataRes.get(0);
							
							String whId = (temp[0] == null ? "" : temp[0]).trim();
							String reqDataString = (temp[1] == null ? "" : temp[1]).trim();
							
							Logger.log("else whId : " + whId + " :: reqDataString :: " + reqDataString + "\n rgtn : " + remitAPIReqDTO.getRgtn(), "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
							
							if(!"".equals(whId) && !"".equals(reqDataString))
								transferStateChange(reqDataString.trim(),whId);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getTxnStatusQueueWiseWebhook in 1 : ", "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				if(updateResult1 != -1 && !"".equals((webhookId == null ? "" : webhookId).trim()))
				{
					//inactive queue data to avoid duplication
					
					updTxnData = new ArrayList<String>();
					intgCntrl = new WiseIntegrationsController();
					
					updTxnData.add(remitAPIReqDTO.getGroupId());	//0 groupId
					updTxnData.add(webhookId);						//1 whid
					updTxnData.add(remitAPIReqDTO.getUserId());		//2 updatedBy
					
					try
					{
						int updateResult2 = intgCntrl.updateTxnStatusQueueWiseWebhook(updTxnData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTxnStatusQueueWiseWebhook tfData : " + updTxnData, "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				if(updateResult1 != -1 && ("152".equals(statusCode) || "203".equals(statusCode) || "202".equals(statusCode) || "307".equals(statusCode) || "302".equals(statusCode)))
				{
					//Send Transaction Booked Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId(remitAPIReqDTO.getGroupId()); //Group Id
					eh.setUserId(remitAPIReqDTO.getUserId());	//User Id
					eh.setRgtn(remitAPIReqDTO.getRgtn());		//RGTN

					eh.setEventName("MAIL_TXN_STATUS_"+statusCode);
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+statusCode);
					eh.raiseEvent();
					
					eh.setEventName("MAIL_TXN_STATUS_RECV_"+statusCode);
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_RECV_"+statusCode);
					eh.raiseEvent();
				}
				
				//call api tranfer by id to update latest rate

				HashMap<String,String> txnStatusRes = new HashMap<String,String>();
				
				ArrayList userTokenDetails = new ArrayList();

				userTokenDetails.add(remitAPIReqDTO.getGroupId());	
				userTokenDetails.add(remitAPIReqDTO.getUserId());	
				userTokenDetails.add(remitAPIReqDTO.getLoginId());	
				userTokenDetails.add(remitAPIReqDTO.getRegistrationCode());	
				
				HashMap<String,String> geUsertToken = (HashMap<String,String>)wiseIntegrations.getUsertToken(userTokenDetails);
				
				if(null != geUsertToken)
					client_access_token	= (String)geUsertToken.get("access_token") == null ? "" : (String)geUsertToken.get("access_token");
				
				if(!"".equals(client_access_token == null ? "" : client_access_token))
				{
					ArrayList txnData = new ArrayList();
	
					txnData.add(remitAPIReqDTO.getGroupId());	
					txnData.add(remitAPIReqDTO.getUserId());	
					txnData.add(remitAPIReqDTO.getLoginId());	
					txnData.add(remitAPIReqDTO.getRgtn() == null ? "" : remitAPIReqDTO.getRgtn());
					txnData.add(remitAPIReqDTO.getTransferId());
					txnData.add(client_access_token);
									
					try
					{
						txnStatusRes = wiseIntegrations.getWiseTransactionStatus(txnData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getWiseTransactionStatus tfData : " + txnData, "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				//update expected delivery date
				IntegrationsRequestDTO remitAPIReqDTO2 = new IntegrationsRequestDTO();
				
				remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
				remitAPIReqDTO2.setUserId(remitAPIReqDTO.getUserId());
				remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
				
				try
				{
					RemitAPIResponseDTO remitDto = deliveryEstimates(remitAPIReqDTO2);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling deliveryEstimates tfData : " + remitAPIReqDTO2, "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			else if(!"".equals(statusCode == null ? "" : statusCode) && !"".equals(remitAPIReqDTO.getRgtn() == null ? "" : remitAPIReqDTO.getRgtn()))
			{
				Logger.log("else webhookId : " + webhookId + " :: rgtn : " + remitAPIReqDTO.getRgtn(), "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				//if status not matcing then put it in waiting state
				if("".equals((webhookId == null ? "" : webhookId).trim()))
				{
					ArrayList<String> insData = new ArrayList<String>();
					intgCntrl = new WiseIntegrationsController();
					
					insData.add(remitAPIReqDTO.getGroupId());		//0 groupId
					insData.add(remitAPIReqDTO.getRgtn());			//1 rgtn				
					insData.add(statusCode);						//2 status
					insData.add(remitAPIReqDTO.getState().trim());	//3 currentStatus
					insData.add(previous_state);					//4 previousStatus
					insData.add("Y"); 								//5 isActive
					insData.add(requestData); 						//6 response
					insData.add(occurred_at); 						//7 occurred_at
					insData.add(sent_at); 							//8 sent_at
					insData.add(remitAPIReqDTO.getUserId()); 		//9 createdBy
					insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10 createdUlId
					insData.add(statusCodePrevious); 				//11 previousStateCode
					
					try
					{
						int insertRes = intgCntrl.insertTxnStatusQueueWiseWebhook(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling insertTxnStatusQueueWiseWebhook : " + insData, "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
					
					//check if previous data available
					try
					{
						insData = new ArrayList<String>();
						intgCntrl = new WiseIntegrationsController();
						
						insData.add(remitAPIReqDTO.getGroupId());		//0 groupId
						insData.add(remitAPIReqDTO.getRgtn());			//1 rgtn				
						insData.add(currentStatus.toUpperCase());		//2 previousStateCode
						
						ArrayList reqDataRes = intgCntrl.getTxnStatusQueueWiseWebhook(insData);
						
						Logger.log("else reqDataRes : " + reqDataRes + " :: rgtn : " + remitAPIReqDTO.getRgtn(), "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
						if(null != reqDataRes && reqDataRes.size() > 0)
						{
							String [] temp = (String []) reqDataRes.get(0);
							
							String whId = (temp[0] == null ? "" : temp[0]).trim();
							String reqDataString = (temp[1] == null ? "" : temp[1]).trim();
							
							Logger.log("else whId : " + whId + " :: reqDataString :: " + reqDataString + "\n rgtn : " + remitAPIReqDTO.getRgtn(), "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
							
							if(!"".equals(whId) && !"".equals(reqDataString))
								transferStateChange(reqDataString.trim(),whId);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling insertTxnStatusQueueWiseWebhook : " + insData, "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
			}
		}
		
		String requestType = "WEBHOOK_TRANSFER_STATE";
		intgCntrl = new WiseIntegrationsController();
		
		if("transfers#state-change".equalsIgnoreCase(remitAPIReqDTO.getWebhookName()))
			requestType = "WEBHOOK_TRANSFER_STATE";
		
		int insertResult = -1;
				
		if(!"".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
		{
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(requestType);					//2 requestType
			insData.add("");							//3 request
			insData.add(remitAPIReqDTO.getRgtn()); 		//4 rgtn
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
			insData.add(requestData); 					//6 response
			insData.add("S"); 							//7 response
			insData.add(remitAPIReqDTO.getState() == null ? "" : remitAPIReqDTO.getState()); 			//8 apiStatus
			insData.add(remitAPIReqDTO.getAccessToken() == null ? "" : remitAPIReqDTO.getAccessToken()); //9 accountId
			insData.add(remitAPIReqDTO.getSubscription_id() == null ? "" : remitAPIReqDTO.getSubscription_id()); //10 subscription_id
			
			try
			{
				insertResult = intgCntrl.insertWiseWebhookTransferState(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertWiseWebhookTransferState : " + insData, "IntegrationService.java", "transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		if(insertResult > -1)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Success");
			
			if("203".equals(statusCode) && validStatus)
			{
				//get invoice banking partner data for 203 stats

				IntegrationsRequestDTO intgAPIReqDTO = new IntegrationsRequestDTO();						
				
				intgAPIReqDTO.setGroupId((remitAPIReqDTO.getGroupId()).trim());	
				intgAPIReqDTO.setUserId((remitAPIReqDTO.getUserId()).trim());	
				intgAPIReqDTO.setRgtn((remitAPIReqDTO.getRgtn() == null ? "" : remitAPIReqDTO.getRgtn()).trim());
				intgAPIReqDTO.setRegistrationCode((remitAPIReqDTO.getRegistrationCode() == null ? "" : remitAPIReqDTO.getRegistrationCode()).trim());
				intgAPIReqDTO.setAccessToken((client_access_token == null ? "" : client_access_token).trim());
				intgAPIReqDTO.setTriggerOn(""+insertResult);
					
				// Run second call in the background with 5s delay
		        CompletableFuture.runAsync(() -> 
		        {
		        	try
		        	{
			        	  int intervalThread = Integer.parseInt(EnvProperties.getPropertyValue("THREAD_SLEEP_TIME") == null ? "5000" : EnvProperties.getPropertyValue("THREAD_SLEEP_TIME"));
							
						Thread.sleep(intervalThread);
						
						Logger.log("AML intervalThread- " + remitAPIReqDTO.getRgtn() + ",return : " + intervalThread,  "IntegrationService.java","transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
						try
						{
							Map<String, String> resultMap = new HashMap<String, String>();	
							
							RemitAPIResponseDTO remitDto = invoicesBankingpartner(intgAPIReqDTO);
							
							//resultMap = wiseIntegrations.invoicesBankingPartner(intgAPIReqDTO);	
							
							Logger.log("invoicesBankingPartner result : " + remitDto, "IntegrationService.java","transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						}
						catch (InterruptedException e) 
			            {
			                Thread.currentThread().interrupt();
			            }
		        	}
		        	catch(Throwable t)
					{
						Logger.log("Error while calling invoicesBankingPartner tfData : " + intgAPIReqDTO, "IntegrationService.java","transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
		        });
				
		        /*try 
				{					
					RemitAPIResponseDTO remitDto = invoicesBankingpartner(intgAPIReqDTO);
					
					resultMap = wiseIntegrations.invoicesBankingPartner(intgAPIReqDTO);	
					
					Logger.log("invoicesBankingPartner result : " + resultMap, "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in calling updateWiseInvoiceData", "IntegrationService.java","transferStateChange_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}*/
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Fail");
		}
		
		Logger.log("======================transferStateChange Ends========================", "IntegrationService.java", "transferStateChange_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO transferSuspension(String requestData)
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		IntegrationsRequestDTO remitAPIReqDTO = new IntegrationsRequestDTO();
		remitAPIReqDTO.setGroupId("SCB");
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();	

		ArrayList<String> reqData = new ArrayList<String>();
		Map<String,String> resultHM = null;
		String rate = "", expired_rate = "", expired_at = "";
		
		if(null != requestData && !"".equals(requestData))
		{
			Logger.log("======================transferSuspension_service starts========================" + requestData, "IntegrationService.java", "transferSuspension_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			try
			{
				reqData = new ArrayList<String>();
				reqData.add(requestData);			
				resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("resultHM : " + resultHM, "IntegrationService.java", "transferSuspension_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(null != resultHM)
				{
					String data = (resultHM.containsKey("data") ? (String)resultHM.get("data") : "").trim();
					String subscription_id = (resultHM.containsKey("subscription_id") ? (String)resultHM.get("subscription_id") : "").trim();
					String event_type = (resultHM.containsKey("event_type") ? (String)resultHM.get("event_type") : "").trim();

					Logger.log("data : " + data + "\n subscription_id : " + subscription_id + " :: event_type :: " + event_type, "IntegrationService.java", "transferSuspension_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					remitAPIReqDTO.setSubscription_id(subscription_id);
					remitAPIReqDTO.setWebhookName(event_type);
					
					if(!"".equals(data == null ? "" : data))
					{
						reqData = new ArrayList<String>();
						reqData.add(data);			
						resultHM = trjsonp.readJSONRequestData(reqData);	
						
						Logger.log("resultHM 1 : " + resultHM, "IntegrationService.java", "transferSuspension_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
						if(null != resultHM)
						{
							String resource = (resultHM.containsKey("resource") ? (String)resultHM.get("resource") : "").trim();							
							rate 			= (resultHM.containsKey("rate") ? (String)resultHM.get("rate") : "").trim();
							expired_rate 	= (resultHM.containsKey("expired_rate") ? (String)resultHM.get("expired_rate") : "").trim();
							expired_at 		= (resultHM.containsKey("expired_at") ? (String)resultHM.get("expired_at") : "").trim();

							Logger.log("resource : " + resource + " :: rate :: " + rate + " :: expired_rate :: " + expired_rate + " :: expired_at :: " + expired_at, "IntegrationService.java", "transferSuspension_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
							if(!"".equals(resource == null ? "" : resource))
							{
								reqData = new ArrayList<String>();
								reqData.add(resource);			
								resultHM = trjsonp.readJSONRequestData(reqData);	
								
								if(null != resultHM)
								{
									String id = (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
									String account_id = (resultHM.containsKey("account_id") ? (String)resultHM.get("account_id") : "").trim();
									String profileId = (resultHM.containsKey("profile_id") ? (String)resultHM.get("profile_id") : "").trim();
									
									Logger.log("id : " + id + " :: account_id : " + account_id + " :: profileId : " + profileId , "IntegrationService.java", "transferSuspension_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
									
									remitAPIReqDTO.setTransferId(id);
									remitAPIReqDTO.setProfileId(profileId);
									remitAPIReqDTO.setAccessToken(account_id);
								}
							}
						}
					}					
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while parsing response : " + requestData, "IntegrationService.java", "transferSuspension_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		WiseIntegrationsController wiseIntgCntrl = new WiseIntegrationsController();

		if(null != remitAPIReqDTO.getTransferId() && !"".equals(remitAPIReqDTO.getTransferId()))
		{
			ArrayList userData = new ArrayList();
			ArrayList userList = new ArrayList();
						
			userData.add(remitAPIReqDTO.getGroupId().trim());
			userData.add(remitAPIReqDTO.getTransferId().trim());
			userData.add("transactions");
			
			try
			{
				userList = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling method getWiseWebhookKycReview else : ", "IntegrationService.java", "transferSuspension_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}			
			
			if(null != userList && userList.size() > 0)
			{
				String [] temp = (String []) userList.get(0);
				
				remitAPIReqDTO.setGroupId((temp[0] == null ? "" : temp[0]).trim());
				remitAPIReqDTO.setUserId((temp[1] == null ? "" : temp[1]).trim());
				remitAPIReqDTO.setRgtn((temp[2] == null ? "" : temp[2]).trim());
			}
		}
		
		String requestType = "WEBHOOK_TRANSFER_SUSPENSION";
		
		if("transfers#transfer-suspension".equalsIgnoreCase(remitAPIReqDTO.getWebhookName()))
			requestType = "WEBHOOK_TRANSFER_SUSPENSION";
		
		WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

		int insertResult = -1;
				
		if(!"".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
		{
			if(!"".equals(rate == null ? "" : rate))
			{
				ArrayList groupServiceData = new ArrayList<>();
				GroupController grpCntrl = new GroupController();
				
				try
				{
					groupServiceData = grpCntrl.getGroupServiceList(remitAPIReqDTO.getGroupId());
					
					int exchnageRateDecimals = 4, exRateRoundingOption = 0; 
					
					if(groupServiceData != null && groupServiceData.size() > 0)
					{
						String[] temp = (String[])groupServiceData.get(0);
						
						exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "4" : temp[26]);
						exRateRoundingOption= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
						
						BigDecimal rateValue = new BigDecimal(rate).setScale(exchnageRateDecimals, exRateRoundingOption);
						
						rate = (""+rateValue).trim();
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling getGroupServiceList : ", "IntegrationService.java", "transferSuspension_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(requestType);					//2 requestType
			insData.add("");							//3 request
			insData.add(remitAPIReqDTO.getRgtn()); 		//4 rgtn
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
			insData.add(requestData); 					//6 response
			insData.add("S"); 							//7 response
			insData.add(rate == null ? "" : rate); 		//8 rate
			insData.add(remitAPIReqDTO.getAccessToken() == null ? "" : remitAPIReqDTO.getAccessToken()); //9 accountId
			insData.add(remitAPIReqDTO.getSubscription_id() == null ? "" : remitAPIReqDTO.getSubscription_id()); //10 subscription_id
			insData.add(expired_rate == null ? "" : expired_rate);	//11 expired_rate
			insData.add(expired_at == null ? "" : expired_at);		//12 expired_at
			
			try
			{
				insertResult = intgCntrl.insertWiseWebhookTransferSuspension(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertWiseWebhookTransferSuspension : " + insData, "IntegrationService.java", "transferSuspension_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		if(insertResult > -1)
		{
			IntegrationsRequestDTO remitAPIReqDTO1 = new IntegrationsRequestDTO();
			
			try
			{
				remitAPIReqDTO1.setRgtn((remitAPIReqDTO.getRgtn() == null ? "" : remitAPIReqDTO.getRgtn()).trim());
				remitAPIReqDTO1.setGroupId((remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId()).trim());
				
				UserDataListResponseDTO RemitAPIResdto = rateConfirmationList(remitAPIReqDTO1);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling rateConfirmationList : " + remitAPIReqDTO1, "IntegrationService.java", "transferSuspension_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			//Send mail and sms
			EventHandler eh = new EventHandler();
			eh.setGroupId(remitAPIReqDTO.getGroupId()); //Group Id
			eh.setUserId(remitAPIReqDTO.getUserId());	//User Id
			eh.setRgtn(remitAPIReqDTO.getRgtn());		//RGTN
			eh.setMailBody(rate);						//rate

			eh.setEventName("RATE_DROP_MAIL");
			eh.raiseEvent();

			eh.setEventName("RATE_DROP_SMS");
			eh.raiseEvent();
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Success");
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Fail");
		}
		
		Logger.log("======================transferSuspension_service Ends========================", "IntegrationService.java", "transferSuspension_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		return remitAPIResDTO;
	}
	
	public UserDataListResponseDTO listApplicationWebhookSubscriptions(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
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
	
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());
	
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		remitAPIResDTO.setStatus("F");
		remitAPIResDTO.setErrorMessage("Fail in fetching list.");
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		WiseIntegrations wiseIntg = new WiseIntegrations();
		ArrayList details = new ArrayList();
		
		details.add(remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId());
		details.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
		details.add(remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId());
		details.add(remitAPIReqDTO.getAccessToken() == null ? "" : remitAPIReqDTO.getAccessToken());
		
		try 
		{
			resultMap = wiseIntg.listApplicationWebhookSubscriptions(details);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling listApplicationWebhookSubscriptions ", "IntegrationService.java","listApplicationWebhookSubscriptions_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0 && !"".equalsIgnoreCase(resultMap.containsKey("res") ? (String)resultMap.get("res") : ""))
		{
			String res = (resultMap.containsKey("res") ? (String)resultMap.get("res") : "").trim();
			
			if(res.startsWith("["))
			{
				 JSONArray jsonArray = new JSONArray(res);
			        if (jsonArray != null && jsonArray.length() > 0) 
					{
						
				        for (int i = 0; i < (jsonArray.length()); i++) 
				        {
				            JSONObject obj = jsonArray.getJSONObject(i);
				            JSONObject delivery = obj.getJSONObject("delivery");
				            JSONObject created_by = obj.getJSONObject("created_by");
				            JSONObject scope = obj.getJSONObject("scope");
							
				        	Map<String, String> userMap = new HashMap<String, String>();
							
							userMap.put("id", (obj.has("id") ? (String)obj.getString("id") : "").trim());
							userMap.put("name", (obj.has("name") ? (String)obj.getString("name") : "").trim());
							userMap.put("version", (delivery.has("version") ? (String)delivery.getString("version") : "").trim());
							userMap.put("url", (delivery.has("url") ? delivery.getString("url") : "").trim());
							userMap.put("mtlsEnabled", (delivery.has("mtls_enabled") ? (String)delivery.optString("mtls_enabled") : "").trim());
							userMap.put("trigger_on", (obj.has("trigger_on") ? (String)obj.getString("trigger_on") : "").trim());
							userMap.put("type", (created_by.has("type") ? (String)created_by.getString("type") : "").trim());
							userMap.put("created_id", (created_by.has("id") ? (String)created_by.getString("id") : "").trim());
							userMap.put("created_at", (obj.has("created_at") ? (String)obj.getString("created_at") : "").trim());
							userMap.put("domain", (scope.has("domain") ? (String)scope.getString("domain") : "").trim());
							userMap.put("scope_id", (scope.has("id") ? (String)scope.getString("id") : "").trim());
							userMap.put("request_headers", (obj.has("request_headers") ? (String)obj.optString("request_headers") : "").trim());
							userMap.put("enabled", (obj.has("enabled") ? (String)obj.optString("enabled") : "").trim());
				            
							userList.add(userMap);
							      
				        }
					}
			}

			if(null != userList && userList.size() > 0)
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage("Success");
				remitAPIResDTO.setErrorMessage("");
				remitAPIResDTO.setResponseData(userList);	
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setMessage("Something went wrong, please try again later");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO deletWebhookSubscriptions(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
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
		
		siteValidation.checkMandatoryTxtbox("subscription_id", "subscription_id", remitAPIReqDTO.getSubscription_id()); //webhook_id
		siteValidation.checkSpaceValueEntered("subscription_id", "subscription_id", remitAPIReqDTO.getSubscription_id());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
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
		WiseIntegrations wiseIntg = new WiseIntegrations();
		
		try 
		{
			resultMap = wiseIntg.deleteWebhookSubscription(remitAPIReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in delet createWebhookSubscription ", "IntegrationService.java","deletWebhookSubscriptions_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0 && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage((resultMap.containsKey("subscription_id") ? (String)resultMap.get("subscription_id") : "").trim());
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage((resultMap.containsKey("responseData") ? (String)resultMap.get("responseData") : "Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO downloadReceipt(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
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
		
		siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn()); //webhook_id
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
			
		TransactionQueriesController txnQryCntrl = new TransactionQueriesController();
		
		try
		{
			ArrayList userDetails = txnQryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(),"", remitAPIReqDTO.getRgtn());
		
			if(null != userDetails && userDetails.size() > 0)
			{
				String [] temp = (String []) userDetails.get(0);
				
				remitAPIReqDTO.setLoginId((temp[150] == null ? "" : temp[150]).trim());				
				remitAPIReqDTO.setProfileId((temp[197] == null ? "" : temp[197]).trim());
				remitAPIReqDTO.setRegistrationCode((temp[198] == null ? "" : temp[198]).trim());
				remitAPIReqDTO.setTransferId((temp[99] == null ? "" : temp[99]).trim());
				remitAPIReqDTO.setSendCountry((temp[5] == null ? "" : temp[5]).trim());
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getSenderDetails ", "IntegrationService.java","downloadReceipt_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if("".equals((remitAPIReqDTO.getTransferId() == null ? "" : remitAPIReqDTO.getTransferId()).trim()))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setMessage("Invalid data");
			
			return remitAPIResDTO;
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		WiseIntegrations wiseIntg = new WiseIntegrations();
		
		try 
		{
			resultMap = wiseIntg.downloadReceipt(remitAPIReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in delet downloadReceipt", "IntegrationService.java","downloadReceipt_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0 && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage((resultMap.containsKey("downloadPath") ? (String)resultMap.get("downloadPath") : "").trim());
			remitAPIResDTO.setToken((resultMap.containsKey("base64Encoded") ? (String)resultMap.get("base64Encoded") : "").trim());
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage(("Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}
	
	public UserDataListResponseDTO rateConfirmationList(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable 
	{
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		TransactionQueriesController txnQryCntrl = new TransactionQueriesController();
		
		BigDecimal sendAmountOld = new BigDecimal("0");
		BigDecimal sendAmountNew = new BigDecimal("0");
		BigDecimal totalFeeD = new BigDecimal("0");
		BigDecimal recvAmountNew = new BigDecimal("0");
		
		try
		{
			ArrayList userDetails = txnQryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
			
			if (null != userDetails && userDetails.size() > 0) 
			{
				String[] temp = (String[]) userDetails.get(0);

				remitAPIReqDTO.setUserId((temp[53] == null ? "" : temp[53]).trim());
				remitAPIReqDTO.setLoginId((temp[150] == null ? "" : temp[150]).trim());
				remitAPIReqDTO.setProfileId((temp[197] == null ? "" : temp[197]).trim());
				remitAPIReqDTO.setRegistrationCode((temp[198] == null ? "" : temp[198]).trim());
				remitAPIReqDTO.setTransferId((temp[99] == null ? "" : temp[99]).trim());
				remitAPIReqDTO.setRgtn((temp[0] == null ? "" : temp[0]).trim());
				
				String totalFee = (temp[80] == null ? "0" : temp[80]).trim();
				String sendAmount = (temp[7] == null ? "0" : temp[7]).trim();

				if(!"".equals(totalFee))
				{
					totalFeeD = new BigDecimal(totalFee);
					sendAmountNew = new BigDecimal(sendAmount);
					sendAmountOld = new BigDecimal(sendAmount);
				}
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getSenderDetails ", "IntegrationService.java", "rateConfirmationList_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if ("".equals((remitAPIReqDTO.getTransferId() == null ? "" : remitAPIReqDTO.getTransferId()).trim())) 
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setMessage("Invalid data");

			return remitAPIResDTO;
		}

		Map<String, String> resultMap = new HashMap<String, String>();
		WiseIntegrations wiseIntg = new WiseIntegrations();

		try 
		{
			resultMap = wiseIntg.getRateList(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in getRateList", "IntegrationService.java", "rateConfirmationList_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (null != resultMap && resultMap.size() > 0 && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String) resultMap.get("status") : ""))
		{
			remitAPIResDTO.setStatus("S");	
			remitAPIResDTO.setMessage((resultMap.containsKey("decision") ? (String) resultMap.get("decision") : "").trim());	
			remitAPIResDTO.setToken((resultMap.containsKey("rate") ? (String) resultMap.get("rate") : "").trim());
			
			int updRes = -1;
			
			ArrayList updData = new ArrayList();
			TransactionQueriesController txnQrycntrl = new TransactionQueriesController();
			
			updData.add(remitAPIReqDTO.getRgtn());
			updData.add((resultMap.containsKey("decision") ? (String) resultMap.get("decision") : "").trim());	
			updData.add((remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId()).trim());	
			
			try
			{
				updRes = txnQrycntrl.updateTxnStatusComment(updData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTxnStatusRemarks : " + updData, "IntegrationService.java", "rateConfirmationList_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			String rate = (resultMap.containsKey("rate") ? (String) resultMap.get("rate") : "").trim();
			
			if(!"".equals(rate == null ? "" : rate))
			{
				try
				{
					//calculate new recv amount		
					BigDecimal newSendAmount = new BigDecimal(""+sendAmountNew);
					
					Logger.log("newSendAmount : " + newSendAmount + " :: sendAmountD :: " + sendAmountNew, "IntegrationService.java", "rateConfirmationList_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					sendAmountNew = newSendAmount.subtract(totalFeeD);
					
					Logger.log("totalFeeD : " + totalFeeD + " :: sendAmountD :: " + sendAmountNew, "IntegrationService.java", "rateConfirmationList_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					recvAmountNew = sendAmountNew.multiply(new BigDecimal(rate));
					
					Logger.log("rate : " + rate + " :: sendAmountD :: " + sendAmountNew + " :: recvAmountNew :: " + recvAmountNew, "IntegrationService.java", "rateConfirmationList_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("Error while calculating rate : " + rate, "IntegrationService.java", "rateConfirmationList_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				ArrayList groupServiceData = new ArrayList<>();
				GroupController grpCntrl = new GroupController();
				
				try
				{
					groupServiceData = grpCntrl.getGroupServiceList(remitAPIReqDTO.getGroupId());
					
					int exchnageRateDecimals = 4, exRateRoundingOption = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0; 
					
					if(groupServiceData != null && groupServiceData.size() > 0)
					{
						String[] temp = (String[])groupServiceData.get(0);
						
						exchnageRateDecimals 	= Integer.parseInt(temp[26] == null ? "4" : temp[26]);
						exRateRoundingOption	= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
						sendAmtRoundingOption	= Integer.parseInt(temp[28] == null ? "0" : temp[28]);
						sendAmtDecimals			= Integer.parseInt(temp[29] == null ? "0" : temp[29]);
						
						BigDecimal rateValue = new BigDecimal(rate).setScale(exchnageRateDecimals, exRateRoundingOption);
						
						sendAmountNew = new BigDecimal(""+sendAmountNew).setScale(sendAmtDecimals, sendAmtRoundingOption);
						sendAmountOld = new BigDecimal(""+sendAmountOld).setScale(sendAmtDecimals, sendAmtRoundingOption);
						
						rate = (""+rateValue).trim();
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling getGroupServiceList : ", "IntegrationService.java", "rateConfirmationList_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			try
			{
				ArrayList rateData = new ArrayList();
				
				rateData.add(remitAPIReqDTO.getGroupId()); //0
				rateData.add(""+rate); //1
				rateData.add(""+recvAmountNew); //2
				rateData.add(remitAPIReqDTO.getRgtn()); //3
				
				int updDate = txnQrycntrl.updateRateConfirmationAmount(rateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateRateConfirmationAmount : ", "IntegrationService.java", "rateConfirmationList_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			ArrayList<Map<String, String>> userList = new ArrayList<>();
			Map<String, String> userMap = new HashMap<String, String>();
			
			userMap.put("recvAmountNew", ""+recvAmountNew);
			userMap.put("sendAmountOld", ""+sendAmountOld);
			userMap.put("sendAmountNew", ""+sendAmountNew);
			userMap.put("newRate", ""+rate);
			
			remitAPIResDTO.setResponseData(updData);
		}
		else 
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage(("Something went wrong, please try again later.").trim());
		}

		return remitAPIResDTO;
	}	

	public RemitAPIResponseDTO rateConfirmationDecision(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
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

		siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn()); 
		siteValidation.checkSpaceValueEntered("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		
		siteValidation.checkMandatoryTxtbox("decision", "decision", remitAPIReqDTO.getDecision()); 
		siteValidation.checkSpaceValueEntered("decision", "decision", remitAPIReqDTO.getDecision());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		TransactionQueriesController txnQryCntrl = new TransactionQueriesController();
		
		String newConversionRate = "", newRecvAmount = "", oldConversionRate = "", oldRecvAmount = "";
		
		try
		{
			ArrayList userDetails = txnQryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
			
			if (null != userDetails && userDetails.size() > 0) 
			{
				String[] temp = (String[]) userDetails.get(0);

				remitAPIReqDTO.setLoginId((temp[150] == null ? "" : temp[150]).trim());
				remitAPIReqDTO.setProfileId((temp[197] == null ? "" : temp[197]).trim());
				remitAPIReqDTO.setRegistrationCode((temp[198] == null ? "" : temp[198]).trim());
				remitAPIReqDTO.setTransferId((temp[99] == null ? "" : temp[99]).trim());
				remitAPIReqDTO.setRgtn((temp[0] == null ? "" : temp[0]).trim());
				
				newConversionRate	= (temp[208] == null ? "" : temp[208]).trim();
				newRecvAmount		= (temp[209] == null ? "" : temp[209]).trim();
				oldConversionRate	= (temp[41] == null ? "" : temp[41]).trim();
				oldRecvAmount		= (temp[23] == null ? "" : temp[23]).trim();
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getSenderDetails ", "IntegrationService.java", "rateConfirmationDecision_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if ("".equals((remitAPIReqDTO.getTransferId() == null ? "" : remitAPIReqDTO.getTransferId()).trim())) 
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setMessage("Invalid data");

			return remitAPIResDTO;
		}

		Map<String, String> resultMap = new HashMap<String, String>();
		WiseIntegrations wiseIntg = new WiseIntegrations();

		try 
		{
			resultMap = wiseIntg.rateConfirmationDecision(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in rateConfirmationDecision", "IntegrationService.java", "rateConfirmationDecision_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (null != resultMap && resultMap.size() > 0 && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String) resultMap.get("status") : ""))
		{
			remitAPIResDTO.setStatus("S");	
			remitAPIResDTO.setMessage((resultMap.containsKey("decision") ? (String) resultMap.get("decision") : "").trim());
			
			txnQryCntrl = new TransactionQueriesController();
						
			if(!"".equals(newConversionRate) && !"".equals(newRecvAmount) && !"0".equals(newConversionRate)  && !"0".equals(newRecvAmount))
			{
				int updResult = -1;
				
				try
				{
					ArrayList txnData = new ArrayList();
					
					txnData.add(remitAPIReqDTO.getGroupId());
					txnData.add(remitAPIReqDTO.getUserId());
					txnData.add(remitAPIReqDTO.getRgtn());
					txnData.add(""); 			//3
					txnData.add("NEW_RATE");	//4
					
					updResult = txnQryCntrl.updateTransactionType(txnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransactionType : " + updResult, "IntegrationService.java", "rateConfirmationDecision_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				int updRes = -1;
				
				if(updResult > -1)
				{
					ArrayList updData = new ArrayList();
					
					updData.add(remitAPIReqDTO.getRgtn());
					updData.add((resultMap.containsKey("decision") ? (String) resultMap.get("decision") : "").trim());	
					updData.add((remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId()).trim());	
					
					try
					{
						updRes = txnQryCntrl.updateTxnStatusComment(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTxnStatusRemarks : " + updData, "IntegrationService.java", "rateConfirmationDecision_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				if(updRes > -1)
				{					
					try
					{
						ArrayList rateData = new ArrayList();
						
						rateData.add(remitAPIReqDTO.getGroupId()); //0
						rateData.add(""+oldConversionRate); //1
						rateData.add(""+oldRecvAmount); //2
						rateData.add(remitAPIReqDTO.getRgtn()); //3
						
						int updDate = txnQryCntrl.updateRateConfirmationAmount(rateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateRateConfirmationAmount : ", "IntegrationService.java", "rateConfirmationDecision_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				else
				{
					remitAPIResDTO.setStatus("F");	
					remitAPIResDTO.setMessage(("Something went wrong, please try again later.").trim());					
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");	
				remitAPIResDTO.setMessage(("Something went wrong, please try again later.").trim());					
			}
		}
		else 
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage(("Something went wrong, please try again later.").trim());
		}

		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO transferPayoutFailure(String requestData) 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		IntegrationsRequestDTO remitAPIReqDTO = new IntegrationsRequestDTO();
		remitAPIReqDTO.setGroupId("SCB");
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();	

		ArrayList<String> reqData = new ArrayList<String>();
		Map<String,String> resultHM = null;
		String rate = "", expired_rate = "", expired_at = "";
		
		if(null != requestData && !"".equals(requestData))
		{
			Logger.log("======================transferPayoutFailure_service starts========================" + requestData, "IntegrationService.java", "transferPayoutFailure_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			try
			{
				reqData = new ArrayList<String>();
				reqData.add(requestData);			
				resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("resultHM : " + resultHM, "IntegrationService.java", "transferPayoutFailure_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(null != resultHM)
				{
					String data = (resultHM.containsKey("data") ? (String)resultHM.get("data") : "").trim();
					String subscription_id = (resultHM.containsKey("subscription_id") ? (String)resultHM.get("subscription_id") : "").trim();
					String event_type = (resultHM.containsKey("event_type") ? (String)resultHM.get("event_type") : "").trim();

					Logger.log("data : " + data + "\n subscription_id : " + subscription_id + " :: event_type :: " + event_type, "IntegrationService.java", "transferPayoutFailure_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					remitAPIReqDTO.setSubscription_id(subscription_id);
					remitAPIReqDTO.setWebhookName(event_type);
										
					if(!"".equals(data == null ? "" : data))
					{
						reqData = new ArrayList<String>();
						reqData.add(data);			
						resultHM = trjsonp.readJSONRequestData(reqData);	
						
						Logger.log("resultHM 1 : " + resultHM, "IntegrationService.java", "transferPayoutFailure_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
						if(null != resultHM)
						{
							String id = (resultHM.containsKey("transfer_id") ? (String)resultHM.get("transfer_id") : "").trim();
							String failure_reason_code = (resultHM.containsKey("failure_reason_code") ? (String)resultHM.get("failure_reason_code") : "").trim();
							String failure_description = (resultHM.containsKey("failure_description") ? (String)resultHM.get("failure_description") : "").trim();
							String profileId = (resultHM.containsKey("profile_id") ? (String)resultHM.get("profile_id") : "").trim();
							String occurred_at = (resultHM.containsKey("occurred_at") ? (String)resultHM.get("occurred_at") : "").trim();

							Logger.log("id : " + id + " :: failure_reason_code : " + failure_reason_code + " :: profileId : " + profileId + " :: failure_description : " + failure_description, "IntegrationService.java", "transferPayoutFailure_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
							
							remitAPIReqDTO.setTransferId(id);
							remitAPIReqDTO.setProfileId(profileId);
							remitAPIReqDTO.setAccessToken(failure_description);
							remitAPIReqDTO.setKycReviewId(failure_reason_code);
							remitAPIReqDTO.setDecision(occurred_at);
						}
					}					
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while parsing response : " + requestData, "IntegrationService.java", "transferPayoutFailure_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		WiseIntegrationsController wiseIntgCntrl = new WiseIntegrationsController();

		if(null != remitAPIReqDTO.getTransferId() && !"".equals(remitAPIReqDTO.getTransferId()))
		{
			ArrayList userData = new ArrayList();
			ArrayList userList = new ArrayList();
						
			userData.add(remitAPIReqDTO.getGroupId().trim());
			userData.add(remitAPIReqDTO.getTransferId().trim());
			userData.add("transactions");
			
			try
			{
				userList = wiseIntgCntrl.getWiseWebhookKycReview(userData);	
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling method getWiseWebhookKycReview else : ", "IntegrationService.java", "transferPayoutFailure_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}			
			
			if(null != userList && userList.size() > 0)
			{
				String [] temp = (String []) userList.get(0);
				
				remitAPIReqDTO.setGroupId((temp[0] == null ? "" : temp[0]).trim());
				remitAPIReqDTO.setUserId((temp[1] == null ? "" : temp[1]).trim());
				remitAPIReqDTO.setRgtn((temp[2] == null ? "" : temp[2]).trim());
			}
		}
		
		String requestType = "WEBHOOK_TRANSFER_PAYOUT_FAILURE";
		
		if("transfers#payout-failure".equalsIgnoreCase(remitAPIReqDTO.getWebhookName()))
			requestType = "WEBHOOK_TRANSFER_PAYOUT_FAILURE";
		
		WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

		int insertResult = -1;
				
		if(!"".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
		{
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(requestType);					//2 requestType
			insData.add("");							//3 request
			insData.add(remitAPIReqDTO.getRgtn()); 		//4 rgtn
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
			insData.add(requestData); 					//6 response
			insData.add("S"); 							//7 response
			insData.add(remitAPIReqDTO.getKycReviewId() == null ? "" : remitAPIReqDTO.getKycReviewId()); 	//8 failure_reason_codete
			insData.add(remitAPIReqDTO.getAccessToken() == null ? "" : remitAPIReqDTO.getAccessToken()); 	//9 failure_description
			insData.add(remitAPIReqDTO.getDecision() == null ? "" : remitAPIReqDTO.getDecision()); 			//10 occurred_at
			insData.add(remitAPIReqDTO.getSubscription_id() == null ? "" : remitAPIReqDTO.getSubscription_id()); //11 subscription_id
			
			try
			{
				insertResult = intgCntrl.insertwiseWebhookTransferPayoutFailure(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertwiseWebhookTransferPayoutFailure : " + insData, "IntegrationService.java", "transferPayoutFailure_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			int updRes = -1;
			
			ArrayList updData = new ArrayList();
			TransactionQueriesController txnQrycntrl = new TransactionQueriesController();
			
			updData.add(remitAPIReqDTO.getRgtn());
			updData.add((remitAPIReqDTO.getAccessToken() == null ? "" : remitAPIReqDTO.getAccessToken()).trim());			
			updData.add((remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId()).trim());			
			
			try
			{
				insertResult = txnQrycntrl.updateTxnStatusRemarks(updData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTxnStatusComment : " + insData, "IntegrationService.java", "transferPayoutFailure_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		if(insertResult > -1)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Success");
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Fail");
		}
		
		Logger.log("======================transferPayoutFailure_service Ends========================", "IntegrationService.java", "transferPayoutFailure_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO invoicesBankingpartner(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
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
		
		siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn()); //webhook_id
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
			
		TransactionQueriesController txnQryCntrl = new TransactionQueriesController();
		
		try
		{
			ArrayList userDetails = txnQryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(),"", remitAPIReqDTO.getRgtn());
		
			if(null != userDetails && userDetails.size() > 0)
			{
				String [] temp = (String []) userDetails.get(0);
				
				remitAPIReqDTO.setLoginId((temp[150] == null ? "" : temp[150]).trim());				
				remitAPIReqDTO.setProfileId((temp[197] == null ? "" : temp[197]).trim());
				remitAPIReqDTO.setRegistrationCode((temp[198] == null ? "" : temp[198]).trim());
				remitAPIReqDTO.setTransferId((temp[99] == null ? "" : temp[99]).trim());
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getSenderDetails ", "IntegrationService.java","invoicesBankingpartner_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if("".equals((remitAPIReqDTO.getTransferId() == null ? "" : remitAPIReqDTO.getTransferId()).trim()))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setMessage("Invalid data");
			
			return remitAPIResDTO;
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		WiseIntegrations wiseIntg = new WiseIntegrations();
		
		try 
		{
			resultMap = wiseIntg.invoicesBankingPartner(remitAPIReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in delet invoicesBankingPartner", "IntegrationService.java","invoicesBankingpartner_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0 && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage((resultMap.containsKey("res") ? (String)resultMap.get("res") : "").trim());
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage(("Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO deliveryEstimates(IntegrationsRequestDTO remitAPIReqDTO) throws Throwable
	{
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
		
		siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn()); //webhook_id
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
			
		TransactionQueriesController txnQryCntrl = new TransactionQueriesController();
		
		try
		{
			ArrayList userDetails = txnQryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(),"", remitAPIReqDTO.getRgtn());
		
			if(null != userDetails && userDetails.size() > 0)
			{
				String [] temp = (String []) userDetails.get(0);
				
				remitAPIReqDTO.setLoginId((temp[150] == null ? "" : temp[150]).trim());				
				remitAPIReqDTO.setProfileId((temp[197] == null ? "" : temp[197]).trim());
				remitAPIReqDTO.setRegistrationCode((temp[198] == null ? "" : temp[198]).trim());
				remitAPIReqDTO.setTransferId((temp[99] == null ? "" : temp[99]).trim());
				remitAPIReqDTO.setSendCountry((temp[5] == null ? "" : temp[5]).trim());
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getSenderDetails ", "IntegrationService.java","deliveryEstimates_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if("".equals((remitAPIReqDTO.getTransferId() == null ? "" : remitAPIReqDTO.getTransferId()).trim()))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setMessage("Invalid data");
			
			return remitAPIResDTO;
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		WiseIntegrations wiseIntg = new WiseIntegrations();
		
		try 
		{
			resultMap = wiseIntg.deliveryEstimates(remitAPIReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in delet invoicesBankingPartner", "IntegrationService.java","deliveryEstimates_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0 && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage((resultMap.containsKey("estimatedDeliveryDate") ? (String)resultMap.get("estimatedDeliveryDate") : "").trim());
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage(("Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO netbankingLogininIFR(LoginRequestDTO remitAPIReqDTO) throws Throwable
	{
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
		
		siteValidation.checkMandatoryTxtbox("loginId", "loginId", remitAPIReqDTO.getLoginId());
		siteValidation.checkSpaceValueEntered("loginId", "loginId", remitAPIReqDTO.getLoginId());

		siteValidation.checkMandatoryTxtbox("password", "password", remitAPIReqDTO.getPassword());
		siteValidation.checkSpaceValueEntered("password", "password", remitAPIReqDTO.getPassword());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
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
		IFRIntegrations ifrIntg = new IFRIntegrations();
		
		try 
		{
			resultMap = ifrIntg.netbankingLogin(remitAPIReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in delet netbankingLogin", "IntegrationService.java","netbankingLogininIFR_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0 && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage((resultMap.containsKey("message") ? (String)resultMap.get("message") : "").trim());
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage((resultMap.containsKey("message") ? (String)resultMap.get("message") : "Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO getCustomerAccByCif(LoginRequestDTO remitAPIReqDTO) throws Throwable
	{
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
		
		siteValidation.checkMandatoryTxtbox("loginId", "loginId", remitAPIReqDTO.getLoginId());
		siteValidation.checkSpaceValueEntered("loginId", "loginId", remitAPIReqDTO.getLoginId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "IntegrationService.java",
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
		IFRIntegrations ifrIntg = new IFRIntegrations();
		
		try 
		{
			resultMap = ifrIntg.getCustomerAccounts(remitAPIReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getCustomerAccounts", "IntegrationService.java","getCustomerAccByCif_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0 && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage((resultMap.containsKey("message") ? (String)resultMap.get("message") : "").trim());
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage((resultMap.containsKey("message") ? (String)resultMap.get("message") : "Something went wrong, please try again later.").trim());
		}
		
		return remitAPIResDTO;
	}
}

package com.api.remitGuru.webapi.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.AESEncryptionUtilRXM;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.SingXIntegrations;
import com.api.remitGuru.component.util.ViAmericaIntegrations;
import com.api.remitGuru.component.util.WiseIntegrations;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.ViAmericaIntegrationController;
import com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser;
import com.api.remitGuru.webapi.entity.ReceiverRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RemitimoneyRequestDTO;
import com.api.remitGuru.webapi.entity.SingxApiRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.ViAmericaBeneficiaryRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaCalculateCostResponseDTO;
import com.api.remitGuru.webapi.entity.ViAmericaCountryRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaResponseDTO;
import com.api.remitGuru.webapi.entity.ViAmericaTxnRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaTxnVerifyRequestDTO;
import com.api.remitGuru.webapi.entity.ViapagosRequestDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class ViamericasService {

	public RemitAPIResponseDTO viapagosLogin(RemitAPIRequestDTO remitAPIReqDTO) throws Throwable 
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		ViAmericaIntegrations viaIntg = new ViAmericaIntegrations();		
		Map<String, String> resMap = new HashMap<String, String>();
		ViAmericaRequestDTO requestDto = new ViAmericaRequestDTO();
		
		requestDto.setGroupId(remitAPIReqDTO.getGroupId());
		requestDto.setSendUserId(remitAPIReqDTO.getUserId());
		
		try
		{
			resMap = viaIntg.viapagosLogin(requestDto);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosLogin_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(null != resMap && resMap.size() > -1)
		{
			if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{			
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setToken((String)resMap.get("id_token") == null ? "" : (String)resMap.get("id_token"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage((String)resMap.get("message") == null ? "Something went wrong. Please try again later." : (String)resMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("No api response found");
		}
		
		return remitAPIResDTO;
	}

	public UserDataListResponseDTO viapagosTransactions(RemitAPIRequestDTO remitAPIReqDTO) throws SiteValidationException 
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		ViAmericaIntegrations viaIntg = new ViAmericaIntegrations();		
		Map<String, String> resMap = new HashMap<String, String>();
		ViAmericaRequestDTO requestDto = new ViAmericaRequestDTO();
		ViAmericaIntegrationController viaCntrl = new ViAmericaIntegrationController();
		String token = "";
		
		ArrayList viaData = new ArrayList();
		
		viaData.add(remitAPIReqDTO.getGroupId());
		
		try
		{
			token = viaCntrl.getViapagosDetails(viaData);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosTransactions_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		requestDto.setGroupId(remitAPIReqDTO.getGroupId());
		requestDto.setUserId(remitAPIReqDTO.getUserId());
		
		if("".equals(token == null ? "" : token))
		{
			try
			{
				resMap = viaIntg.viapagosLogin(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosTransactions_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}		
		
			if(null != resMap && resMap.size() > -1)
			{
				if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
					token = ((String)resMap.get("id_token") == null ? "" : (String)resMap.get("id_token")).trim();
			}
		}
		
		ArrayList resList = new ArrayList();

		String transactionNo = "";
		
		if(!"".equals(token == null ? "" : token))
		{
			requestDto.setViaIdToken(token);
			
			resMap = new HashMap<String, String>();
			
			try
			{
				resMap = viaIntg.getTransactions(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosTransactions_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			String res = "";
			
			if(null != resMap && resMap.size() > -1)
			{
				if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
				{
					res = ((String)resMap.get("res") == null ? "" : (String)resMap.get("res")).trim();
				}
			}
			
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

								Map<String, String> txnMap = new HashMap<String, String>();
								
								String transactionStatus = String.valueOf(jsonProductObject.get("transactionStatus") == null ? "" : jsonProductObject.get("transactionStatus")).trim();
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(transactionStatus);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								String currentStatusCode = (String)tempRespMap.get("currentStatusCode") == null ? "" : (String)tempRespMap.get("currentStatusCode");
								
								if("T".equalsIgnoreCase(currentStatusCode))
								{
									txnMap.put("responseMessage", String.valueOf(jsonProductObject.get("responseMessage") == null ? "" : jsonProductObject.get("responseMessage")).trim());
									txnMap.put("transactionNumber", String.valueOf(jsonProductObject.get("transactionNumber") == null ? "" : jsonProductObject.get("transactionNumber")).trim());
									txnMap.put("transactionDate", String.valueOf(jsonProductObject.get("transactionDate") == null ? "" : jsonProductObject.get("transactionDate")).trim());
									txnMap.put("currentStatusDate", ((String)tempRespMap.get("currentStatusDate") == null ? "" : (String)tempRespMap.get("currentStatusDate")).trim());
									txnMap.put("currentStatusCode", currentStatusCode);	
									
									transactionNo += "'"+(String.valueOf(jsonProductObject.get("transactionNumber") == null ? "" : jsonProductObject.get("transactionNumber")).trim())+"',";
									
									resList.add(txnMap);								
								}
							}								
						}
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in parsing response data : " + res , "ViamericasService.java","viapagosTransactions_service", t, Logger.CRITICAL,requestDto.getGroupId());
				}
			}
		}
		
		if(!"".equals(transactionNo) && transactionNo.lastIndexOf(",") > -1)
		{
			transactionNo = transactionNo.substring(0, transactionNo.length()-1);
		}
		
		if(null != resList && resList.size() > 0)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setResponseData(resList);
			remitAPIResDTO.setMessage(transactionNo);
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO viapagosTransactionConfirm(ViAmericaTxnRequestDTO remitAPIReqDTO) throws Throwable 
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

		siteValidation.checkMandatoryTxtbox("transactionNumber", "transactionNumber", remitAPIReqDTO.getTransactionNumber());
		siteValidation.checkSpaceValueEntered("transactionNumber", "transactionNumber", remitAPIReqDTO.getTransactionNumber());
		
		siteValidation.checkMandatoryTxtbox("statusCode", "statusCode", remitAPIReqDTO.getStatusCode());
		siteValidation.checkSpaceValueEntered("statusCode", "statusCode", remitAPIReqDTO.getStatusCode());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		ViAmericaIntegrations viaIntg = new ViAmericaIntegrations();		
		Map<String, String> resMap = new HashMap<String, String>();
		ViAmericaRequestDTO requestDto = new ViAmericaRequestDTO();
		ViAmericaIntegrationController viaCntrl = new ViAmericaIntegrationController();
		String token = "";
		
		ArrayList viaData = new ArrayList();
		
		viaData.add(remitAPIReqDTO.getGroupId());
		
		try
		{
			token = viaCntrl.getViapagosDetails(viaData);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosTransactionConfirm_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		requestDto.setGroupId(remitAPIReqDTO.getGroupId());
		requestDto.setUserId(remitAPIReqDTO.getUserId());
		
		if("".equals(token == null ? "" : token))
		{
			try
			{
				resMap = viaIntg.viapagosLogin(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosTransactionConfirm_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}		
		
			if(null != resMap && resMap.size() > -1)
			{
				if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
					token = ((String)resMap.get("id_token") == null ? "" : (String)resMap.get("id_token")).trim();
			}
		}
		
		resMap = new HashMap<String, String>();
				
		if(!"".equals(token == null ? "" : token))
		{
			remitAPIReqDTO.setViaIdToken(token);
			
			try
			{
				resMap = viaIntg.transactionConfirm(remitAPIReqDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosTransactionConfirm_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
		}
		
		if(null != resMap && resMap.size() > -1)
		{
			if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{			
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((String)resMap.get("responseMessage") == null ? "" : (String)resMap.get("responseMessage"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage((String)resMap.get("responseMessage") == null ? "Something went wrong. Please try again later." : (String)resMap.get("responseMessage"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Technical issue. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO viapagosConfirmPayment(ViapagosRequestDTO remitAPIReqDTO) throws Throwable 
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

		siteValidation.checkMandatoryTxtbox("transactionNumber", "transactionNumber", remitAPIReqDTO.getTransactionNumber());
		siteValidation.checkSpaceValueEntered("transactionNumber", "transactionNumber", remitAPIReqDTO.getTransactionNumber());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		ViAmericaIntegrations viaIntg = new ViAmericaIntegrations();		
		Map<String, String> resMap = new HashMap<String, String>();
		ViAmericaRequestDTO requestDto = new ViAmericaRequestDTO();
		ViAmericaIntegrationController viaCntrl = new ViAmericaIntegrationController();
		String token = "";
		
		ArrayList viaData = new ArrayList();
		
		viaData.add(remitAPIReqDTO.getGroupId());
		
		try
		{
			token = viaCntrl.getViapagosDetails(viaData);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosConfirmPayment_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		requestDto.setGroupId(remitAPIReqDTO.getGroupId());
		requestDto.setUserId(remitAPIReqDTO.getUserId());
		
		if("".equals(token == null ? "" : token))
		{
			try
			{
				resMap = viaIntg.viapagosLogin(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosConfirmPayment_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}		
		
			if(null != resMap && resMap.size() > -1)
			{
				if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
					token = ((String)resMap.get("id_token") == null ? "" : (String)resMap.get("id_token")).trim();
			}
		}
		
		resMap = new HashMap<String, String>();
				
		if(!"".equals(token == null ? "" : token))
		{
			remitAPIReqDTO.setViaIdToken(token);
			
			try
			{
				resMap = viaIntg.transactionConfirmPayment(remitAPIReqDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosConfirmPayment_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
		}
		
		if(null != resMap && resMap.size() > -1)
		{
			if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{			
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((String)resMap.get("responseMessage") == null ? "" : (String)resMap.get("responseMessage"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage((String)resMap.get("responseMessage") == null ? "Something went wrong. Please try again later." : (String)resMap.get("responseMessage"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Technical issue. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public UserDataListResponseDTO getChangesList(RemitAPIRequestDTO remitAPIReqDTO) throws Throwable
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		ViAmericaIntegrations viaIntg = new ViAmericaIntegrations();		
		Map<String, String> resMap = new HashMap<String, String>();
		ViAmericaRequestDTO requestDto = new ViAmericaRequestDTO();
		ViAmericaIntegrationController viaCntrl = new ViAmericaIntegrationController();
		String token = "";
		
		ArrayList viaData = new ArrayList();
		
		viaData.add(remitAPIReqDTO.getGroupId());
		
		try
		{
			token = viaCntrl.getViapagosDetails(viaData);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "getChangesList_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		requestDto.setGroupId(remitAPIReqDTO.getGroupId());
		requestDto.setUserId(remitAPIReqDTO.getUserId());
		
		if("".equals(token == null ? "" : token))
		{
			try
			{
				resMap = viaIntg.viapagosLogin(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "getChangesList_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}		
		
			if(null != resMap && resMap.size() > -1)
			{
				if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
					token = ((String)resMap.get("id_token") == null ? "" : (String)resMap.get("id_token")).trim();
			}
		}
		
		ArrayList resList = new ArrayList();
		String transactionNo = "";
		
		if(!"".equals(token == null ? "" : token))
		{
			requestDto.setViaIdToken(token);
			
			resMap = new HashMap<String, String>();
			
			try
			{
				resMap = viaIntg.getChangesList(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "getChangesList_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			String res = "";
			
			if(null != resMap && resMap.size() > -1)
			{
				if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
				{
					res = ((String)resMap.get("res") == null ? "" : (String)resMap.get("res")).trim();
				}
			}
			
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
							org.json.JSONArray arrJson = new org.json.JSONArray(orderChanges);
							
							if(arrJson.length() == 0)
							{
								Map<String, String> txnMap = new HashMap<String, String>();
								
								txnMap.put("message", "List not found.");
								resList.add(txnMap);
							}
							
							for(int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

								Map<String, String> txnMap = new HashMap<String, String>();
								
								txnMap.put("typeOperation", String.valueOf(jsonProductObject.get("typeOperation") == null ? "" : jsonProductObject.get("typeOperation")).trim());
								txnMap.put("transactionNumber", String.valueOf(jsonProductObject.get("transactionNumber") == null ? "" : jsonProductObject.get("transactionNumber")).trim());
								
								transactionNo += "'"+(String.valueOf(jsonProductObject.get("transactionNumber") == null ? "" : jsonProductObject.get("transactionNumber")).trim())+"',";
								
								resList.add(txnMap);
							}								
						}
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in parsing response data : " + res , "ViamericasService.java","getChangesList_service", t, Logger.CRITICAL,requestDto.getGroupId());
				}
			}
		}
		
		if(!"".equals(transactionNo) && transactionNo.lastIndexOf(",") > -1)
		{
			transactionNo = transactionNo.substring(0, transactionNo.length()-1);
		}
		
		if(null != resList && resList.size() > 0)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setResponseData(resList);
			remitAPIResDTO.setMessage(transactionNo);
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO viapagosConfirmChange(ViAmericaTxnRequestDTO remitAPIReqDTO) throws Throwable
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

		siteValidation.checkMandatoryTxtbox("transactionNumber", "transactionNumber", remitAPIReqDTO.getTransactionNumber());
		siteValidation.checkSpaceValueEntered("transactionNumber", "transactionNumber", remitAPIReqDTO.getTransactionNumber());
		
		siteValidation.checkMandatoryTxtbox("statusCode", "statusCode", remitAPIReqDTO.getStatusCode());
		siteValidation.checkSpaceValueEntered("statusCode", "statusCode", remitAPIReqDTO.getStatusCode());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		ViAmericaIntegrations viaIntg = new ViAmericaIntegrations();		
		Map<String, String> resMap = new HashMap<String, String>();
		ViAmericaRequestDTO requestDto = new ViAmericaRequestDTO();
		ViAmericaIntegrationController viaCntrl = new ViAmericaIntegrationController();
		String token = "";
		
		ArrayList viaData = new ArrayList();
		
		viaData.add(remitAPIReqDTO.getGroupId());
		
		try
		{
			token = viaCntrl.getViapagosDetails(viaData);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosConfirmChange_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		requestDto.setGroupId(remitAPIReqDTO.getGroupId());
		requestDto.setUserId(remitAPIReqDTO.getUserId());
		
		if("".equals(token == null ? "" : token))
		{
			try
			{
				resMap = viaIntg.viapagosLogin(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosConfirmChange_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}		
		
			if(null != resMap && resMap.size() > -1)
			{
				if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
					token = ((String)resMap.get("id_token") == null ? "" : (String)resMap.get("id_token")).trim();
			}
		}
		
		resMap = new HashMap<String, String>();
				
		if(!"".equals(token == null ? "" : token))
		{
			remitAPIReqDTO.setViaIdToken(token);
			
			try
			{
				resMap = viaIntg.confirmChange(remitAPIReqDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viapagosLogin method : " + t, "ViamericasService.java", "viapagosConfirmChange_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
		}
		
		if(null != resMap && resMap.size() > -1)
		{
			if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{			
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((String)resMap.get("responseMessage") == null ? "" : (String)resMap.get("responseMessage"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage((String)resMap.get("responseMessage") == null ? "Something went wrong. Please try again later." : (String)resMap.get("responseMessage"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Technical issue. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO getRRSstatus(ViAmericaTxnVerifyRequestDTO remitAPIReqDTO)  throws Throwable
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
		
		siteValidation.checkMandatoryTxtbox("nickName", "label.common.nickName", remitAPIReqDTO.getNickName());
		siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", remitAPIReqDTO.getNickName());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
	
		Map<String, String> resMap = new HashMap<String, String>();
		Map<String, String> viaResMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		ViAmericaIntegrations viaIntegrations		= new ViAmericaIntegrations();	
		ViAmericaRequestDTO viAmericaRequestDTO 	= new ViAmericaRequestDTO();
		ViAmericaResponseDTO viAmericaResponseDTO 	= new ViAmericaResponseDTO();
		
		viAmericaRequestDTO.setGroupId(remitAPIReqDTO.getGroupId());
		viAmericaRequestDTO.setUserId(remitAPIReqDTO.getUserId());
		viAmericaRequestDTO.setSendUserId(remitAPIReqDTO.getNickName()); //nickname
		
		ArrayList viaUserData = new ArrayList();
		
		try
		{
			viaUserData = viaQryCntrl.getReceiverDetails(remitAPIReqDTO.getUserId(), remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getNickName());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: in calling getReceiverDetails method for loginId : " + remitAPIReqDTO.getUserId(), "ViamericasService.java", "getRRSstatus_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String isViaSignin = "", recipientUuid = "", loginId = "", idSenderGlobal = "";
		
		if(viaUserData.size() > 0 && viaUserData != null)
		{
			for(int x = 0; x < viaUserData.size(); x++) // loop for row
			{
				String [] temp = (String [])viaUserData.get(x);
									
				isViaSignin		= temp[1]	== null ? "" :  temp[1];
				loginId			= temp[0]	== null ? "" :  temp[0];
				idSenderGlobal	= temp[2]	== null ? "" :  temp[2];
				recipientUuid	= temp[3]	== null ? "" :  temp[3];
				viAmericaRequestDTO.setPassword("");
			}				
		}
		
		viAmericaRequestDTO.setEmailId(loginId);
		viAmericaRequestDTO.setDevicekey("123456");
					
		Logger.log("\n userData.size() : " + viaUserData.size() + "\n isViaSignin : " + isViaSignin + "\n recipientUuid : " + recipientUuid + "loginId : " + loginId + "\n idSenderGlobal : " + idSenderGlobal, "ViamericasService.java", "getRRSstatus_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		if("".equals(isViaSignin) && !"".equals(recipientUuid))
		{
			Logger.log("\n call signin api for login id : " + loginId, "ViamericasService.java", "getRRSstatus_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			//call via sign in api				
			viaIntegrations = new ViAmericaIntegrations();
			viaResMap	 	= new HashMap<String, String>();

			try
			{			
				viaResMap = viaIntegrations.viaLogin(viAmericaRequestDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaGetRate for loginId : " + loginId, "ViamericasService.java", "getRRSstatus_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}

			Logger.log("\n Signin api response for loginId " + viAmericaRequestDTO.getEmailId() + " : " + viaResMap.toString(),"ViamericasService.java", "getRRSstatus_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			if(viaResMap != null && viaResMap.size() > 0)
			{
				if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
				{
					if("OTP Sent".equalsIgnoreCase((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message")))
					{
						remitAPIResDTO.setStatus("S");
						remitAPIResDTO.setMessage("OTP Sent");	
						return remitAPIResDTO;
					}
					else
					{
						isViaSignin	= (String)viaResMap.get("id_token") == null ? "" : (String)viaResMap.get("id_token");
						idSenderGlobal = (String)viaResMap.get("idSenderGlobal") == null ? "" : (String)viaResMap.get("idSenderGlobal");
					}
				}
				else
				{
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setMessage((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message"));
					remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+remitAPIReqDTO.getGroupId(),language));
					return remitAPIResDTO;
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+remitAPIReqDTO.getGroupId(),language));
				return remitAPIResDTO;
			}
		}
		
		viAmericaRequestDTO.setIdSenderGlobal(idSenderGlobal);
		viAmericaRequestDTO.setViaIdToken(isViaSignin);
		viAmericaRequestDTO.setRecipientUUID(recipientUuid);
		
		if(!"".equals(isViaSignin) && !"".equals(recipientUuid))
		{	
			viaIntegrations = new ViAmericaIntegrations();
			resMap	 		= new HashMap<String, String>();
			
			try
			{
				resMap = viaIntegrations.getRRSRule(viAmericaRequestDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getRRSRule for loginId : " + loginId, "ViamericasService.java", "getRRSstatus_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
		}
		
		if(null != resMap && resMap.size() > -1)
		{
			if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{			
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((String)resMap.get("customerStatus") == null ? "" : (String)resMap.get("customerStatus"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage((String)resMap.get("message") == null ? "Something went wrong. Please try again later." : (String)resMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Technical issue. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO receiptGenerator(ViAmericaTxnRequestDTO remitAPIReqDTO) throws Throwable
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
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		
		siteValidation.checkMandatoryTxtbox("extension", "extension", remitAPIReqDTO.getExtension());
		siteValidation.checkSpaceValueEntered("extension", "extension", remitAPIReqDTO.getExtension());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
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
		Map<String, String> resMap = new HashMap<String, String>();
		ViAmericaIntegrations viaIntegrations	= new ViAmericaIntegrations();	
		
		String loginId = "", isViaSignin = "";
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
			Logger.log("VIA getTransactionDtl : " +  txnData.size(), "ViamericasService.java", "receiptGenerator_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "ViamericasService.java", "receiptGenerator_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setTransactionUUID((temp[186] == null ? "" : temp[186]).trim());
			loginId = (temp[150] == null ? "" : temp[150]).trim();
		}
		
		remitAPIReqDTO.setLoginId(loginId);
		
		if(null != remitAPIReqDTO.getTransactionUUID() && !"".equals(remitAPIReqDTO.getTransactionUUID()))
		{			
			try
			{
				resMap = viaIntegrations.receiptGenerator(remitAPIReqDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling receiptGenerator for loginId : " + loginId, "ViamericasService.java", "receiptGenerator_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
		}
		
		if(null != resMap && resMap.size() > -1)
		{
			if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{			
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((String)resMap.get("receiptUrl") == null ? "" : (String)resMap.get("receiptUrl"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage((String)resMap.get("message") == null ? "Something went wrong. Please try again later." : (String)resMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Technical issue. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public ViAmericaCalculateCostResponseDTO getPartnersBestRate(ViAmericaCountryRequestDTO remitAPIReqDTO) throws Throwable
	{
		ViAmericaCalculateCostResponseDTO remitAPIResDTO = new ViAmericaCalculateCostResponseDTO();
		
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
		
		siteValidation.checkMandatoryTxtbox("amountToSend", "amountToSend", remitAPIReqDTO.getAmountToSend());
		siteValidation.checkSpaceValueEntered("amountToSend", "amountToSend", remitAPIReqDTO.getAmountToSend());
		
		siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry", remitAPIReqDTO.getSendCountry());
		siteValidation.checkSpaceValueEntered("sendCountry", "sendCountry", remitAPIReqDTO.getSendCountry());
		
		siteValidation.checkMandatoryTxtbox("sendCurrency", "sendCurrency", remitAPIReqDTO.getSendCurrency());
		siteValidation.checkSpaceValueEntered("sendCurrency", "sendCurrency", remitAPIReqDTO.getSendCurrency());
		
		siteValidation.checkMandatoryTxtbox("recvCurrency", "recvCurrency", remitAPIReqDTO.getRecvCurrency());
		siteValidation.checkSpaceValueEntered("recvCurrency", "recvCurrency", remitAPIReqDTO.getRecvCurrency());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
					
		ViAmericaIntegrations viaIntegration = new ViAmericaIntegrations();
		Map<String, String> viaResMap = new HashMap<String, String>();
		Map<String, String> resultMap = new HashMap<String, String>();	
		
		ViAmericaRequestDTO requestDto = new ViAmericaRequestDTO();
		
		String viaRate = "", singxRate = "", wiseRate = "", viaFee = "", singxFee = "", wiseFee = "", singxRecvAmount = "", viaRecvAmount = "", wiseRecvAmount = "";
		
		String BEST_RATES_PARTNERS = (EnvProperties.getPropertyValue("BEST_RATES_PARTNERS_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("BEST_RATES_PARTNERS_"+remitAPIReqDTO.getGroupId())).toUpperCase().trim();
		
		if("".equals(BEST_RATES_PARTNERS == null ? "" : BEST_RATES_PARTNERS))
			BEST_RATES_PARTNERS = (EnvProperties.getPropertyValue("BEST_RATES_PARTNERS") == null ? "" : EnvProperties.getPropertyValue("BEST_RATES_PARTNERS")).toUpperCase().trim();
		
		if(!"".equals(BEST_RATES_PARTNERS == null ? "" : BEST_RATES_PARTNERS) && BEST_RATES_PARTNERS.indexOf(",VIAMERICAS,") > -1 && "US".equalsIgnoreCase(remitAPIReqDTO.getSendCountry()))
		{
			requestDto.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto.setAmount(remitAPIReqDTO.getAmountToSend());
			
			try
			{			
				viaResMap = viaIntegration.viAmericaBestRates(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaIntegration ", "ViamericasService.java", "getPartnersBestRate_Service", t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(viaResMap != null && viaResMap.size() > 0)
			{			
				if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
				{	
					viaRate 		= ((String)viaResMap.get("bestRateFormatted") == null ? "" : (String)viaResMap.get("bestRateFormatted")).trim();
					viaFee			= ((String)viaResMap.get("fees") == null ? "" : (String)viaResMap.get("fees")).trim();
					viaRecvAmount	= ((String)viaResMap.get("totalToBePay") == null ? "" : (String)viaResMap.get("totalToBePay")).trim();
				}
			}
		}
		
		if(!"".equals(BEST_RATES_PARTNERS == null ? "" : BEST_RATES_PARTNERS) && BEST_RATES_PARTNERS.indexOf(",SINGX,") > -1 && ("HK".equalsIgnoreCase(remitAPIReqDTO.getSendCountry()) || "AU".equalsIgnoreCase(remitAPIReqDTO.getSendCountry()) || "SG".equalsIgnoreCase(remitAPIReqDTO.getSendCountry())))
		{
			SingXIntegrations singXIntg = new SingXIntegrations();
			SingxApiRequestDTO singxApiReqDTO = new SingxApiRequestDTO();
			
			singxApiReqDTO.setSendCurrency(remitAPIReqDTO.getSendCurrency());		
			singxApiReqDTO.setReceiverCurrency(remitAPIReqDTO.getRecvCurrency());		
			singxApiReqDTO.setType("Send");		
			singxApiReqDTO.setAmount(remitAPIReqDTO.getAmountToSend());		
			singxApiReqDTO.setTxnFeeType("OUR");		
			singxApiReqDTO.setProductType("Remittance");	
			singxApiReqDTO.setRequestType(remitAPIReqDTO.getRequestType());
			singxApiReqDTO.setGroupId(remitAPIReqDTO.getGroupId());
			
			try 
			{
				resultMap = singXIntg.getExchangeRate(singxApiReqDTO);	
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling getExchangeRate ", "ViamericasService.java","getPartnersBestRate_Service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
			}
			
			if(resultMap != null && resultMap.size() > 0)
			{			
				if("S".equalsIgnoreCase((String)resultMap.get("status") == null ? "" : (String)resultMap.get("status")))
				{	
					singxRate		= (resultMap.get("exchangeRate") == null ? "" : resultMap.get("exchangeRate")).trim();
					singxRecvAmount = (resultMap.get("receiveAmount") == null ? "" : resultMap.get("receiveAmount")).trim();
					singxFee		= (resultMap.get("singxFee") == null ? "" : resultMap.get("singxFee")).trim();
				}
			}
		}
		
		//if(!"".equals(BEST_RATES_PARTNERS == null ? "" : BEST_RATES_PARTNERS) && BEST_RATES_PARTNERS.indexOf(",WISE,") > -1)
		if(!"".equals(BEST_RATES_PARTNERS == null ? "" : BEST_RATES_PARTNERS) && BEST_RATES_PARTNERS.indexOf(",WISE,") > -1 && (!("AU".equalsIgnoreCase(remitAPIReqDTO.getSendCountry()) || "HK".equalsIgnoreCase(remitAPIReqDTO.getSendCountry()))))
		{
			ArrayList quoteData = new ArrayList();
	
			quoteData.add(remitAPIReqDTO.getGroupId());	
			quoteData.add(remitAPIReqDTO.getSendCurrency());
			quoteData.add(remitAPIReqDTO.getRecvCurrency());
			quoteData.add(remitAPIReqDTO.getAmountToSend());
			
			HashMap<String,String> quoteRes = new HashMap<String,String>();
			WiseIntegrations wiseIntegrations = new WiseIntegrations();
			
			try
			{
				quoteRes = wiseIntegrations.createAnonymousQuote(quoteData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR in calling createAnonymousQuote ", "ViamericasService.java","getPartnersBestRate_Service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(quoteRes.size() > 0 && quoteRes != null)
			{
				if(!"".equals((String)quoteRes.get("conversionRate") == null ? "" : (String)quoteRes.get("conversionRate")))
				{
					wiseRate = ((String)quoteRes.get("conversionRate") == null ? "" : (String)quoteRes.get("conversionRate")).trim();
					wiseRecvAmount = ((String)quoteRes.get("convertedAmount") == null ? "" : (String)quoteRes.get("convertedAmount")).trim();
					wiseFee = ((String)quoteRes.get("totalFee") == null ? "" : (String)quoteRes.get("totalFee")).trim();				
				}
			}
		}
		
		Double viaRates = Double.valueOf("".equals(viaRate == null ? "" : viaRate) ? "0.00" : viaRate);
		Double wiseRates = Double.valueOf("".equals(wiseRate == null ? "" : wiseRate) ? "0.00" : wiseRate);
		Double singxRates = Double.valueOf("".equals(singxRate == null ? "" : singxRate) ? "0.00" : singxRate);
		
		Double finalRate = wiseRates > (singxRates>viaRates ? singxRates:viaRates) ? wiseRates:((singxRates>viaRates) ? singxRates:viaRates);  
		
		Logger.log("wiseRates : " + wiseRates + " : viaRates : " + viaRates + " : singxRates : " + singxRates + " : finalRate : " + finalRate, "ViamericasService.java","getPartnersBestRate_Service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		remitAPIResDTO.setStatus("S");
		remitAPIResDTO.setExchangeRate(""+finalRate);
		
		return remitAPIResDTO;
	}

	//RXM specific api
	public String verifyToken(RemitimoneyRequestDTO remitAPIReqDTO) throws Throwable
	{
		String response 	= "Invalid Token";
		String tokenData	= "";
		ArrayList result 	= new ArrayList();
		String token = remitAPIReqDTO.getGetSSOTokenResponse();

		RGUserController rgUser = new RGUserController();
				
		Logger.log(" token : " + token + " token : " + token.length(), "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		// Decrypt Payload Start
		
		if(!"".equals(token) && token.length() > 150)
		{
			try 
			{
				token = AESEncryptionUtilRXM.decrypt(token, "PAYLOAD");
			}	
			catch(Exception e)
			{
				Logger.log("\n Error in decrypt 5 :: ", "ViamericasService.java", "verifyToken_service", e, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
		}
		
		Logger.log(" Decrypt token Payload : " + token, "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		// Decrypt Payload End
		
		TransferRequestJSONParser trjsonp = new TransferRequestJSONParser();

		String success = "false", errorCode = "", error = "", ssoToken = "", resStatus = "", apiStatus = "F", isActive = "N";

		if(!"".equals(token) && token.length() < 150)
		{
			ssoToken = token;
		}
		
		Logger.log(" ssoToken : " + ssoToken, "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		if(!"".equals(token))
		{
			if("".equals(ssoToken))
			{
				try 
				{
					ArrayList ReqData = new ArrayList();
					ReqData.add(token);
					Map responseHm = trjsonp.readJSONRequestData(ReqData);	

					success		= (String)responseHm.get("success");
					ssoToken	= (String)responseHm.get("ssoToken");
					resStatus	= (String)responseHm.get("status");
					errorCode	= (String)responseHm.get("errorCode");
					error		= (String)responseHm.get("error");
					
					Logger.log(" success : " + success + "\n ssoToken : " + ssoToken + "\n resStatus : " + resStatus + "\n errorCode : " + errorCode, "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
				}	
				catch(Exception e)
				{
					Logger.log("\n Error in parsing token Response :: ", "ViamericasService.java", "verifyToken_service", e, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
			}
			
			boolean isTokenValid = false;
			ArrayList tokenVerifyData = new ArrayList();

			tokenVerifyData.add(remitAPIReqDTO.getGroupId()); //groupId
			tokenVerifyData.add(ssoToken); //token

			try
			{
				isTokenValid = rgUser.checkTokenExist(tokenVerifyData);
			}
			catch(Throwable t)
			{
				Logger.log(" Error while calling checkTokenExist : ", "ViamericasService.java", "verifyToken_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}

			Logger.log(" isTokenValid : " + isTokenValid, "ViamericasService.java", "verifyToken_service", null , Logger.INFO,remitAPIReqDTO.getGroupId());

			// Decrypt Token Start
			
			String tokenDecrypted = "";
			
			try 
			{
				tokenDecrypted = AESEncryptionUtilRXM.decrypt(ssoToken, "TOKEN");
			}	
			catch(Exception e)
			{
				Logger.log("\n Error in decrypt 4 :: ", "ViamericasService.java", "verifyToken_service", e, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			Logger.log(" Decrypt token : " + tokenDecrypted, "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			// Decrypt Token End
			
			String[] tokenValue = tokenDecrypted.split("~~");
			
			Calendar date 	= Calendar.getInstance();
			long t 			= date.getTimeInMillis();
			String dateformateprefix= "yyyy-MM-dd";
			String timeformate 		= "HH:mm:ss";
			
			SimpleDateFormat sdf 	= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String predate 			= new SimpleDateFormat(dateformateprefix).format(new Date());
			String postTime 		= new SimpleDateFormat(timeformate).format(new Date());
			String curTime 			= predate + " " + postTime;
			
			Date curDate = sdf.parse(curTime);
			Date expDate = sdf.parse(tokenValue[2]);
			
			Logger.log(" tokenValue[0] : " + tokenValue[0] + "\n tokenValue[1] : " + tokenValue[1] + "\n tokenValue[2] : " + tokenValue[2] + "\n curDate : " + curDate + "\n expDate : " + expDate + "\n result : " + curDate.compareTo(expDate), "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			String customerId = "", sourceChannelId = "", uniqueRequestId = "", emailId = "", product = "", timestamp = "";

			try 
			{
				if(curDate.compareTo(expDate) < 0 && isTokenValid) 
				{
					response = "Valid";
					apiStatus = "S";
					isActive = "Y";
					
					response = response + "~~" + tokenValue[0] + "~~" + tokenValue[1];
				}
				else
				{
					Logger.log("Token Expired : ", "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
					response = "Expired";
				}
			}
			catch(Throwable e)
			{
				response = "Error while Verifying Token";
				Logger.log("error in verifytoken : " + e, "ViamericasService.java", "verifyToken_service", e, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
		}
		else
		{
			Logger.log("Error while decrypting token data : ", "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			response = "Invalid Token Data";
		}
	
		int tokenVerifyRes = -1;
		ArrayList tokenUpdateData = new ArrayList();

		tokenUpdateData.add("RXM"); //groupId
		tokenUpdateData.add(ssoToken); //token
		tokenUpdateData.add(token); //ssoTokenVerifyRequest
		tokenUpdateData.add(response); //ssoTokenVerifyResponse
		tokenUpdateData.add(apiStatus); //apiStatus
		tokenUpdateData.add(isActive); //isActive
		tokenUpdateData.add("SYSTEM"); //updatedBy

		try
		{
			tokenVerifyRes = rgUser.updateTokenVerifyRes(tokenUpdateData);
		}
		catch(Throwable t)
		{
			Logger.log(" Error while updating updateTokenVerifyRes : ", "ViamericasService.java", "verifyToken_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		if(tokenVerifyRes != -1 )
		{
			Logger.log(" TOKEN Verify Successfully : ", "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		}
		else
		{
			Logger.log(" Fail to Verify TOKEN : ", "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		}

		Logger.log(" response : " + response, "ViamericasService.java", "verifyToken_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());

		return response;
	}
	//RXM specific api end

	public RemitAPIResponseDTO viaUpdateBeneficiary(ViAmericaBeneficiaryRequestDTO remitAPIReqDTO) throws Throwable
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
		
		siteValidation.checkMandatoryTxtbox("nickName", "nickName", remitAPIReqDTO.getNickName());
		siteValidation.checkSpaceValueEntered("nickName", "nickName", remitAPIReqDTO.getNickName());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ViamericasService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ReceiverRequestDTO recvAPIReqDto = new ReceiverRequestDTO();
		ReceiverController receiverCntrl = new ReceiverController();
		
		ArrayList<String> userData = new ArrayList<String>();
		
		userData.add(remitAPIReqDTO.getGroupId());
		userData.add(remitAPIReqDTO.getUserId());
		userData.add(""); //loginid
		userData.add(remitAPIReqDTO.getNickName());
		userData.add(""); // search
		
		ArrayList result = new ArrayList<>();;
		
		try
		{
			result = receiverCntrl.getReceiverDetails(userData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getReceiverDetails method", "ViamericasService.java", "viaUpdateBeneficiary_Service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(result != null && result.size() > 0)
		{	
			String mobileCountryCode = "", mobile = "" ,schemeCode = "";
			
			String [] temp	= (String [])result.get(0);
		
			recvAPIReqDto.setGroupId(temp[0] == null ? "" : temp[0]);
			recvAPIReqDto.setUserId(temp[1] == null ? "" : temp[1]);
			recvAPIReqDto.setNickName(temp[3] == null ? "" : temp[3]);			
			recvAPIReqDto.setAccountNo(temp[23] == null ? "" : temp[23]);
			recvAPIReqDto.setBranchCode(temp[25] == null ? "" : temp[25]);
			recvAPIReqDto.setFirstName(temp[6] == null ? "" : temp[6]);
			recvAPIReqDto.setLastName(temp[8] == null ? "" : temp[8]);
			recvAPIReqDto.setMiddleName(temp[7] == null ? "" : temp[7]);
			recvAPIReqDto.setRelationship(temp[34] == null ? "" : temp[34]);
			recvAPIReqDto.setReceiverType(temp[38] == null ? "" : temp[38]);
			recvAPIReqDto.setAccountType(temp[24] == null ? "" : temp[24]);
			recvAPIReqDto.setRecvCountry(temp[46] == null ? "" : temp[46]);
			recvAPIReqDto.setAddress1(temp[11] == null ? "" : temp[11]);
			recvAPIReqDto.setState(temp[13] == null ? "" : temp[13]);
			recvAPIReqDto.setCity(temp[14] == null ? "" : temp[14]);
			recvAPIReqDto.setMobileNo(temp[19] == null ? "" : temp[19]);
			recvAPIReqDto.setAddress2(temp[43] == null ? "" : temp[43]);
			recvAPIReqDto.setZipcode(temp[15] == null ? "" : temp[15]);
			recvAPIReqDto.setMobileNo(temp[19] == null ? "" : temp[19]);
			recvAPIReqDto.setPurposeCode(temp[37] == null ? "" : temp[37]);
			recvAPIReqDto.setRecvUniqueIdValue(temp[58] == null ? "" : temp[58]); //viAmericaReceiverId 
		}
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		ViAmericaIntegrations viaIntegrations		= new ViAmericaIntegrations();				
		ViAmericaBeneficiaryRequestDTO viaReqDto	= new ViAmericaBeneficiaryRequestDTO();
		ViAmericaCountryRequestDTO viaCountryReqDTO = new ViAmericaCountryRequestDTO();
		ViAmericaRequestDTO viAmericaRequestDTO 	= new ViAmericaRequestDTO();
		ViAmericaResponseDTO viAmericaResponseDTO 	= new ViAmericaResponseDTO();
		ArrayList viaUserData = new ArrayList<>();
		Map<String, String> viaResMap = new HashMap<String, String>();
		
		try
		{
			viaUserData = viaQryCntrl.getReceiverDetails(remitAPIReqDTO.getUserId(), remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getNickName());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: in calling getSenderDetails method for loginId : " + remitAPIReqDTO.getUserId(), "ViamericasService.java", "viaUpdateBeneficiary_Service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String isViaSignin = "", viaUUId = "", loginId = "", idSenderGlobal = "", isoCountryCode = "";
		
		if(viaUserData.size() > 0 && viaUserData != null)
		{
			for(int x = 0; x < viaUserData.size(); x++) // loop for row
			{
				String [] temp = (String [])viaUserData.get(x);
									
				isViaSignin		= temp[1]	== null ? "" :  temp[1];
				loginId			= temp[0]	== null ? "" :  temp[0];
				idSenderGlobal	= temp[2]	== null ? "" :  temp[2];
				viaUUId			= temp[3]	== null ? "" :  temp[3];
				isoCountryCode	= temp[4]	== null ? "" :  temp[4];
				viAmericaRequestDTO.setPassword("");
			}				
		}
		
		viAmericaRequestDTO.setEmailId(loginId);
		viAmericaRequestDTO.setDevicekey("123456");
		viAmericaRequestDTO.setGroupId(remitAPIReqDTO.getGroupId());
		viAmericaRequestDTO.setUserId(remitAPIReqDTO.getUserId());
					
		Logger.log("\n userData.size() : " + viaUserData.size() + "\n isViaSignin : " + isViaSignin + "\n viaUUId : " + viaUUId + "\n loginId : " + loginId + "\n idSenderGlobal : " + idSenderGlobal, "ViamericasService.java", "viaUpdateBeneficiary_Service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		if("".equals(isViaSignin))
		{
			Logger.log("\n call signin api " , "ViamericasService.java", "viaUpdateBeneficiary_Service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			//call via sign in api				
			viaIntegrations = new ViAmericaIntegrations();
			viaResMap	 	= new HashMap<String, String>();

			try
			{			
				viaResMap = viaIntegrations.viaLogin(viAmericaRequestDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaGetRate for loginId : " + loginId, "ViamericasService.java", "viaUpdateBeneficiary_Service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}

			Logger.log("\n Signin api response for loginId " + viAmericaRequestDTO.getEmailId() + " : " + viaResMap.toString(),"ViamericasService.java", "viaUpdateBeneficiary_Service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			if(viaResMap != null && viaResMap.size() > 0)
			{
				if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
				{
					if("OTP Sent".equalsIgnoreCase((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message")))
					{
						remitAPIResDTO.setStatus("S");
						remitAPIResDTO.setMessage("OTP Sent");	
						return remitAPIResDTO;
					}
					else
					{
						isViaSignin	= (String)viaResMap.get("id_token") == null ? "" : (String)viaResMap.get("id_token");
						idSenderGlobal = (String)viaResMap.get("idSenderGlobal") == null ? "" : (String)viaResMap.get("idSenderGlobal");
					}
				}
				else
				{
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setMessage((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message"));
					remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+remitAPIReqDTO.getGroupId(),language));
					return remitAPIResDTO;
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+remitAPIReqDTO.getGroupId(),language));
				return remitAPIResDTO;
			}
		}
		
		if(!"".equals(isViaSignin))
		{			
			try
			{	
				Map<String, String> viaStateData = new HashMap<String, String>();
				
				viaCountryReqDTO.setViaIdToken(isViaSignin);
				viaCountryReqDTO.setUserId(remitAPIReqDTO.getUserId());
				viaCountryReqDTO.setLoginId(loginId);
				viaCountryReqDTO.setIdCountry(isoCountryCode);
				viaCountryReqDTO.setGroupId(remitAPIReqDTO.getGroupId());
				viaCountryReqDTO.setState(recvAPIReqDto.getState());
				
				Logger.log("viaCountryReqDTO : " + viaCountryReqDTO.toString()
				, "ViamericasService.java","viaUpdateBeneficiary_Service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
				
				try
				{
					viaStateData = viaIntegrations.getCountriesState(viaCountryReqDTO);
				}
				catch(Throwable t)
				{
					Logger.log("Error while getCountriesState : " + recvAPIReqDto.getState(), "ViamericasService.java", "viaUpdateBeneficiary_Service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
									
				if(viaStateData != null && viaStateData.size() > 0)
				{
					viaReqDto.setStateId(viaStateData.get(recvAPIReqDto.getState()));
					
					if("".equals((String)viaReqDto.getStateId() == null ? "" : (String)viaReqDto.getStateId()))
						viaReqDto.setStateId(viaStateData.get("stateId"));
						
				}
									
				if("".equals((String)viaReqDto.getStateId() == null ? "" : (String)viaReqDto.getStateId()))
				{
					ArrayList stateData = new ArrayList();
					ArrayList stateDetails = new ArrayList();
					CountryController countryCntrl = new CountryController();
					
					stateData.add(remitAPIReqDTO.getGroupId());
					stateData.add(recvAPIReqDto.getRecvCountry());
					stateData.add(recvAPIReqDto.getState());
					
					try
					{
						stateDetails = countryCntrl.getStateDetails(stateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getStateDetails", "ViamericasService.java", "viaUpdateBeneficiary_Service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
					}
					
					if(stateDetails.size() > 0 && stateDetails != null)
					{
						for(int x = 0; x < stateDetails.size(); x++) // loop for row
						{
							String [] temp = (String [])stateDetails.get(x);
							
							if(recvAPIReqDto.getState().equalsIgnoreCase(temp[1] == null ? "" : temp[1]) && "Y".equalsIgnoreCase(temp[3] == null ? "" : temp[3]))
							{
								viaReqDto.setStateId(temp[2] == null ? "" : temp[2]);
								break;
							}
						}
					}
				}
				
				viaReqDto.setName((recvAPIReqDto.getFirstName() == null ? "" : recvAPIReqDto.getFirstName()).trim());
				viaReqDto.setLastName((recvAPIReqDto.getLastName() == null ? "" : recvAPIReqDto.getLastName()).trim());
				viaReqDto.setSecondLastName((recvAPIReqDto.getMiddleName() == null ? "" : recvAPIReqDto.getMiddleName()).trim());
				viaReqDto.setPhone((recvAPIReqDto.getMobileNo()).replace("-", "").replace("+", "").trim());					
				viaReqDto.setBirthDate("");
				viaReqDto.setAddressLine1((recvAPIReqDto.getAddress1() == null ? "" : recvAPIReqDto.getAddress1()).trim());
				viaReqDto.setAddressLine2((recvAPIReqDto.getAddress2() == null ? "" : recvAPIReqDto.getAddress2()).trim());
				viaReqDto.setCountryId(viaCountryReqDTO.getIdCountry().trim());
				viaReqDto.setCityName((recvAPIReqDto.getCity() == null ? "" : recvAPIReqDto.getCity()).trim());
				viaReqDto.setNickName((recvAPIReqDto.getNickName() == null ? "" : recvAPIReqDto.getNickName()).trim());
				viaReqDto.setFavorite(false);
				viaReqDto.setRoutingNumber((recvAPIReqDto.getBranchCode() == null ? "" : recvAPIReqDto.getBranchCode()).trim());
				viaReqDto.setAccountNumber((recvAPIReqDto.getAccountNo() == null ? "" : recvAPIReqDto.getAccountNo()).trim());
				viaReqDto.setAccountType((recvAPIReqDto.getAccountType() == null ? "" : recvAPIReqDto.getAccountType()).trim());
				viaReqDto.setIdSenderGlobal(idSenderGlobal);
				viaReqDto.setViaIdToken(isViaSignin);
				viaReqDto.setGroupId(recvAPIReqDto.getGroupId());
				viaReqDto.setUserId(recvAPIReqDto.getUserId());
				viaReqDto.setLoginId(loginId);
				viaReqDto.setRelationship(recvAPIReqDto.getRelationship() == null ? "" : recvAPIReqDto.getRelationship());
				viaReqDto.setIntendedUseFounds(recvAPIReqDto.getPurposeCode() == null ? "" : recvAPIReqDto.getPurposeCode());
				
				Logger.log("viaReqDto : " + viaReqDto.toString()
				, "ViamericasService.java", "viaUpdateBeneficiary_Service", null, Logger.INFO,recvAPIReqDto.getGroupId());
				
				Map<String, String> respMap = new HashMap<>();
						
				if(!"".equals(recvAPIReqDto.getRecvUniqueIdValue() == null ? "" : recvAPIReqDto.getRecvUniqueIdValue()))
					viaReqDto.setRecipientuuid((recvAPIReqDto.getRecvUniqueIdValue() == null ? "" : recvAPIReqDto.getRecvUniqueIdValue()).trim());
				else
					viaReqDto.setRecipientuuid(viaUUId);
				
				try
				{
					respMap = viaIntegrations.updateBeneficiary(viaReqDto);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in updateBeneficiary  ", "ViamericasService.java", "viaUpdateBeneficiary_Service", t, Logger.CRITICAL,recvAPIReqDto.getGroupId());
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("4055");
					remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaTechnicalError_"+recvAPIReqDto.getGroupId(),language));
					
					return remitAPIResDTO;
				}
				
				if(null != respMap && "S".equalsIgnoreCase(respMap.get("status") == null ? "" : respMap.get("status")))
				{
					remitAPIResDTO.setStatus("S");
					remitAPIResDTO.setMessage(respMap.get("message") == null ? "" : respMap.get("message"));
				}
				else
				{
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorMessage(respMap.get("validations") == null ? "Something went wrong." : respMap.get("validations"));
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in updateBeneficiary  ", "ViamericasService.java", "viaUpdateBeneficiary_Service", t, Logger.CRITICAL,recvAPIReqDto.getGroupId());
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("4055");
				remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaTechnicalError_"+recvAPIReqDto.getGroupId(),language));
			}
		}
		
		return remitAPIResDTO;
	}
}

package com.api.remitGuru.webapi.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.HelloPaisaIntegrations;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.HelloPaisaRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class HelloPaisaService {
	
	public RemitAPIResponseDTO createTransaction(HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "createTransaction";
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
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"HelloPaisaService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "HelloPaisaService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		HelloPaisaIntegrations hpIntg = new HelloPaisaIntegrations();

		try 
		{
			resultMap = hpIntg.postTransaction(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling helloPaisaPostTransaction", "HelloPaisaService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO checkStatus(HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "checkStatus";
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
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"HelloPaisaService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "HelloPaisaService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		HelloPaisaIntegrations hpIntg = new HelloPaisaIntegrations();

		try 
		{
			resultMap = hpIntg.checkStatus(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling helloPaisacheckStatus", "HelloPaisaService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO checkAgentBalance(HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "checkAgentBalance";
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
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "HelloPaisaService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "HelloPaisaService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		HelloPaisaIntegrations hpIntg = new HelloPaisaIntegrations();

		try 
		{
			resultMap = hpIntg.checkAgentBalance(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling checkAgentBalance", "HelloPaisaService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO getAgentRates(HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "getAgentRates";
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
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"HelloPaisaService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "HelloPaisaService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		HelloPaisaIntegrations hpIntg = new HelloPaisaIntegrations();

		try 
		{
			resultMap = hpIntg.getAgentRates(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getAgentRates", "HelloPaisaService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO getAgentRatesV3(HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "getAgentRatesV3";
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
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"HelloPaisaService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "HelloPaisaService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		HelloPaisaIntegrations hpIntg = new HelloPaisaIntegrations();

		try 
		{
			resultMap = hpIntg.getAgentRatesV3(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getAgentRatesV3", "HelloPaisaService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO getAgentBanks(HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "getAgentBanks";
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
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"HelloPaisaService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "HelloPaisaService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		HelloPaisaIntegrations hpIntg = new HelloPaisaIntegrations();

		try 
		{
			resultMap = hpIntg.getAgentBanks(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getAgentBanks", "HelloPaisaService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO getQuote(HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "getQuote";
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
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"HelloPaisaService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "HelloPaisaService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		HelloPaisaIntegrations hpIntg = new HelloPaisaIntegrations();

		try 
		{
			resultMap = hpIntg.getQuote(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getQuote", "HelloPaisaService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO confirmQuote(HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "confirmQuote";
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
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"HelloPaisaService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "HelloPaisaService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		HelloPaisaIntegrations hpIntg = new HelloPaisaIntegrations();

		try 
		{
			resultMap = hpIntg.confirmQuote(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling confirmQuote", "HelloPaisaService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	
	public RemitAPIResponseDTO cancelQuote(HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "cancelQuote";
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
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"HelloPaisaService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "HelloPaisaService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		HelloPaisaIntegrations hpIntg = new HelloPaisaIntegrations();

		try 
		{
			resultMap = hpIntg.cancelQuote(remitAPIReqDTO);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling cancelQuote", "HelloPaisaService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setStatus("S");
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}

}

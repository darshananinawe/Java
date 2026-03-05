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
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.WizzFinancialIntegrations;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.WizzFinancialRequestDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class WizzFinIntegrationService {
	
	public RemitAPIResponseDTO authentication(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "authentication";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.getAccessToken(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling authentication", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO createIndividualCustomer(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "createIndividualCustomer";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.createIndividualCustomer(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling createIndividualCustomer", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	
	public RemitAPIResponseDTO addCustomerAddress(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "addCustomerAddress";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.addCustomerAddress(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling addCustomerAddress", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
		
	}
	
	public RemitAPIResponseDTO deleteCustomerAddress(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "deleteCustomerAddress";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.deleteCustomerAddress(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling deleteCustomerAddress", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO addCustomerPhone(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "addCustomerPhone";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.addCustomerPhone(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling addCustomerPhone", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	
	public RemitAPIResponseDTO deleteCustomerPhone(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "deleteCustomerAddress";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.deleteCustomerPhone(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling deleteCustomerPhone", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO addCustomerIdentityDocument(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "addCustomerIdentityDocument";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.addCustomerIdentityDocument(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling addCustomerIdentityDocument", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO updateIndividualCustomer(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "updateIndividualCustomer";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.updateIndividualCustomer(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling updateIndividualCustomer", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO addBeneficiaryIndividual(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "addBeneficiaryIndividual";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.addBeneficiaryIndividual(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling addBeneficiaryIndividual", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO getCustomerStatusReasons(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "getCustomerStatusReasons";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.getCustomerStatusReasons(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling getCustomerStatusReasons", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	

	public RemitAPIResponseDTO addBankAccount(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "addBankAccount";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.addBankAccount(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling addBankAccount", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO deleteBankAccount(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "deleteBankAccount";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.deleteBankAccount(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling deleteBankAccount", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO validateBankAccount(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "validateBankAccount";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.validateBankAccount(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling validateBankAccount", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO createQuote(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "createQuote";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.createQuote(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling createQuote", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO addNewTransferWithFundingPayment(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "addNewTransferWithFundingPayment";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.addNewTransferWithFundingPayment(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling addNewTransferWithFundingPayment", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO getPaymentDetails(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "getPaymentDetails";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.getPaymentDetails(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling getPaymentDetails", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO cancelPayment(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "cancelPayment";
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
		
//		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
//		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.cancelPayment(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling cancelPayment", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO downloadPaymentReceipt(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "downloadPaymentReceipt";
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.downloadPaymentReceipt(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling downloadPaymentReceipt", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO addNewFile(WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "downloadPaymentReceipt";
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
		
		siteValidation.checkMandatoryTxtbox("docType", "docType", remitAPIReqDTO.getDocType());
		siteValidation.checkSpaceValueEntered("docType", "docType", remitAPIReqDTO.getDocType());
		siteValidation.validateMessage("docType", "docType", remitAPIReqDTO.getDocType());
		
		siteValidation.checkMandatoryTxtbox("docName", "docName", remitAPIReqDTO.getDocName());
		siteValidation.checkSpaceValueEntered("docName", "docName", remitAPIReqDTO.getDocName());
		siteValidation.validateLength("docName", "docName", remitAPIReqDTO.getDocName(),1,100);
		
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "WizzFinIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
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

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		WizzFinancialIntegrations wizzIntg = new WizzFinancialIntegrations();

		try {
			resultMap = wizzIntg.addNewFile(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling addNewFile", "WizzFinIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		userList.add(resultMap);
		remitAPIResDTO.setResponseData(userList);
		
		return remitAPIResDTO;
	}
}

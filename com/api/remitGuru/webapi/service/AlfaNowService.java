package com.api.remitGuru.webapi.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.AlfaNowIntegrations;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AlfaNowIntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.webapi.entity.AlfaNowPayoutRequestDTO;
import com.api.remitGuru.webapi.entity.AlfaNowReceiverParterRequestDTO;
import com.api.remitGuru.webapi.entity.AlfaNowResponseDTO;
import com.api.remitGuru.webapi.entity.AlfaNowTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class AlfaNowService {

	private static final String logFileName = "AlfaNowIntegration";

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public AlfaNowResponseDTO getPayoutAgents(AlfaNowPayoutRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("agentType", "agentType", requestDto.getAgentType());
		siteValidation.checkSpaceValueEntered("agentType", "agentType", requestDto.getAgentType());
		siteValidation.checkStringValue("agentType", "agentType", requestDto.getAgentType());
		siteValidation.validateLength("agentType", "agentType", requestDto.getAgentType(), 1, 5);

		siteValidation.checkMandatoryTxtbox("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.validateLength("countryCode", "countryCode", requestDto.getCountryCode(), 2, 5);

		siteValidation.checkMandatoryTxtbox("currencyCode", "currencyCode", requestDto.getCurrencyCode());
		siteValidation.checkSpaceValueEntered("currencyCode", "currencyCode", requestDto.getCurrencyCode());
		siteValidation.checkStringValue("currencyCode", "currencyCode", requestDto.getCurrencyCode());
		siteValidation.validateLength("currencyCode", "currencyCode", requestDto.getCurrencyCode(), 2, 5);

		siteValidation.checkMandatoryTxtbox("deliveryMode", "deliveryMode", requestDto.getDeliveryMode());
		siteValidation.checkSpaceValueEntered("deliveryMode", "deliveryMode", requestDto.getDeliveryMode());
		siteValidation.checkStringValue("deliveryMode", "deliveryMode", requestDto.getDeliveryMode());
		siteValidation.validateLength("deliveryMode", "deliveryMode", requestDto.getDeliveryMode(), 1, 5);

		siteValidation.checkMandatoryTxtbox("transferType", "transferType", requestDto.getTransferType());
		siteValidation.checkSpaceValueEntered("transferType", "transferType", requestDto.getTransferType());
		siteValidation.checkStringValue("transferType", "transferType", requestDto.getTransferType());
		siteValidation.validateLength("transferType", "transferType", requestDto.getTransferType(), 1, 5);

		if (requestDto.getLimit() != null && !requestDto.getLimit().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("limit", "limit", requestDto.getLimit());
			siteValidation.checkSpaceValueEntered("limit", "limit", requestDto.getLimit());
			siteValidation.checkNumberValue("limit", "limit", requestDto.getLimit());
		}

		if (requestDto.getOffset() != null && !requestDto.getOffset().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("offset", "offset", requestDto.getOffset());
			siteValidation.checkSpaceValueEntered("offset", "offset", requestDto.getOffset());
			siteValidation.checkNumberValue("offset", "offset", requestDto.getOffset());
		}

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();

		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Group.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + requestDto.getGroupId(), SQLRepository.getDBLanguage(requestDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		String status = "F";

		try {
			AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getAgentType() == null ? "" : requestDto.getAgentType());
			userData.add(requestDto.getCountryCode() == null ? "" : requestDto.getCountryCode());
			userData.add(requestDto.getCurrencyCode() == null ? "" : requestDto.getCurrencyCode());
			userData.add(requestDto.getDeliveryMode() == null ? "" : requestDto.getDeliveryMode());
			userData.add(requestDto.getTransferType() == null ? "" : requestDto.getTransferType());

			userData.add(requestDto.getLimit() == null ? "" : requestDto.getLimit());
			userData.add(requestDto.getOffset() == null ? "" : requestDto.getOffset());

			Map<String, Object> resultData = controller.getPayoutAgents(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting payout agents.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in getPayoutAgents", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in while getting payout agents.");
			responseDTO.setStatus(status);
		} else {
			responseDTO.setMessage("Payout agents fetched successfully.");
			responseDTO.setStatus(status);
		}

		return responseDTO;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public AlfaNowResponseDTO getPayoutAgentBranches(AlfaNowPayoutRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		siteValidation.checkSpaceValueEntered("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		// siteValidation.checkStringValue("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		// siteValidation.checkIntegerValue("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		siteValidation.validateLength("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId(), 1, 10);

		if (requestDto.getDeliveryMode() != null && !requestDto.getDeliveryMode().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("deliveryMode", "deliveryMode", requestDto.getDeliveryMode());
			siteValidation.checkSpaceValueEntered("deliveryMode", "deliveryMode", requestDto.getDeliveryMode());
			siteValidation.checkStringValue("deliveryMode", "deliveryMode", requestDto.getDeliveryMode());
			siteValidation.validateLength("deliveryMode", "deliveryMode", requestDto.getDeliveryMode(), 1, 5);
		}

		if (requestDto.getLimit() != null && !requestDto.getLimit().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("limit", "limit", requestDto.getLimit());
			siteValidation.checkSpaceValueEntered("limit", "limit", requestDto.getLimit());
			siteValidation.checkNumberValue("limit", "limit", requestDto.getLimit());
		}

		if (requestDto.getOffset() != null && !requestDto.getOffset().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("offset", "offset", requestDto.getOffset());
			siteValidation.checkSpaceValueEntered("offset", "offset", requestDto.getOffset());
			siteValidation.checkNumberValue("offset", "offset", requestDto.getOffset());
		}

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();

		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Group.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + requestDto.getGroupId(), SQLRepository.getDBLanguage(requestDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		String status = "F";

		try {
			AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getDeliveryMode() == null ? "" : requestDto.getDeliveryMode());
			userData.add(requestDto.getPayoutAgentId() == null ? "" : requestDto.getPayoutAgentId());
			userData.add(requestDto.getLimit() == null ? "" : requestDto.getLimit());
			userData.add(requestDto.getOffset() == null ? "" : requestDto.getOffset());

			Map<String, Object> resultData = controller.getPayoutAgentBranches(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting payout agent branches.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in getPayoutAgentBranches", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error occurred while getting payout agent branches.");
			responseDTO.setStatus(status);
		} else {
			responseDTO.setMessage("Payout agent branches fetched successfully.");
			responseDTO.setStatus(status);
		}

		return responseDTO;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public AlfaNowResponseDTO transactionInitialize(AlfaNowTransactionRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		siteValidation.checkSpaceValueEntered("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		siteValidation.checkIntegerValue("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		siteValidation.validateLength("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId(), 1, 10);

		siteValidation.checkMandatoryTxtbox("payoutAgentBranchId", "payoutAgentBranchId", requestDto.getPayoutAgentBranchId());
		siteValidation.checkSpaceValueEntered("payoutAgentBranchId", "payoutAgentBranchId", requestDto.getPayoutAgentBranchId());
		siteValidation.checkIntegerValue("payoutAgentBranchId", "payoutAgentBranchId", requestDto.getPayoutAgentBranchId());
		siteValidation.validateLength("payoutAgentBranchId", "payoutAgentBranchId", requestDto.getPayoutAgentBranchId(), 1, 10);

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();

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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Group.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + requestDto.getGroupId(), SQLRepository.getDBLanguage(requestDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		String status = "F";

		try {
			AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getPayoutAgentId() == null ? "" : requestDto.getPayoutAgentId());
			userData.add(requestDto.getPayoutAgentBranchId() == null ? "" : requestDto.getPayoutAgentBranchId());

			Map<String, Object> resultData = controller.transactionInitialize(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting transaction initialization details.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in transactionInitialize", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in while getting transaction initialization details.");
			responseDTO.setStatus(status);
		} else {
			responseDTO.setMessage("Transaction initialization details fetched successfully.");
			responseDTO.setStatus(status);
		}

		return responseDTO;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public AlfaNowResponseDTO transactionValidation(AlfaNowTransactionRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("senEnglishName", "senEnglishName", requestDto.getSenEnglishName());
		siteValidation.checkSpaceValueEntered("senEnglishName", "senEnglishName", requestDto.getSenEnglishName());
		siteValidation.validateName("senEnglishName", "senEnglishName", requestDto.getSenEnglishName());
		siteValidation.validateLength("senEnglishName", "senEnglishName", requestDto.getSenEnglishName(), 1, 80);

//		siteValidation.checkMandatoryTxtbox("senCountryOfBirth", "senCountryOfBirth", requestDto.getSenCountryOfBirth());
//		siteValidation.checkSpaceValueEntered("senCountryOfBirth", "senCountryOfBirth", requestDto.getSenCountryOfBirth());
//		siteValidation.checkStringValue("senCountryOfBirth", "senCountryOfBirth", requestDto.getSenCountryOfBirth());
//		siteValidation.validateLength("senCountryOfBirth", "senCountryOfBirth", requestDto.getSenCountryOfBirth(), 2, 2);

//		siteValidation.checkMandatoryTxtbox("senDateOfBirth", "senDateOfBirth", requestDto.getSenDateOfBirth());
//		siteValidation.checkSpaceValueEntered("senDateOfBirth", "senDateOfBirth", requestDto.getSenDateOfBirth());
//		if (!"".equals(requestDto.getSenDateOfBirth()) && null != requestDto.getSenDateOfBirth()) {
//			siteValidation.validateLength("senDateOfBirth", "senDateOfBirth", requestDto.getSenDateOfBirth(), 8, 10);
//			if (requestDto.getSenDateOfBirth().indexOf("-") > -1) {
//				String temp[] = requestDto.getSenDateOfBirth().split("-", -1);
//				if (temp.length > 2) {
//					siteValidation.validateDOB("senDateOfBirth", "senDateOfBirth", "senDateOfBirth", "label.common.dateOfBirth", "label.common.monthOfBirth", "label.common.yearOfBirth", temp[2], temp[1], temp[0]);
//				} else {
//					siteValidation.addErrorMessage("senDateOfBirth", "constraint.AssertValid.violated", "context", "senDateOfBirth", requestDto.getSenDateOfBirth());
//				}
//			} else {
//				siteValidation.addErrorMessage("senDateOfBirth", "constraint.AssertValid.violated", "context", "senDateOfBirth", requestDto.getSenDateOfBirth());
//			}
//		}

		siteValidation.checkMandatoryTxtbox("senEmailId", "senEmailId", requestDto.getSenEmailId());
		siteValidation.checkSpaceValueEntered("senEmailId", "senEmailId", requestDto.getSenEmailId());
		siteValidation.validateEmailId("senEmailId", "senEmailId", requestDto.getSenEmailId());

		siteValidation.validateAddress("senEngAddress", "label.common.address", requestDto.getSenEngAddress());
		siteValidation.checkSpaceValueEntered("senEngAddress", "label.common.address", requestDto.getSenEngAddress());
		siteValidation.validateLength("senEngAddress", "senEngAddress", requestDto.getBenAddress(), 1, 120);

//		siteValidation.checkMandatoryTxtbox("senEngCity", "senEngCity", requestDto.getSenEngCity());
//		siteValidation.validateCityState("senEngCity", "senEngCity", requestDto.getSenEngCity());
//		siteValidation.validateLength("senEngCity", "senEngCity", requestDto.getSenEngCity(), 1, 50);
//		siteValidation.checkSpaceValueEntered("senEngCity", "senEngCity", requestDto.getSenEngCity());

//		siteValidation.checkMandatoryTxtbox("senEngPoBox", "senEngPoBox", requestDto.getSenEngPoBox());
//		siteValidation.checkSpaceValueEntered("senEngPoBox", "senEngPoBox", requestDto.getSenEngPoBox());
//		siteValidation.validateLength("senEngPoBox", "senEngPoBox", requestDto.getSenEngPoBox(), 1, 50);

//		siteValidation.checkSpaceValueEntered("senGender", "senGender", requestDto.getSenGender());
//		siteValidation.checkStringValue("senGender", "senGender", requestDto.getSenGender());
//		siteValidation.validateLength("senGender", "senGender", requestDto.getSenGender(), 1, 1);

		siteValidation.checkMandatoryTxtbox("senMobilePhone", "senMobilePhone", requestDto.getSenMobilePhone());
		siteValidation.checkSpaceValueEntered("senMobilePhone", "senMobilePhone", requestDto.getSenMobilePhone());
		siteValidation.validateLength("senMobilePhone", "senMobilePhone", requestDto.getSenMobilePhone(), 7, 15);

		siteValidation.checkStringValue("senNationality", "senNationality", requestDto.getSenNationality());
		siteValidation.validateLength("senNationality", "senNationality", requestDto.getSenNationality(), 2, 3);
		siteValidation.checkSpaceValueEntered("senNationality", "senNationality", requestDto.getSenNationality());

//		siteValidation.checkMandatoryTxtbox("senOccupation", "senOccupation", requestDto.getSenOccupation());
//		siteValidation.checkNumberValue("senOccupation", "senOccupation", requestDto.getSenOccupation());
//		siteValidation.validateLength("senOccupation", "senOccupation", requestDto.getSenOccupation(), 1, 50);

//		siteValidation.checkMandatoryTxtbox("senPlaceOfIssue", "senPlaceOfIssue", requestDto.getSenPlaceOfIssue());
//		siteValidation.checkNumberValue("senPlaceOfIssue", "senPlaceOfIssue", requestDto.getSenPlaceOfIssue());
//		siteValidation.validateLength("senPlaceOfIssue", "senPlaceOfIssue", requestDto.getSenPlaceOfIssue(), 1, 25);

		siteValidation.checkMandatoryTxtbox("benEnglishName", "benEnglishName", requestDto.getBenEnglishName());
		siteValidation.checkSpaceValueEntered("benEnglishName", "benEnglishName", requestDto.getBenEnglishName());
		siteValidation.validateName("benEnglishName", "benEnglishName", requestDto.getBenEnglishName());
		siteValidation.validateLength("benEnglishName", "benEnglishName", requestDto.getBenEnglishName(), 1, 80);

//		siteValidation.checkSpaceValueEntered("benGender", "benGender", requestDto.getBenGender());
//		siteValidation.checkStringValue("benGender", "benGender", requestDto.getBenGender());
//		siteValidation.validateLength("benGender", "benGender", requestDto.getBenGender(), 1, 1);

		siteValidation.checkMandatoryTxtbox("benAccountNo", "benAccountNo", requestDto.getBenAccountNo());
		siteValidation.checkSpaceValueEntered("benAccountNo", "benAccountNo", requestDto.getBenAccountNo());
		siteValidation.validateLength("benAccountNo", "benAccountNo", requestDto.getBenAccountNo(), 1, 50);

		siteValidation.validateAddress("benAddress", "benAddress", requestDto.getBenAddress());
		siteValidation.checkSpaceValueEntered("benAddress", "benAddress", requestDto.getBenAddress());
		siteValidation.validateLength("benAddress", "benAddress", requestDto.getBenAddress(), 1, 120);

//		siteValidation.checkMandatoryTxtbox("benContactNo", "benContactNo", requestDto.getBenContactNo());
//		siteValidation.checkSpaceValueEntered("benContactNo", "benContactNo", requestDto.getBenContactNo());
//		siteValidation.validateLength("benContactNo", "benContactNo", requestDto.getBenContactNo(), 1, 50);
//
//		siteValidation.checkMandatoryTxtbox("benDob", "benDob", requestDto.getBenDob());
//		siteValidation.checkSpaceValueEntered("benDob", "benDob", requestDto.getBenDob());
//		if (!"".equals(requestDto.getBenDob()) && null != requestDto.getBenDob()) {
//			siteValidation.validateLength("benDob", "benDob", requestDto.getBenDob(), 8, 10);
//			if (requestDto.getBenDob().indexOf("-") > -1) {
//				String temp[] = requestDto.getBenDob().split("-", -1);
//				if (temp.length > 2) {
//					siteValidation.validateDOB("benDob", "benDob", "benDob", "label.common.dateOfBirth", "label.common.monthOfBirth", "label.common.yearOfBirth", temp[2], temp[1], temp[0]);
//				} else {
//					siteValidation.addErrorMessage("benDob", "constraint.AssertValid.violated", "context", "benDob", requestDto.getBenDob());
//				}
//			} else {
//				siteValidation.addErrorMessage("benDob", "constraint.AssertValid.violated", "context", "benDob", requestDto.getBenDob());
//			}
//		}

//		siteValidation.checkStringValue("benNationality", "benNationality", requestDto.getBenNationality());
//		siteValidation.validateLength("benNationality", "benNationality", requestDto.getBenNationality(), 2, 3);
//		siteValidation.checkSpaceValueEntered("benNationality", "benNationality", requestDto.getBenNationality());

		siteValidation.checkMandatoryTxtbox("benRelation", "benRelation", requestDto.getBenRelation());
		siteValidation.checkNumberValue("benRelation", "benRelation", requestDto.getBenRelation());
		siteValidation.validateLength("benRelation", "benRelation", requestDto.getBenRelation(), 1, 25);

		siteValidation.checkMandatoryTxtbox("deliveryMode", "deliveryMode", requestDto.getDeliveryMode());
		siteValidation.checkStringValue("deliveryMode", "deliveryMode", requestDto.getDeliveryMode());
		siteValidation.validateLength("deliveryMode", "deliveryMode", requestDto.getDeliveryMode(), 1, 5);

		siteValidation.checkMandatoryTxtbox("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		siteValidation.checkSpaceValueEntered("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		siteValidation.checkIntegerValue("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId());
		siteValidation.validateLength("payoutAgentId", "payoutAgentId", requestDto.getPayoutAgentId(), 1, 10);

		siteValidation.checkMandatoryTxtbox("payoutAgentBranchId", "payoutAgentBranchId", requestDto.getPayoutAgentBranchId());
		siteValidation.checkSpaceValueEntered("payoutAgentBranchId", "payoutAgentBranchId", requestDto.getPayoutAgentBranchId());
		siteValidation.checkIntegerValue("payoutAgentBranchId", "payoutAgentBranchId", requestDto.getPayoutAgentBranchId());
		siteValidation.validateLength("payoutAgentBranchId", "payoutAgentBranchId", requestDto.getPayoutAgentBranchId(), 1, 10);

		siteValidation.checkMandatoryTxtbox("rate", "rate", requestDto.getRate());
		siteValidation.checkNumericValue("rate", "rate", requestDto.getRate());
		siteValidation.checkSpaceValueEntered("rate", "rate", requestDto.getRate());
		siteValidation.validateLength("rate", "rate", requestDto.getRate(), 1, 9);

		siteValidation.checkMandatoryTxtbox("sourceAmount", "sourceAmount", requestDto.getSourceAmount());
		siteValidation.checkNumericValue("sourceAmount", "sourceAmount", requestDto.getSourceAmount());
		siteValidation.checkSpaceValueEntered("sourceAmount", "sourceAmount", requestDto.getSourceAmount());
		siteValidation.validateLength("sourceAmount", "sourceAmount", requestDto.getSourceAmount(), 1, 9);

		siteValidation.checkMandatoryTxtbox("destinationAmount", "destinationAmount", requestDto.getDestinationAmount());
		siteValidation.checkNumericValue("destinationAmount", "destinationAmount", requestDto.getDestinationAmount());
		siteValidation.checkSpaceValueEntered("destinationAmount", "destinationAmount", requestDto.getDestinationAmount());
		siteValidation.validateLength("destinationAmount", "destinationAmount", requestDto.getDestinationAmount(), 1, 9);

		siteValidation.checkMandatoryTxtbox("totalPayinAmount", "totalPayinAmount", requestDto.getTotalPayinAmount());
		siteValidation.checkNumericValue("totalPayinAmount", "totalPayinAmount", requestDto.getTotalPayinAmount());
		siteValidation.checkSpaceValueEntered("totalPayinAmount", "totalPayinAmount", requestDto.getTotalPayinAmount());
		siteValidation.validateLength("totalPayinAmount", "totalPayinAmount", requestDto.getTotalPayinAmount(), 1, 9);

		siteValidation.checkMandatoryTxtbox("transactionPurpose", "transactionPurpose", requestDto.getTransactionPurpose());
		siteValidation.checkStringValue("transactionPurpose", "transactionPurpose", requestDto.getTransactionPurpose());
		siteValidation.validateLength("transactionPurpose", "transactionPurpose", requestDto.getTransactionPurpose(), 1, 3);

		siteValidation.checkMandatoryTxtbox("fundSource", "fundSource", requestDto.getFundSource());
		siteValidation.checkStringValue("fundSource", "fundSource", requestDto.getFundSource());
		siteValidation.validateLength("fundSource", "fundSource", requestDto.getFundSource(), 1, 5);

		siteValidation.checkMandatoryTxtbox("accType", "accType", requestDto.getAccType());
		siteValidation.checkStringValue("accType", "accType", requestDto.getAccType());
		siteValidation.validateLength("accType", "accType", requestDto.getAccType(), 1, 5);

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();

		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Group.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + requestDto.getGroupId(), SQLRepository.getDBLanguage(requestDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		String status = "F";

		try {
			AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId()); // 0
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // 1
			userData.add(requestDto.getSenEnglishName() == null ? "" : requestDto.getSenEnglishName());
			userData.add(requestDto.getSenArabicName() == null ? "" : requestDto.getSenArabicName());
			userData.add(requestDto.getSenCountryOfBirth() == null ? "" : requestDto.getSenCountryOfBirth());
			userData.add(requestDto.getSenDateOfBirth() == null ? "" : requestDto.getSenDateOfBirth()); // 5
			userData.add(requestDto.getSenIdDateOfExpiry() == null ? "" : requestDto.getSenIdDateOfExpiry());
			userData.add(requestDto.getSenIdDateOfIssue() == null ? "" : requestDto.getSenIdDateOfIssue());
			userData.add(requestDto.getSenEmailId() == null ? "" : requestDto.getSenEmailId());
			userData.add(requestDto.getSenEmployerName() == null ? "" : requestDto.getSenEmployerName());
			userData.add(requestDto.getSenEngAddress() == null ? "" : requestDto.getSenEngAddress()); // 10
			userData.add(requestDto.getSenEngCity() == null ? "" : requestDto.getSenEngCity());
			userData.add(requestDto.getSenEngPoBox() == null ? "" : requestDto.getSenEngPoBox());
			userData.add(requestDto.getSenGender() == null ? "" : requestDto.getSenGender());
			userData.add(requestDto.getSenIddCode() == null ? "" : requestDto.getSenIddCode());
			userData.add(requestDto.getSenIdNo() == null ? "" : requestDto.getSenIdNo()); // 15
			userData.add(requestDto.getSenIdType() == null ? "" : requestDto.getSenIdType());
			userData.add(requestDto.getSenMobilePhone() == null ? "" : requestDto.getSenMobilePhone());
			userData.add(requestDto.getSenNationality() == null ? "" : requestDto.getSenNationality());
			userData.add(requestDto.getSenOccupation() == null ? "" : requestDto.getSenOccupation());
			userData.add(requestDto.getSenPlaceOfIssue() == null ? "" : requestDto.getSenPlaceOfIssue()); // 20
			userData.add(requestDto.getBenAccountNo() == null ? "" : requestDto.getBenAccountNo());
			userData.add(requestDto.getBenAddress() == null ? "" : requestDto.getBenAddress());
			userData.add(requestDto.getBenArabicName() == null ? "" : requestDto.getBenArabicName());
			userData.add(requestDto.getBenCity() == null ? "" : requestDto.getBenCity());
			userData.add(requestDto.getBenContactNo() == null ? "" : requestDto.getBenContactNo()); // 25
			userData.add(requestDto.getBenDob() == null ? "" : requestDto.getBenDob());
			userData.add(requestDto.getBenEmail() == null ? "" : requestDto.getBenEmail());
			userData.add(requestDto.getBenEnglishName() == null ? "" : requestDto.getBenEnglishName());
			userData.add(requestDto.getBenGender() == null ? "" : requestDto.getBenGender());
			userData.add(requestDto.getBenIdno() == null ? "" : requestDto.getBenIdno()); // 30
			userData.add(requestDto.getBenIdType() == null ? "" : requestDto.getBenIdType());
			userData.add(requestDto.getBenNationality() == null ? "" : requestDto.getBenNationality());
			userData.add(requestDto.getBenRelation() == null ? "" : requestDto.getBenRelation());
			userData.add(requestDto.getBentype() == null ? "" : requestDto.getBentype());
			userData.add(requestDto.getAccType() == null ? "" : requestDto.getAccType()); // 35
			userData.add(requestDto.getDeliveryMode() == null ? "" : requestDto.getDeliveryMode());
			userData.add(requestDto.getPayoutAgentId() == null ? "" : requestDto.getPayoutAgentId());
			userData.add(requestDto.getPayoutAgentBranchId() == null ? "" : requestDto.getPayoutAgentBranchId());
			userData.add(requestDto.getRate() == null ? "" : requestDto.getRate());
			userData.add(requestDto.getSourceAmount() == null ? "" : requestDto.getSourceAmount()); // 40
			userData.add(requestDto.getDestinationAmount() == null ? "" : requestDto.getDestinationAmount()); // 41
			userData.add(requestDto.getTotalPayinAmount() == null ? "" : requestDto.getTotalPayinAmount()); // 42
			userData.add(requestDto.getTransactionPurpose() == null ? "" : requestDto.getTransactionPurpose());
			userData.add(requestDto.getFundSource() == null ? "" : requestDto.getFundSource());
			userData.add(requestDto.getTrxownerType() == null ? "" : requestDto.getTrxownerType()); // 45

			Map<String, Object> resultData = controller.transactionValidation(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while transaction validation.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in transactionValidation", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error occurred while transaction validation.");
			responseDTO.setStatus(status);
		} else {
			responseDTO.setMessage("Transaction validated successfully.");
			responseDTO.setStatus(status);
		}

		return responseDTO;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public AlfaNowResponseDTO transactionConfirmation(AlfaNowTransactionRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("transactionTokenNo", "transactionTokenNo", requestDto.getTransactionTokenNo());
		siteValidation.checkSpaceValueEntered("transactionTokenNo", "transactionTokenNo", requestDto.getTransactionTokenNo());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();

		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Group.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + requestDto.getGroupId(), SQLRepository.getDBLanguage(requestDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		String status = "F";

		try {
			AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getTransactionTokenNo() == null ? "" : requestDto.getTransactionTokenNo());

			Map<String, Object> resultData = controller.transactionConfirmation(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while transaction confirmation.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error while confirming transaction", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in while confirming transaction.");
			responseDTO.setStatus(status);
		} else {
			responseDTO.setMessage("Transaction confirmed successfully.");
			responseDTO.setStatus(status);
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public AlfaNowResponseDTO getDisbursementPayoutDetails(AlfaNowReceiverParterRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());
		siteValidation.checkTxnRefNo("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();

		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Group.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + requestDto.getGroupId(), SQLRepository.getDBLanguage(requestDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		String status = "F";

		try {
			AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();

			ArrayList resultData = controller.getDisbursementPayoutDetails(requestDto.getGroupId(), requestDto.getTxnRefNo());
			if (resultData == null || resultData.isEmpty()) {
				responseDTO.setErrorMessage("Transaction details not found.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			Map<String, Object> resultMap = new HashMap<>();
			String[] payoutDetails = (String[]) resultData.get(0);

			resultMap.put("txnRefNo", payoutDetails[0]);
			resultMap.put("description", payoutDetails[1]);
			resultMap.put("bookingDate", payoutDetails[2]);
			resultMap.put("sendCurrencyCode", payoutDetails[3]);
			resultMap.put("sendAmount", payoutDetails[4]);
			resultMap.put("recvCurrencyCode", payoutDetails[5]);
			resultMap.put("recvAmount", payoutDetails[6]);
			resultMap.put("netRateApplied", payoutDetails[7]);
			resultMap.put("purposeDesc", payoutDetails[8]);
			resultMap.put("recvFirstName", payoutDetails[9]);
			resultMap.put("recvMobileNo", payoutDetails[10]);
			resultMap.put("recvAddress", payoutDetails[11]);
			resultMap.put("recvCountry", payoutDetails[12]);
			resultMap.put("recvMobileNo", payoutDetails[13]);
			resultMap.put("txnAmtPayable", payoutDetails[14]);
			resultMap.put("payModeType1", payoutDetails[15]);
			resultMap.put("receiveModeDesc", payoutDetails[16]);
			resultMap.put("firstName", payoutDetails[17]);
			resultMap.put("address1", payoutDetails[18]);
			resultMap.put("mobile", payoutDetails[19]);
			resultMap.put("countryCode", payoutDetails[20]);
			resultMap.put("relationship", payoutDetails[21]);
			resultMap.put("uniqueIdentifierType", payoutDetails[22]);
			resultMap.put("uniqueIdentifierValue", payoutDetails[23]);
			resultMap.put("recvCountryCode", payoutDetails[24]);
			resultMap.put("agencyid", payoutDetails[25]);
			resultMap.put("BRANCHNAME", payoutDetails[26]);
			resultMap.put("PARENTBRANCHID", payoutDetails[27]);
			resultMap.put("expDeliveryDate", payoutDetails[28]);
			resultMap.put("rgtn", payoutDetails[29]);
			resultMap.put("statusRemarks", payoutDetails[30]);
			resultMap.put("statusCode", payoutDetails[31]);
			resultMap.put("recvNickName", payoutDetails[32]);

			responseDTO.setResultData(resultMap);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in getTransactionDetails", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in while getting transaction details.");
			responseDTO.setStatus(status);
		} else {
			responseDTO.setMessage("Transaction details fetched successfully.");
			responseDTO.setStatus(status);
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public AlfaNowResponseDTO updateDisbursementPayoutStatus(AlfaNowReceiverParterRequestDTO requestDto) throws Throwable {

		Logger.log("\n 865 updateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());
		Logger.log("\n 872 updateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());

		// SiteValidation
		AlfaNowResponseDTO siteValidationRespDTO = new AlfaNowResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());
		siteValidation.checkTxnRefNo("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());
		
		if ("ALN".equalsIgnoreCase(requestDto.getGroupId()) && !"309".equals(requestDto.getStatusCode())) {
			siteValidation.validateLength("txnRefNo", "txnRefNo", requestDto.getTxnRefNo(), 14, 14);
			
			siteValidation.checkMandatoryTxtbox("UserId", "UserId", requestDto.getUserId());
			siteValidation.validateLength("UserId", "UserId", requestDto.getUserId(), 10, 10);
			
			siteValidation.checkMandatoryTxtbox("IpAddress", "IpAddress", requestDto.getIpAddress());
			siteValidation.validateLength("IpAddress", "IpAddress", requestDto.getIpAddress(), 1, 60);
			
			siteValidation.checkMandatoryTxtbox("AgencyId", "AgencyId", requestDto.getAgencyId());
			siteValidation.validateLength("AgencyId", "AgencyId", requestDto.getAgencyId(), 1, 50);
			
			siteValidation.checkMandatoryTxtbox("AgencyToken", "AgencyToken", requestDto.getAgencyToken());
			siteValidation.validateLength("AgencyToken", "AgencyToken", requestDto.getAgencyToken(), 1, 50);
			
			siteValidation.checkMandatoryTxtbox("RequestType", "RequestType", requestDto.getRequestType());
			siteValidation.validateLength("RequestType", "RequestType", requestDto.getRequestType(), 1, 50);
			
			siteValidation.checkMandatoryTxtbox("PayoutLocation", "PayoutLocation", requestDto.getPayoutLocation());
			siteValidation.validateLength("PayoutLocation", "PayoutLocation", requestDto.getPayoutLocation(), 1, 300);
			
			siteValidation.checkMandatoryTxtbox("DocType", "DocType", requestDto.getDocType());
			siteValidation.validateLength("DocType", "DocType", requestDto.getDocType(), 2, 10);
			
			siteValidation.checkMandatoryTxtbox("DocIdNumber", "DocIdNumber", requestDto.getDocIdNumber());
			siteValidation.validateLength("DocIdNumber", "DocIdNumber", requestDto.getDocIdNumber(), 1, 50);
			
			//siteValidation.checkMandatoryTxtbox("DocIssueDate", "DocIssueDate", requestDto.getDocIssueDate());
			//siteValidation.validateLength("DocIssueDate", "DocIssueDate", requestDto.getDocIssueDate(), 10, 10);
			
			siteValidation.checkMandatoryTxtbox("DocExpiryDate", "DocExpiryDate", requestDto.getDocExpiryDate());
			//siteValidation.validateLength("DocExpiryDate", "DocExpiryDate", requestDto.getDocExpiryDate(), 10, 10);
			
			siteValidation.checkMandatoryTxtbox("DOB", "DOB", requestDto.getDob());
			//siteValidation.validateLength("DOB", "DOB", requestDto.getDob(), 10, 10);
			
			if(!"".equals(requestDto.getDob()) && null != requestDto.getDob())
			{
				 try {
					 	DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			            LocalDate.parse(requestDto.getDob(), DATE_FORMATTER); 
			        } catch (DateTimeParseException e) {
			        	Logger.log("\n 937 getDocExpiryDate ", "AlfaNowService.java", logFileName, e, Logger.CRITICAL, requestDto.getGroupId());
			        	siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());					        	
			        }					
			}
			
			try {				
				Logger.log("\n 928 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
				if(!"".equals(requestDto.getDocExpiryDate()) && null != requestDto.getDocExpiryDate())
				{
					siteValidation.validateLength("docExpiryDate", "docExpiryDate", requestDto.getDocExpiryDate(), 8 ,10);
					
					 try {
						 	DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				            LocalDate.parse(requestDto.getDocExpiryDate(), DATE_FORMATTER); 
				        } catch (DateTimeParseException e) {
				        	Logger.log("\n 937 getDocExpiryDate ", "AlfaNowService.java", logFileName, e, Logger.CRITICAL, requestDto.getGroupId());
				        	siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());					        	
				        }
					 Logger.log("\n 940 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
					 if (requestDto.getDocIssueDate() != null && !"".equals(requestDto.getDocIssueDate())) {
					 try {
						 	DateTimeFormatter DATE_FORMATTER2 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				            LocalDate.parse(requestDto.getDocIssueDate(), DATE_FORMATTER2); 
				        } catch (DateTimeParseException e) {
				        	Logger.log("\n 946 requestDto.getDocIssueDate() ", "AlfaNowService.java", logFileName, e, Logger.CRITICAL, requestDto.getGroupId());
				        	siteValidation.addErrorMessage("docIssueDate", "constraint.AssertValid.violated", "context", "docIssueDate", requestDto.getDocIssueDate());					        	
				        }
					 }
					 Logger.log("\n 950 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
					if(requestDto.getDocExpiryDate().indexOf("-") > -1)
					{
						String temp[] = requestDto.getDocExpiryDate().split("-", -1);
						if(temp.length > 2)
						{	
							siteValidation.validateDate("docExpiryDate", "docExpiryDate", "docExpiryDate", "docExpiryDate", "docExpiryMonth", "docExpiryYear", temp[2], temp[1], temp[0]);
						}
						else
						{
							siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());
						}
						
						Logger.log("\n 963 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
						//SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");							
						//String nowDate =  sdf2.format(new java.util.Date());
						String docIssueDate = requestDto.getDocIssueDate();
						RGUtil rgUtil = new RGUtil();
						
						if (docIssueDate != null && !"".equals(docIssueDate)) {
							int calDiffValue = rgUtil.calculateDaysDifference(docIssueDate,requestDto.getDocExpiryDate(), "yyyy-MM-dd", requestDto.getGroupId());

							if (calDiffValue < 1) {
								siteValidation.addErrorMessage("docExpiryDate", "docExpiryDate should be greater than docIssueDate.","context", "docExpiryDate", requestDto.getDocExpiryDate());
							}
						}
						Logger.log("\n 976 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
					}
					else
					{
						Logger.log("\n 980 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
						siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());
					}
				}
				
			} catch (Throwable t) {
				Logger.log("\n 986 getDocExpiryDate ", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
			}	
			Logger.log("\n 988 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
			
			siteValidation.checkMandatoryTxtbox("Address", "Address", requestDto.getAddress());
			siteValidation.validateLength("Address", "Address", requestDto.getAddress(), 1, 300);
			
			siteValidation.checkMandatoryTxtbox("MobileCountryCode", "MobileCountryCode", requestDto.getMobileCountryCode());
			siteValidation.validateLength("MobileCountryCode", "MobileCountryCode", requestDto.getMobileCountryCode(), 1, 3);
			
			siteValidation.checkMandatoryTxtbox("MobileNo", "MobileNo", requestDto.getMobileNo());
			siteValidation.validateLength("MobileNo", "MobileNo", requestDto.getMobileNo(), 5, 20);
			
		}

		siteValidation.checkMandatoryTxtbox("statusCode", "statusCode", requestDto.getStatusCode());
		siteValidation.checkNumberValue("statusCode", "statusCode", requestDto.getStatusCode());
		siteValidation.validateLength("statusCode", "statusCode", requestDto.getStatusCode(), 3, 3);

		if (requestDto.getStatusRemarks() != null && !requestDto.getStatusRemarks().isEmpty()) {
			siteValidation.checkSpaceValueEntered("statusRemarks", "statusRemarks", requestDto.getStatusRemarks());
			siteValidation.validateLength("statusRemarks", "statusRemarks", requestDto.getStatusRemarks(), 1, 200);
		}
		Logger.log("\n 895 updateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();

		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("\n 915 updateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Group.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + requestDto.getGroupId(), SQLRepository.getDBLanguage(requestDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			Logger.log("\n 1047 Site Validation error for Group ID \n errorList : : " + errorList, "Group.java", logFileName, null, Logger.INFO, requestDto.getGroupId());

			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		Logger.log("\n 925 updateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
		String agencyRemitType = "" ,isLock = "" ,isAgencyActive = "" , agencyRemitTypeCode = "";
		RGUserController usrCntrl = new RGUserController();
		// *** Start of  Check if AgencyLock or isActive && it's RemitType
		
		if("ALN".equalsIgnoreCase(requestDto.getGroupId()))
		{
			try
			{
				ArrayList checkAgncyRemitType = new ArrayList();
				
				checkAgncyRemitType  = usrCntrl.getAgencyRemitTypeDtls(requestDto.getGroupId(), requestDto.getAgencyId());
				Logger.log("\n agncyRemitType Result Size : " + checkAgncyRemitType.size() + "\n AgencyID :" + requestDto.getAgencyId(),  "AlfaNowService.java", logFileName, null, Logger.INFO, requestDto.getGroupId());
				
				if(checkAgncyRemitType != null && checkAgncyRemitType.size()>0)
				{
					String[] agncyRemitData = (String[]) checkAgncyRemitType.get(0);
					agencyRemitType = agncyRemitData[0] == null ? "" : agncyRemitData[0];
					isLock   		= agncyRemitData[1] == null ? "" : agncyRemitData[1];
					isAgencyActive  = agncyRemitData[2] == null ? "" : agncyRemitData[2];
					
					 agencyRemitTypeCode = (agencyRemitType != null && agencyRemitType.contains("-")) ? agencyRemitType.split("-")[0] : agencyRemitType;
					 Logger.log("\n agencyRemitType Result Size : " + agencyRemitType + "\n agencyRemitTypeCode :"+ agencyRemitTypeCode +"\n isLock :"+isLock+"\n isAgencyActive :"+isAgencyActive, "AlfaNowService.java", logFileName, null, Logger.INFO, requestDto.getGroupId());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getAgencyRemitTypeDtls() ", "AlfaNowService.java",logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
			}
		}
		/*
		if ("ALN".equalsIgnoreCase(requestDto.getGroupId()) && !("RECV".equals(agencyRemitTypeCode) || "BOTH".equals(agencyRemitTypeCode)) && ("Y".equals(isLock) || "N".equals(isAgencyActive)))
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("4733");
			responseDTO.setErrorMessage("Invalid Remit Type");
			return responseDTO;
		}*/
		
		if ("ALN".equalsIgnoreCase(responseDTO.getGroupId()))
		{	 
			 if ("Y".equals(isLock))
			 {
				 responseDTO.setStatus("F");
				 responseDTO.setErrorCode("4733");
				 responseDTO.setErrorMessage("Agency is locked");
				return responseDTO;
			 }
			 
			 if ("N".equals(isAgencyActive))
			 {
				 responseDTO.setStatus("F");
				 responseDTO.setErrorCode("4733");
				 responseDTO.setErrorMessage("Agency is In-Active");
				return responseDTO; 
			 }
			 
			 if ("SEND".equals(agencyRemitTypeCode))
			 {
				 responseDTO.setStatus("F");
				 responseDTO.setErrorCode("4733");
				 responseDTO.setErrorMessage("Invalid Remit Type");
				return responseDTO;
			 }
	    }
		
		
		
		// *** END of  Check if AgencyLock or isActive && it's RemitType
	
		try {
			AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();
			Map<String, String> apiRespMap = new HashMap<>();
			ArrayList RecvRequestAltDtlsData = new ArrayList();

			if(!"309".equals(requestDto.getStatusCode()))
			{
				RecvRequestAltDtlsData.add( requestDto.getPayoutLocation());
				RecvRequestAltDtlsData.add( requestDto.getDocType());
				RecvRequestAltDtlsData.add( requestDto.getDocIdNumber());
				RecvRequestAltDtlsData.add( requestDto.getDocIssueDate());
				RecvRequestAltDtlsData.add( requestDto.getDocExpiryDate());
				RecvRequestAltDtlsData.add( requestDto.getDob());
				RecvRequestAltDtlsData.add( requestDto.getAddress());
				RecvRequestAltDtlsData.add( requestDto.getMobileCountryCode());
				RecvRequestAltDtlsData.add( requestDto.getMobileNo());			
			
				Logger.log("\n 930 updateDisbursementPayoutStatus requestDto.getTxnRefNo(): " + requestDto.getTxnRefNo(), "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
			}
			String rgtn =  requestDto.getTxnRefNo().replace(requestDto.getGroupId(), "");
			
			Logger.log("\n 933 updateDisbursementPayoutStatus rgtn: " + rgtn, "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
			
			//int resultData = controller.updateDisbursementPayoutStatus(requestDto.getGroupId(), requestDto.getUserId(), rgtn, requestDto.getStatusCode(), requestDto.getStatusRemarks());
			apiRespMap = controller.updateDisbursementPayoutStatus(requestDto.getGroupId(), requestDto.getUserId(), rgtn, requestDto.getStatusCode(), requestDto.getStatusRemarks(), RecvRequestAltDtlsData);
			Logger.log("\n 940 updateDisbursementPayoutStatus rgtn: " + rgtn + " responseDTO: " +  responseDTO, "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
			
			Logger.log("\n 942 calling updateDisbursementPayoutStatus() responseDTO : " +responseDTO 
					+ " responseDTO.getMessage() : " + responseDTO.getMessage() + " responseDTO.getStatus: " + responseDTO.getStatus()
					+ " responseDTO.getErrorCode() : " + responseDTO.getMessage() + " responseDTO.getErrorMessage(): " + responseDTO.getErrorMessage()
					+ " apiRespMap: " + apiRespMap,  "RemitTransactionServicesRESTImpl.java", logFileName, null, Logger.INFO, requestDto.getGroupId());
			
			if (apiRespMap.isEmpty() || !apiRespMap.containsKey("apiRespStatus") || apiRespMap.get("apiRespStatus") == null || ((String) apiRespMap.get("apiRespStatus")).isEmpty()) {
				Logger.log("\n 948 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
				responseDTO.setMessage("Failed To Update Payout Status.");
				responseDTO.setStatus("F");
				responseDTO.setErrorCode("40346");
			}else {
				Logger.log("\n 952 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
				responseDTO.setMessage(String.valueOf(apiRespMap.get("apiRespMsg")));
				responseDTO.setStatus(String.valueOf(apiRespMap.get("apiRespStatus")));	
				responseDTO.setErrorCode(String.valueOf(apiRespMap.get("rtrnErrorCode")));	
			}
			
			/*if (resultData > 0) {
				Logger.log("\n 937 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
				responseDTO.setMessage("Payout status updated successfully.");
				responseDTO.setStatus("S");
			} else {
				Logger.log("\n 941 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
				responseDTO.setMessage("Failed to update payout status.");
				responseDTO.setStatus("F");
			}*/
		} catch (Throwable t) {
			Logger.log("\n  946 Error in getTransactionDetails", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2041");
			responseDTO.setErrorMessage("Error in while getting transaction details.");
		}
				
		Logger.log("\n 951 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());

		return responseDTO;
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public AlfaNowResponseDTO validateUpdateDisbursementPayoutStatus(AlfaNowReceiverParterRequestDTO requestDto, String requestHeaderIPAddress) throws Throwable {

		Logger.log("\n 865 validateUpdateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());

		String availableRGTN = "";

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());
		Logger.log("\n 872 validateUpdateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());

		// SiteValidation
		AlfaNowResponseDTO siteValidationRespDTO = new AlfaNowResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());
		siteValidation.checkTxnRefNo("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());
		
		if ("ALN".equalsIgnoreCase(requestDto.getGroupId())) {
			siteValidation.validateLength("txnRefNo", "txnRefNo", requestDto.getTxnRefNo(), 14, 14);
			
			siteValidation.checkMandatoryTxtbox("UserId", "UserId", requestDto.getUserId());
			siteValidation.validateLength("UserId", "UserId", requestDto.getUserId(), 10, 10);
			
			siteValidation.checkMandatoryTxtbox("IpAddress", "IpAddress", requestDto.getIpAddress());
			siteValidation.validateLength("IpAddress", "IpAddress", requestDto.getIpAddress(), 1, 60);
			
			siteValidation.checkMandatoryTxtbox("AgencyId", "AgencyId", requestDto.getAgencyId());
			siteValidation.validateLength("AgencyId", "AgencyId", requestDto.getAgencyId(), 1, 50);
			
			siteValidation.checkMandatoryTxtbox("AgencyToken", "AgencyToken", requestDto.getAgencyToken());
			siteValidation.validateLength("AgencyToken", "AgencyToken", requestDto.getAgencyToken(), 1, 50);
			
			siteValidation.checkMandatoryTxtbox("RequestType", "RequestType", requestDto.getRequestType());
			siteValidation.validateLength("RequestType", "RequestType", requestDto.getRequestType(), 1, 50);
			
			siteValidation.checkMandatoryTxtbox("PayoutLocation", "PayoutLocation", requestDto.getPayoutLocation());
			siteValidation.validateLength("PayoutLocation", "PayoutLocation", requestDto.getPayoutLocation(), 1, 300);
			
			//AC-1932
			if(requestDto.getDocType() != null && !"".equals(requestDto.getDocType()))
			{			    
			    siteValidation.checkMandatoryTxtbox("DocType", "DocType", requestDto.getDocType());
			    siteValidation.validateLength("DocType", "DocType", requestDto.getDocType(), 2, 10);
			    
			    siteValidation.checkMandatoryTxtbox("DocIdNumber", "DocIdNumber", requestDto.getDocIdNumber());
			    siteValidation.validateLength("DocIdNumber", "DocIdNumber", requestDto.getDocIdNumber(), 1, 50);
			    
			    //siteValidation.checkMandatoryTxtbox("DocIssueDate", "DocIssueDate", requestDto.getDocIssueDate());
			    //siteValidation.validateLength("DocIssueDate", "DocIssueDate", requestDto.getDocIssueDate(), 10, 10);
			    
			    siteValidation.checkMandatoryTxtbox("DocExpiryDate", "DocExpiryDate", requestDto.getDocExpiryDate());
			    //siteValidation.validateLength("DocExpiryDate", "DocExpiryDate", requestDto.getDocExpiryDate(), 10, 10);
			}
			
			//siteValidation.checkMandatoryTxtbox("DOB", "DOB", requestDto.getDob());
			//siteValidation.validateLength("DOB", "DOB", requestDto.getDob(), 10, 10);
			
			if(!"".equals(requestDto.getDob()) && null != requestDto.getDob())
			{
				 try {
					 	DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			            LocalDate.parse(requestDto.getDob(), DATE_FORMATTER); 
			        } catch (DateTimeParseException e) {
			        	Logger.log("\n 937 DOB ", "AlfaNowService.java", logFileName, e, Logger.CRITICAL, requestDto.getGroupId());
			        	siteValidation.addErrorMessage("DOB", "constraint.AssertValid.violated", "context", "DOB", requestDto.getDocExpiryDate());					        	
			        }					
			}
			
			try {				
				Logger.log("\n 928 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
				if(!"".equals(requestDto.getDocExpiryDate()) && null != requestDto.getDocExpiryDate())
				{
					siteValidation.validateLength("docExpiryDate", "docExpiryDate", requestDto.getDocExpiryDate(), 8 ,10);
					
					 try {
						 	DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				            LocalDate.parse(requestDto.getDocExpiryDate(), DATE_FORMATTER); 
				        } catch (DateTimeParseException e) {
				        	Logger.log("\n 937 getDocExpiryDate ", "AlfaNowService.java", logFileName, e, Logger.CRITICAL, requestDto.getGroupId());
				        	siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());					        	
				        }
					 Logger.log("\n 940 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
					 if (requestDto.getDocIssueDate() != null && !"".equals(requestDto.getDocIssueDate())) {
					 try {
						 	DateTimeFormatter DATE_FORMATTER2 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				            LocalDate.parse(requestDto.getDocIssueDate(), DATE_FORMATTER2); 
				        } catch (DateTimeParseException e) {
				        	Logger.log("\n 946 requestDto.getDocIssueDate() ", "AlfaNowService.java", logFileName, e, Logger.CRITICAL, requestDto.getGroupId());
				        	siteValidation.addErrorMessage("docIssueDate", "constraint.AssertValid.violated", "context", "docIssueDate", requestDto.getDocIssueDate());					        	
				        }
					 }
					 Logger.log("\n 950 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
					if(requestDto.getDocExpiryDate().indexOf("-") > -1)
					{
						String temp[] = requestDto.getDocExpiryDate().split("-", -1);
						if(temp.length > 2)
						{	
							siteValidation.validateDate("docExpiryDate", "docExpiryDate", "docExpiryDate", "docExpiryDate", "docExpiryMonth", "docExpiryYear", temp[2], temp[1], temp[0]);
						}
						else
						{
							siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());
						}
						
						Logger.log("\n 963 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
						//SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");							
						//String nowDate =  sdf2.format(new java.util.Date());
						String docIssueDate = requestDto.getDocIssueDate();
						RGUtil rgUtil = new RGUtil();
						
						if (docIssueDate != null && !"".equals(docIssueDate)) {
							int calDiffValue = rgUtil.calculateDaysDifference(docIssueDate,requestDto.getDocExpiryDate(), "yyyy-MM-dd", requestDto.getGroupId());

							if (calDiffValue < 1) {
								siteValidation.addErrorMessage("docExpiryDate", "docExpiryDate should be greater than docIssueDate.","context", "docExpiryDate", requestDto.getDocExpiryDate());
							}
						}
						Logger.log("\n 976 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
					}
					else
					{
						Logger.log("\n 980 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
						siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());
					}
				}
				
			} catch (Throwable t) {
				Logger.log("\n 986 getDocExpiryDate ", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
			}	
			Logger.log("\n 988 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "AlfaNowService.java", logFileName, null, Logger.INFO,requestDto.getGroupId());
			
			siteValidation.checkMandatoryTxtbox("Address", "Address", requestDto.getAddress());
			siteValidation.validateLength("Address", "Address", requestDto.getAddress(), 1, 300);
			
			siteValidation.checkMandatoryTxtbox("MobileCountryCode", "MobileCountryCode", requestDto.getMobileCountryCode());
			siteValidation.validateLength("MobileCountryCode", "MobileCountryCode", requestDto.getMobileCountryCode(), 1, 3);
			
			siteValidation.checkMandatoryTxtbox("MobileNo", "MobileNo", requestDto.getMobileNo());
			siteValidation.validateLength("MobileNo", "MobileNo", requestDto.getMobileNo(), 5, 20);
			
		}

		siteValidation.checkMandatoryTxtbox("statusCode", "statusCode", requestDto.getStatusCode());
		siteValidation.checkNumberValue("statusCode", "statusCode", requestDto.getStatusCode());
		siteValidation.validateLength("statusCode", "statusCode", requestDto.getStatusCode(), 3, 3);

		if (requestDto.getStatusRemarks() != null && !requestDto.getStatusRemarks().isEmpty()) {
			siteValidation.checkSpaceValueEntered("statusRemarks", "statusRemarks", requestDto.getStatusRemarks());
			siteValidation.validateLength("statusRemarks", "statusRemarks", requestDto.getStatusRemarks(), 1, 200);
		}
		Logger.log("\n 895 updateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();

		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("\n 915 updateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Group.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + requestDto.getGroupId(), SQLRepository.getDBLanguage(requestDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			Logger.log("\n 1047 Site Validation error for Group ID \n errorList : : " + errorList, "Group.java", logFileName, null, Logger.INFO, requestDto.getGroupId());

			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		Logger.log("\n 925 updateDisbursementPayoutStatus ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
		
		/********* START : PART Added by Yashashree from the main file *****/
		

		Logger.log("before calling updateDisbursementPayoutStatus() : " + requestDto,
				"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,
				requestDto.getGroupId());
		boolean isTxnAvailable = false;
		boolean isTxnAllowToUpdate = false;
				
		ArrayList resultAgencyTokan = new ArrayList();
		ArrayList resultAgencyAllowedIPListConf = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		RGUserController usrCntrl = new RGUserController();
		ArrayList<String[]> payoutCurrencyConfData = new ArrayList<String[]>();
		String agencyToken = "", allowedIPListConfigured = "", allowedIPListConfiguredFlag = "N";
		try {
			resultAgencyTokan = usrCntrl.getAgencyToken(requestDto.getGroupId(), requestDto.getAgencyToken(),
					requestDto.getAgencyId());

			if (resultAgencyTokan != null && resultAgencyTokan.size() > 0) {
				String[] temp = (String[]) resultAgencyTokan.get(0);
				agencyToken = temp[1];
			}
		} catch (Throwable t) {
			Logger.log("getAgencyTokan ", "RemitTransactionServicesRESTImpl.java",
					"RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());
		}

		Logger.log("\n 569 after calling updateDisbursementPayoutStatus() requestDto.getIpAddress() : " + requestDto.getIpAddress() + "\n condition :" + (allowedIPListConfigured.indexOf(","+requestDto.getIpAddress()+",")), "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, requestDto.getGroupId());
		
		
		/*try
		{				
			// x-forwarded-for , X-Forwarded-For, User-Agent
			Enumeration<String> headerNames = httpServletRequest.getHeaderNames();
			
			while (headerNames.hasMoreElements()) {
				String key = (String) headerNames.nextElement();
				String value = httpServletRequest.getHeader(key);
				if (key.equalsIgnoreCase("x-forwarded-for")) {
					requestHeaderIPAddress = httpServletRequest.getHeader(key);
				}
				else if (key.equalsIgnoreCase("True-Client-IP")) {
					requestHeaderIPAddress = httpServletRequest.getHeader(key);
				} 
			}
			Logger.log("\n 9083 requestHeaderIPAddress : " + requestHeaderIPAddress   ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());

			if (requestHeaderIPAddress == null || requestHeaderIPAddress.isEmpty()) {
				requestHeaderIPAddress = httpServletRequest.getRemoteAddr(); 
			}
		}
		catch(Throwable t)
		{
			Logger.log("\n 9091 error in getting headers ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}*/
		Logger.log("\n 9093 requestHeaderIPAddress : " + requestHeaderIPAddress   ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());
		
		try {
			resultAgencyAllowedIPListConf = usrCntrl.getAgencyAllowedIPListConf(requestDto.getGroupId(), requestDto.getAgencyToken(), requestDto.getAgencyId());

			if (resultAgencyAllowedIPListConf != null && resultAgencyAllowedIPListConf.size() > 0) {
				String[] temp = (String[]) resultAgencyAllowedIPListConf.get(0);
				allowedIPListConfigured = temp[3];
			}	
			
			//if(allowedIPListConfigured != null && !"".equals(allowedIPListConfigured) && allowedIPListConfigured.indexOf(","+requestHeaderIPAddress+",") >= 0) {
			//	allowedIPListConfiguredFlag = "Y"; 
			//}
			if (allowedIPListConfigured == null || allowedIPListConfigured.isEmpty() || (allowedIPListConfigured.contains(requestHeaderIPAddress))) {
				allowedIPListConfiguredFlag = "Y"; 
			} else {
				allowedIPListConfiguredFlag = "N";
			}
			
		} catch (Throwable t) {
			Logger.log("\n 579 getAgencyTokan ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		
		try {
			AlfaNowIntegrations alfanowIntegrationCntrl = new AlfaNowIntegrations();
			availableRGTN = alfanowIntegrationCntrl.getRgtnFromTxnRefNo(requestDto.getGroupId(),requestDto.getTxnRefNo());
			Logger.log( "\n 629 getDisbursementPayoutDetails3  \n getRgtnFromTxnRefNo : isTxnAvailable - " + availableRGTN, "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);

			if(availableRGTN != null && !"".equals(availableRGTN))
			{
				isTxnAvailable = true;
			}

		} catch (Throwable t) {
			Logger.log("Error in updateDisbursementPayoutStatus in getRgtnFromTxnRefNo", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
		}

		if(isTxnAvailable)
		{
			
			ArrayList getTxnDetailsLst = new ArrayList();
			int txnStatus = 0;
			String txnReceiveModeCode = "";
			try {
				AlfaNowIntegrations alfanowIntegrationCntrl = new AlfaNowIntegrations();
				getTxnDetailsLst = alfanowIntegrationCntrl.getDisbursementPayoutDetails4(requestDto.getTxnRefNo(), requestDto.getGroupId());
				Logger.log( "\n 629 getDisbursementPayoutDetails3  \n getTxnDetailsLst : " + getTxnDetailsLst.size(), "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);
	
				if (getTxnDetailsLst != null && getTxnDetailsLst.size() > 0) {
					String[] temp3 = (String[]) getTxnDetailsLst.get(0);
					txnStatus = temp3[0] == null ? 0 : Integer.parseInt(temp3[0]);
					txnReceiveModeCode = temp3[1] == null ? "" : temp3[1];
				}
			} catch (Throwable t) {
				Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
			}
			
			ArrayList getTxnDetailsLst4 = new ArrayList();
			try {
				AlfaNowIntegrations alfanowIntegrationCntrl = new AlfaNowIntegrations();
				getTxnDetailsLst4 = alfanowIntegrationCntrl.getCheckReqAgencyCountryCodeAndTxnRecvCountryCode(requestDto.getTxnRefNo(), requestDto.getGroupId(), requestDto.getAgencyId());
				Logger.log( "\n 663 getCheckReqAgencyCountryCodeAndTxnRecvCountryCode  \n getTxnDetailsLst4 : " + getTxnDetailsLst4.size(), "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);
	
			} catch (Throwable t) {
				Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
			}
			
			try
			{
				Logger.log( "\n 588 txnListReqDto.getTxnRefNo(): " + requestDto.getTxnRefNo() , "API_Transactions.java","RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());
				payoutCurrencyConfData = txnQueryCntrl.getPayoutCurrencyConfigured(requestDto.getTxnRefNo(), requestDto.getGroupId());
				Logger.log( "\n 590 rgtnData: " + payoutCurrencyConfData , "API_Transactions.java","RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log("\n 28816 ERROR: getPayoutCurrencyConfigured By getRGTN() for rgtn : " + requestDto.getTxnRefNo(), "API_Transactions.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,requestDto.getGroupId());
			}
	
			Logger.log("\n 582 after calling updateDisbursementPayoutStatus() allowedIPListConfigured : " + allowedIPListConfigured + "\n requestDto.getIpAddress() : " + requestDto.getIpAddress() ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());
	
			Logger.log("\n\n 681 txnStatus : " + txnStatus + "\n agencyToken : " + agencyToken + "\n allowedIPListConfiguredFlag : "+ allowedIPListConfiguredFlag + "\n payoutCurrencyConfData.size() :" + payoutCurrencyConfData.size() + "\n getTxnDetailsLst4.size() : "+getTxnDetailsLst4.size() ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());
	
			if (402 == txnStatus && ("CP".equalsIgnoreCase(txnReceiveModeCode) || "DTD".equalsIgnoreCase(txnReceiveModeCode)) ) {
				if (agencyToken != null && !agencyToken.equals("")) {
					if (allowedIPListConfiguredFlag != null && allowedIPListConfiguredFlag.equals("Y")) {
						if (payoutCurrencyConfData != null && payoutCurrencyConfData.size() > 0) {
							if (getTxnDetailsLst4 != null && getTxnDetailsLst4.size() > 0) { // isReqAgencyCountryCodeAndTxnRecvCountryCodeFlag
								isTxnAllowToUpdate = true;
							} else {
								responseDTO.setErrorCode("40346");
								responseDTO.setErrorMessage("You are not authorized to confirm the transaction, please contact AlfaNow Support.");
								responseDTO.setStatus("F");
							}
						} else {
							responseDTO.setErrorCode("40374");
							responseDTO.setErrorMessage("Access denied. The requested payout currency is not configured for this agent.");
							responseDTO.setStatus("F");
						}
					} else {
						responseDTO.setStatus("F");
						responseDTO.setErrorCode("40343");
						responseDTO.setErrorMessage("Invalid agency IPAddress.");
					}
				} else {
					responseDTO.setStatus("F");
					responseDTO.setErrorCode("9006");
					responseDTO.setErrorMessage("Invalid agency token");
				}
			} else {
				responseDTO.setStatus("F");
				if (205 == txnStatus) {
					responseDTO.setErrorCode("40345");
					responseDTO.setErrorMessage("Transaction is in Stale. Contact AlfaNow Support.");
				} else {
					responseDTO.setErrorCode("40344");
					responseDTO.setErrorMessage("Transaction Not Eligible for Payout.");
				}
			}
		}
		else
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("4003");
			responseDTO.setErrorMessage("No records found");
		}
		
		Logger.log("\n 566 calling updateDisbursementPayoutStatus() isTxnAllowToUpdate : "+isTxnAllowToUpdate+" :: responseDTO : " +responseDTO 
				+ " responseDTO.getMessage() : " + responseDTO.getMessage() + " responseDTO.getStatus: " + responseDTO.getStatus()
				+ " responseDTO.getErrorCode() : " + responseDTO.getMessage() + " responseDTO.getErrorMessage(): " + responseDTO.getErrorMessage(),  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, requestDto.getGroupId());
	
		
		/********* END : PART Added by Yashashree from the main file *****/
		
		if(isTxnAllowToUpdate)
		{	
			try {
				AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();
				Map<String, String> apiRespMap = new HashMap<>();
				ArrayList RecvRequestAltDtlsData = new ArrayList();
				RecvRequestAltDtlsData.add( requestDto.getPayoutLocation());
				RecvRequestAltDtlsData.add( requestDto.getDocType());
				RecvRequestAltDtlsData.add( requestDto.getDocIdNumber());
				RecvRequestAltDtlsData.add( requestDto.getDocIssueDate());
				RecvRequestAltDtlsData.add( requestDto.getDocExpiryDate());
				RecvRequestAltDtlsData.add( requestDto.getDob());
				RecvRequestAltDtlsData.add( requestDto.getAddress());
				RecvRequestAltDtlsData.add( requestDto.getMobileCountryCode());
				RecvRequestAltDtlsData.add( requestDto.getMobileNo());
				
				RecvRequestAltDtlsData.add( requestDto.getGender());
				
				Logger.log("\n 930 updateDisbursementPayoutStatus requestDto.getTxnRefNo(): " + requestDto.getTxnRefNo()+" :: RecvRequestAltDtlsData :"+RecvRequestAltDtlsData, "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());

				String rgtn = availableRGTN;
				
				Logger.log("\n 933 updateDisbursementPayoutStatus rgtn: " + rgtn, "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
				
				//int resultData = controller.updateDisbursementPayoutStatus(requestDto.getGroupId(), requestDto.getUserId(), rgtn, requestDto.getStatusCode(), requestDto.getStatusRemarks());
				apiRespMap = controller.updateDisbursementPayoutStatus(requestDto.getGroupId(), requestDto.getUserId(), rgtn, requestDto.getStatusCode(), requestDto.getStatusRemarks(), RecvRequestAltDtlsData);
				Logger.log("\n 940 updateDisbursementPayoutStatus rgtn: " + rgtn + " responseDTO: " +  responseDTO, "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
				
				Logger.log("\n 942 calling updateDisbursementPayoutStatus() responseDTO : " +responseDTO 
						+ " responseDTO.getMessage() : " + responseDTO.getMessage() + " responseDTO.getStatus: " + responseDTO.getStatus()
						+ " responseDTO.getErrorCode() : " + responseDTO.getMessage() + " responseDTO.getErrorMessage(): " + responseDTO.getErrorMessage()
						+ " apiRespMap: " + apiRespMap,  "RemitTransactionServicesRESTImpl.java", logFileName, null, Logger.INFO, requestDto.getGroupId());
				
				if (apiRespMap.isEmpty() || !apiRespMap.containsKey("apiRespStatus") || apiRespMap.get("apiRespStatus") == null || ((String) apiRespMap.get("apiRespStatus")).isEmpty()) {
					Logger.log("\n 948 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
					responseDTO.setMessage("Failed To Update Payout Status.");
					responseDTO.setStatus("F");
					responseDTO.setErrorCode("40346");
				}else {
					Logger.log("\n 952 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
					responseDTO.setMessage(String.valueOf(apiRespMap.get("apiRespMsg")));
					responseDTO.setStatus(String.valueOf(apiRespMap.get("apiRespStatus")));	
					responseDTO.setErrorCode(String.valueOf(apiRespMap.get("rtrnErrorCode")));	
				}
				
				/*if (resultData > 0) {
					Logger.log("\n 937 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
					responseDTO.setMessage("Payout status updated successfully.");
					responseDTO.setStatus("S");
				} else {
					Logger.log("\n 941 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
					responseDTO.setMessage("Failed to update payout status.");
					responseDTO.setStatus("F");
				}*/
			} catch (Throwable t) {
				Logger.log("\n  946 Error in getTransactionDetails", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
				responseDTO.setErrorCode("2041");
				responseDTO.setErrorMessage("Error in while getting transaction details.");
				responseDTO.setStatus("F");
			}
			Logger.log("\n 951 updateDisbursementPayoutStatus  ", "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
		}
		Logger.log("\n 1563 Final respose updateDisbursementPayoutStatus \n\n requestDto.getTxnRefNo() : " + requestDto.getTxnRefNo() +" responseDTO :" + responseDTO, "AlfaNowService.java", logFileName, null , Logger.INFO, requestDto.getGroupId());
		return responseDTO;
	}

}

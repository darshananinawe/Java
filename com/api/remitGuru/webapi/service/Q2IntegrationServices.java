package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.Q2IntegrationController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.Q2RequestDTO;
import com.api.remitGuru.webapi.entity.Q2ResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class Q2IntegrationServices {

	private final String logFileName = "Q2Integration";

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Q2ResponseDTO getAccessToken(RemitAPIRequestDTO requestDto) throws Throwable {

		Q2ResponseDTO responseDTO = new Q2ResponseDTO();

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
		String errorDescription = null, error = null;

		try {

			Q2IntegrationController controller = new Q2IntegrationController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());

			Map<String, Object> resultData = controller.getAccessToken(userData);

			if (resultData.isEmpty() || !resultData.containsKey("access_token") || resultData.get("access_token") == null || ((String) resultData.get("access_token")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error in getting access token");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			errorDescription = resultData.containsKey("error_description") ? (String) resultData.get("error_description") : null;
			error = resultData.containsKey("error") ? (String) resultData.get("error") : null;

		} catch (Throwable t) {
			Logger.log("Error in scanIndividual", "Q2Service.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(error != null ? error : "9012");
			responseDTO.setErrorMessage(errorDescription != null ? errorDescription : "Error in getting access token");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got access token.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Q2ResponseDTO getAccountList(Q2RequestDTO requestDto) throws Throwable {

		Q2ResponseDTO responseDTO = new Q2ResponseDTO();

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

		if (requestDto.getAccessToken() != null && !requestDto.getAccessToken().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("accessToken", "accessToken", requestDto.getAccessToken());
			siteValidation.checkSpaceValueEntered("accessToken", "accessToken", requestDto.getAccessToken());
			// siteValidation.validateLength("authToken", "authToken", requestDto.getAuthToken(), 5, 100);
		}

		siteValidation.checkMandatoryTxtbox("userName", "userName", requestDto.getUserName());
		siteValidation.checkSpaceValueEntered("userName", "userName", requestDto.getUserName());
		siteValidation.validateLength("userName", "userName", requestDto.getUserName(), 5, 150);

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
		String message = null, errorCode = null;

		try {

			Q2IntegrationController controller = new Q2IntegrationController();

			// get the access token
			if (requestDto.getAccessToken() == null || requestDto.getAccessToken().isEmpty()) {
				ArrayList<String> userData = new ArrayList<>();
				userData.add(requestDto.getGroupId());
				userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());

				Map<String, Object> resultData = controller.getAccessToken(userData);

				if (resultData.isEmpty() || !resultData.containsKey("access_token") || resultData.get("access_token") == null || ((String) resultData.get("access_token")).isEmpty()) {
					// return error
					responseDTO.setResultData(resultData);
					responseDTO.setErrorMessage("Error in getting access token");
					responseDTO.setStatus("F");
					return responseDTO;
				} else {
					requestDto.setAccessToken((String) resultData.get("access_token"));
				}
			}

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getAccessToken() == null ? "" : requestDto.getAccessToken());
			userData.add(requestDto.getUserName() == null ? "" : requestDto.getUserName());

			Map<String, Object> resultData = controller.getAccountList(userData);

			if (resultData.isEmpty() || !resultData.containsKey("status") || resultData.get("status") == null || ((String) resultData.get("status")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting account list.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in getAccountList", "Q2Service.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error occurred while getting account list from Q2 for verification.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got Details.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Q2ResponseDTO addFundsTransfer(Q2RequestDTO requestDto) throws Throwable {

		Q2ResponseDTO responseDTO = new Q2ResponseDTO();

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

		if (requestDto.getAccessToken() != null && !requestDto.getAccessToken().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("accessToken", "accessToken", requestDto.getAccessToken());
			siteValidation.checkSpaceValueEntered("accessToken", "accessToken", requestDto.getAccessToken());
			// siteValidation.validateLength("authToken", "authToken", requestDto.getAuthToken(), 5, 100);
		}

		siteValidation.checkMandatoryTxtbox("loginName", "loginName", requestDto.getLoginName());
		siteValidation.checkSpaceValueEntered("loginName", "loginName", requestDto.getLoginName());
		siteValidation.validateLength("loginName", "loginName", requestDto.getLoginName(), 3, 150);

		siteValidation.checkMandatoryTxtbox("amount", "label.common.amount", requestDto.getAmount());
		siteValidation.checkNumericValue("amount", "label.common.amount", requestDto.getAmount());
		siteValidation.checkSpaceValueEntered("amount", "label.common.amount", requestDto.getAmount());
		siteValidation.validateLength("amount", "label.common.amount", requestDto.getAmount(), 1, 9);

		siteValidation.checkMandatoryTxtbox("fromAccount", "fromAccount", requestDto.getFromAccount());
		siteValidation.checkAplhaOrNumeric("fromAccount", "fromAccount", requestDto.getFromAccount());
		siteValidation.checkSpaceValueEntered("fromAccount", "fromAccount", requestDto.getFromAccount());
		siteValidation.validateLength("fromAccount", "fromAccount", requestDto.getFromAccount(), 2, 50);

		if (requestDto.getToAccount() != null && !requestDto.getToAccount().isEmpty()) {
			// if user provide this then use this else transfer to NOSTRO account
			siteValidation.checkMandatoryTxtbox("toAccount", "toAccount", requestDto.getToAccount());
			siteValidation.checkAplhaOrNumeric("toAccount", "toAccount", requestDto.getToAccount());
			siteValidation.checkSpaceValueEntered("toAccount", "toAccount", requestDto.getToAccount());
			siteValidation.validateLength("toAccount", "toAccount", requestDto.getToAccount(), 2, 50);
		}

		if (requestDto.getDesc() != null && !requestDto.getDesc().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("description", "description", requestDto.getDesc());
			siteValidation.validateLength("description", "description", requestDto.getDesc(), 1, 150);
		}

		// expecting true or false
		if (requestDto.getAuthorize() != null && !requestDto.getAuthorize().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("authorize", "authorize", requestDto.getAuthorize());
			siteValidation.validateLength("authorize", "authorize", requestDto.getAuthorize(), 4, 5);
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
		String message = null, errorCode = null;

		try {

			Q2IntegrationController controller = new Q2IntegrationController();

			// get the access token
			if (requestDto.getAccessToken() == null || requestDto.getAccessToken().isEmpty()) {
				ArrayList<String> userData = new ArrayList<>();
				userData.add(requestDto.getGroupId());
				userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());

				Map<String, Object> resultData = controller.getAccessToken(userData);

				if (resultData.isEmpty() || !resultData.containsKey("access_token") || resultData.get("access_token") == null || ((String) resultData.get("access_token")).isEmpty()) {
					// return error
					responseDTO.setResultData(resultData);
					responseDTO.setErrorMessage("Error in getting access token");
					responseDTO.setStatus("F");
					return responseDTO;
				} else {
					requestDto.setAccessToken((String) resultData.get("access_token"));
				}
			}

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getAccessToken() == null ? "" : requestDto.getAccessToken());

			userData.add(requestDto.getLoginName() == null ? "" : requestDto.getLoginName());
			userData.add(requestDto.getToAccount() == null ? "" : requestDto.getToAccount());
			userData.add(requestDto.getFromAccount() == null ? "" : requestDto.getFromAccount());
			userData.add(requestDto.getAmount() == null ? "" : requestDto.getAmount());
			userData.add(requestDto.getAuthorize() == null ? "true" : requestDto.getAuthorize());
			userData.add(requestDto.getDesc() == null ? "" : requestDto.getDesc());

			Map<String, Object> resultData = controller.addFundsTransfer(userData);

			if (resultData.isEmpty() || !resultData.containsKey("status") || resultData.get("status") == null || ((String) resultData.get("status")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while adding funds transfer");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in addFundsTransfer", "Q2Service.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error occurred while adding funds transfer");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Funds transfer added");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

}

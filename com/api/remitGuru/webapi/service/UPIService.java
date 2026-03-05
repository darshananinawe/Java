package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.UPIIntegrationsController;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.UPIRequestDTO;
import com.api.remitGuru.webapi.entity.UPIResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class UPIService {

	private final String logFileName = "UpiIntegration";

	public UPIResponseDTO verifyVPA(UPIRequestDTO requestDto) throws Throwable {

		UPIResponseDTO responseDTO = new UPIResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("vpa", "vpa", requestDto.getVpa());
		siteValidation.checkSpaceValueEntered("vpa", "vpa", requestDto.getVpa());
		siteValidation.validateLength("vpa", "label.common.admin.vpa", requestDto.getVpa(), 3, 100);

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

		ArrayList<String> userData = new ArrayList<>();
		userData.add(requestDto.getGroupId());
		userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
		userData.add(requestDto.getGeoCode() == null ? "" : requestDto.getGeoCode());
		userData.add(requestDto.getLocation() == null ? "" : requestDto.getLocation());
		userData.add(requestDto.getIpAddress() == null ? "" : requestDto.getIpAddress());

		String status = "F";

		try {

			UPIIntegrationsController controller = new UPIIntegrationsController();

			// client handshake
			Map<String, Object> resultData = controller.oauth2ClientHandshake(userData);
			if (resultData.isEmpty() || !resultData.containsKey("clientSecret") || resultData.get("clientSecret") == null || ((String) resultData.get("clientSecret")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error while performing handshake");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			// get auth-token
			userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // UserId is used as clientId
			userData.add((String) resultData.get("clientSecret"));
			resultData = controller.getAccessToken(userData);

			if (resultData.isEmpty() || !resultData.containsKey("access_token") || resultData.get("access_token") == null || ((String) resultData.get("access_token")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error in getting access token");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			// verify VPS
			userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // UserId is used as clientId
			userData.add((String) resultData.get("access_token"));
			userData.add(requestDto.getVpa()); // user's VPA
			resultData = controller.checkVPA(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while VPA verification");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in UpiIntegration", "UPIService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in VPA verification");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("VPA verification successfully done.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	public UPIResponseDTO verifyVPAUsingLastMilesAPI(UPIRequestDTO requestDto) throws Throwable {

		UPIResponseDTO responseDTO = new UPIResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("vpa", "vpa", requestDto.getVpa());
		siteValidation.checkSpaceValueEntered("vpa", "vpa", requestDto.getVpa());
		siteValidation.validateLength("vpa", "label.common.admin.vpa", requestDto.getVpa(), 3, 100);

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

		ArrayList<String> userData = new ArrayList<>();
		userData.add(requestDto.getGroupId());
		userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
		userData.add(requestDto.getGeoCode() == null ? "" : requestDto.getGeoCode());
		userData.add(requestDto.getLocation() == null ? "" : requestDto.getLocation());
		userData.add(requestDto.getIpAddress() == null ? "" : requestDto.getIpAddress());

		String status = "F";

		try {

			UPIIntegrationsController controller = new UPIIntegrationsController();

			// verify VPS
			userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // UserId is used as clientId
			userData.add(requestDto.getVpa()); // user's VPA
			Map<String, Object> resultData = controller.verifyVPAUsingLastMilesAPI(userData);

			if (resultData.isEmpty() || !resultData.containsKey("error_code") || resultData.get("error_code") == null || ((String) resultData.get("error_code")).isEmpty()
					|| !((String) resultData.get("error_code")).equals("0")) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while VPA verification");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in UpiIntegration", "UPIService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in VPA verification");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("VPA verification successfully done.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

}

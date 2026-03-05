package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.KiaIntegrationsController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.KiaRequestDTO;
import com.api.remitGuru.webapi.entity.KiaResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class KiaService {

	private final String logFileName = "KiaIntegration";

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public KiaResponseDTO scanIndividual(KiaRequestDTO requestDto) throws Throwable {

		KiaResponseDTO responseDTO = new KiaResponseDTO();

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

//		siteValidation.checkMandatoryTxtbox("authToken", "authToken", requestDto.getAuthToken());
//		siteValidation.checkSpaceValueEntered("authToken", "authToken", requestDto.getAuthToken());
//		siteValidation.validateLength("authToken", "label.common.kia.authToken", requestDto.getAuthToken(), 5, 100);

		// Each request to Kiya should include ("name", "dateOfBirth", "country" , "nationalId" , as the mandatory parameters)

		siteValidation.checkMandatoryTxtbox("name", "name", requestDto.getName());
		siteValidation.validateLength("name", "label.common.kia.name", requestDto.getName(), 2, 150);

		siteValidation.checkMandatoryTxtbox("country", "country", requestDto.getCountry());
		siteValidation.checkSpaceValueEntered("country", "country", requestDto.getCountry());
		siteValidation.validateLength("country", "label.common.kia.country", requestDto.getCountry(), 1, 4);

//		if (null != requestDto.getDateOfBirth() && !requestDto.getDateOfBirth().isEmpty()) {
		siteValidation.checkMandatoryTxtbox("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth());
		siteValidation.checkSpaceValueEntered("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth());
//		}

		siteValidation.checkMandatoryTxtbox("nationalId", "nationalId", requestDto.getNationalId());
		siteValidation.checkSpaceValueEntered("nationalId", "nationalId", requestDto.getNationalId());
		siteValidation.validateLength("nationalId", "label.common.kia.nationalId", requestDto.getNationalId(), 1, 50);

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

			KiaIntegrationsController controller = new KiaIntegrationsController();

			// get auth-token

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());

			Map<String, Object> resultData = controller.getAccessToken(userData);

			if (resultData.isEmpty() || !resultData.containsKey("token") || resultData.get("token") == null || ((String) resultData.get("token")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error in getting access token");
				responseDTO.setStatus("F");
				return responseDTO;
			}
			

			String strAddnDtls = requestDto.getAdditionalDetails() == null ? "" : requestDto.getAdditionalDetails();
			String event = "", rgtn = "", recvNickname = "", agencyId = "", ownerInfoId = "";
			if(!strAddnDtls.equals(""))
			{
				event = (strAddnDtls.split("~"))[0]; // REG / TXN / OWNER-INFO
				rgtn = (strAddnDtls.split("~"))[1];
				recvNickname = (strAddnDtls.split("~"))[2];
				agencyId = (strAddnDtls.split("~"))[3];
				ownerInfoId = (strAddnDtls.split("~"))[4];
			}

			// scanIndividual
			userData.add((String) resultData.get("validTill")); // 2
			userData.add((String) resultData.get("token")); // 3 index
			userData.add(requestDto.getName() == null ? "" : requestDto.getName());
			userData.add(requestDto.getDateOfBirth() == null ? "" : requestDto.getDateOfBirth());
			userData.add(requestDto.getCountry() == null ? "" : requestDto.getCountry());
			userData.add(requestDto.getNationalId() == null ? "" : requestDto.getNationalId());
//			userData.add(requestDto.getListName() == null ? "" : requestDto.getCountry());
//			userData.add(requestDto.getSourceSystem() == null ? "" : requestDto.getCountry());
//			userData.add(requestDto.getNameMatchPercent() == null ? "" : requestDto.getCountry());
//			userData.add(requestDto.getOverallMatchPercent() == null ? "" : requestDto.getCountry());
//			userData.add(requestDto.getTopRecordCount() == null ? "" : requestDto.getCountry());
			
			
			userData.add(event); // 8 -	EVENT
			userData.add(rgtn); // 9 -	RGTN
			userData.add(recvNickname); // 10 -	nickname
			userData.add(agencyId); // 11 -	agencyid
			userData.add(ownerInfoId); // 12 -	ownerinfoid
			userData.add(agencyId); // 13 -	agencyid
			userData.add(requestDto.getSendCountry()); //14 countryCode
			
			resultData = controller.scanIndividual(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while scanning individual");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in scanIndividual", "KiaService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in scanning individual.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Individual scaning successfully done.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

}

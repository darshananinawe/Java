package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.LuluIntegrationController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.LuluEnquireTransactionReqDTO;
import com.api.remitGuru.webapi.entity.LuluConfirmTransactionReqDTO;
import com.api.remitGuru.webapi.entity.LuluCreateQuoteRequestDTO;
import com.api.remitGuru.webapi.entity.LuluCreateTransactionReqDTO;
import com.api.remitGuru.webapi.entity.LuluEnquireTransactionReqDTO;
import com.api.remitGuru.webapi.entity.LuluGetCodesRequestDTO;
import com.api.remitGuru.webapi.entity.LuluGetRatesRequestDTO;
import com.api.remitGuru.webapi.entity.LuluGetServiceCorridorRequestDto;
import com.api.remitGuru.webapi.entity.LuluLookupRequestDTO;
import com.api.remitGuru.webapi.entity.LuluMasterBanksRequestDTO;
import com.api.remitGuru.webapi.entity.LuluMasterBranchesRequestDTO;
import com.api.remitGuru.webapi.entity.LuluOnboardingRequestDTO;
import com.api.remitGuru.webapi.entity.LuluRequestEkycDTO;
import com.api.remitGuru.webapi.entity.LuluResponseDTO;
import com.api.remitGuru.webapi.entity.LuluUaePassRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class LuluIntegrationServices {

	private final String logFileName = "LuluIntegration";

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO getAccessToken(RemitAPIRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in scanIndividual", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in getting access token");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got access token.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO getCodes(LuluGetCodesRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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

			Map<String, Object> resultData = controller.getCodes(userData);

			if (resultData.isEmpty() || !resultData.containsKey("status") || resultData.get("status") == null || ((String) resultData.get("status")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error in getting codes.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in scanIndividual", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in getting access token");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got Codes.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO onBoarding(LuluOnboardingRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());

		int minNameLen = 1, maxNameLen = 75;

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

		siteValidation.checkMandatoryTxtbox("salutation", "salutation", requestDto.getSalutation());
		siteValidation.validateNickName("salutation", "salutation", requestDto.getSalutation());
		siteValidation.validateLength("salutation", "salutation", requestDto.getSalutation(), 1, 4);
		siteValidation.checkSpaceValueEntered("salutation", "salutation", requestDto.getSalutation());

		siteValidation.checkMandatoryTxtbox("firstName", "label.common.firstName", requestDto.getFirstName());
		siteValidation.checkSpaceValueEntered("firstName", "label.common.firstName", requestDto.getFirstName());
		siteValidation.validateName("firstName", "label.common.firstName", requestDto.getFirstName());
		siteValidation.validateLength("firstName", "label.common.firstName", requestDto.getFirstName(), minNameLen, maxNameLen);

//		siteValidation.checkMandatoryTxtbox("middleName", "label.common.middleName", requestDto.getMiddleName());
//		siteValidation.validateName("middleName", "label.common.middleName", requestDto.getMiddleName());
//		siteValidation.checkSpaceValueEntered("middleName", "label.common.middleName", requestDto.getMiddleName());
//		siteValidation.validateLength("middleName", "label.common.middleName", requestDto.getMiddleName(), minNameLen, maxNameLen);

		siteValidation.checkMandatoryTxtbox("lastName", "label.common.lastName", requestDto.getLastName());
		siteValidation.checkSpaceValueEntered("lastName", "label.common.lastName", requestDto.getLastName());
		siteValidation.validateName("lastName", "label.common.lastName", requestDto.getLastName());
		siteValidation.validateLength("lastName", "label.common.lastName", requestDto.getLastName(), minNameLen, maxNameLen);

		siteValidation.checkMandatoryTxtbox("nationality", "nationality", requestDto.getNationality());
		siteValidation.checkSpaceValueEntered("nationality", "nationality", requestDto.getNationality());
		siteValidation.checkStringValue("nationality", "nationality", requestDto.getNationality());
		siteValidation.validateLength("nationality", "nationality", requestDto.getNationality(), 2, 2);

		siteValidation.checkMandatoryTxtbox("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth()); // 1953-01-01
		siteValidation.checkSpaceValueEntered("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth());

		if (null != requestDto.getDateOfBirth() && !requestDto.getDateOfBirth().isEmpty()) {
			siteValidation.validateLength("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth(), 8, 10);

			if (requestDto.getDateOfBirth().indexOf("-") > -1) {
				String temp[] = requestDto.getDateOfBirth().split("-", -1);
				if (temp.length > 2) {
					siteValidation.validateDOB("dateOfBirth", "dateOfBirth", "dateOfBirth", "label.common.dateOfBirth", "label.common.monthOfBirth", "label.common.yearOfBirth", temp[2], temp[1], temp[0]);
				} else {
					siteValidation.addErrorMessage("dateOfBirth", "constraint.AssertValid.violated", "context", "dateOfBirth", requestDto.getDateOfBirth());
				}
			} else {
				siteValidation.addErrorMessage("dateOfBirth", "constraint.AssertValid.violated", "context", "dateOfBirth", requestDto.getDateOfBirth());
			}
		}

		siteValidation.checkMandatoryTxtbox("countryOfBirth", "countryOfBirth", requestDto.getCountryOfBirth());
		siteValidation.checkSpaceValueEntered("countryOfBirth", "countryOfBirth", requestDto.getCountryOfBirth());
		siteValidation.checkStringValue("countryOfBirth", "countryOfBirth", requestDto.getCountryOfBirth());
		siteValidation.validateLength("countryOfBirth", "countryOfBirth", requestDto.getCountryOfBirth(), 2, 2);

		// if (requestDto.getVisaTypeCode() != null && !"".equals(requestDto.getVisaTypeCode())) {
		siteValidation.checkMandatoryTxtbox("visaTypeCode", "visaTypeCode", requestDto.getVisaTypeCode());
		siteValidation.checkNumberValue("visaTypeCode", "visaTypeCode", requestDto.getVisaTypeCode());
		siteValidation.validateLength("visaTypeCode", "visaTypeCode", requestDto.getVisaTypeCode(), 1, 3);
		// }

		siteValidation.checkSpaceValueEntered("gender", "label.common.gender", requestDto.getGender());
		siteValidation.checkStringValue("gender", "label.common.gender", requestDto.getGender());
		siteValidation.validateLength("gender", "label.common.gender", requestDto.getGender(), 1, 1);

		siteValidation.checkMandatorySelectbox("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.checkSpaceValueEntered("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.validatePhoneNo("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode(), 1, 3);

		siteValidation.checkMandatoryTxtbox("mobileNo", "mobileNo", requestDto.getMobileNumber());
		siteValidation.checkSpaceValueEntered("mobileNo", "mobileNo", requestDto.getMobileNumber());
		siteValidation.validatePhoneNo("mobileNo", "mobileNo", requestDto.getMobileNumber(), 7, 20);

		siteValidation.checkMandatoryTxtbox("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.checkSpaceValueEntered("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.validateEmailId("emailId", "label.common.emailId", requestDto.getEmail());

		if (requestDto.getProfessionCode() != null && !"".equals(requestDto.getProfessionCode())) {
			siteValidation.checkMandatoryTxtbox("professionCode", "professionCode", requestDto.getProfessionCode());
			siteValidation.checkNumberValue("professionCode", "professionCode", requestDto.getProfessionCode());
			siteValidation.validateLength("professionCode", "professionCode", requestDto.getProfessionCode(), 1, 4);
		}

		siteValidation.checkMandatorySelectbox("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.validateLength("countryCode", "countryCode", requestDto.getCountryCode(), 2, 2);

		siteValidation.checkMandatorySelectbox("countryOfResidence", "countryOfResidence", requestDto.getCountryOfResidence());
		siteValidation.checkSpaceValueEntered("countryOfResidence", "countryOfResidence", requestDto.getCountryOfResidence());
		siteValidation.checkStringValue("countryOfResidence", "countryOfResidence", requestDto.getCountryOfResidence());
		siteValidation.validateLength("countryOfResidence", "countryOfResidence", requestDto.getCountryOfResidence(), 2, 2);

		// Emirates id
		siteValidation.checkMandatoryTxtbox("id", "id", requestDto.getId());
		siteValidation.checkNumberValue("id", "id", requestDto.getId());
		siteValidation.validateLength("id", "id", requestDto.getId(), 10, 15);

		siteValidation.checkMandatoryTxtbox("issued_counissuedCountryCodetry_code", "issuedCountryCode", requestDto.getIssuedCountryCode());
		siteValidation.checkSpaceValueEntered("issuedCountryCode", "issuedCountryCode", requestDto.getIssuedCountryCode());
		siteValidation.checkStringValue("issuedCountryCode", "issuedCountryCode", requestDto.getIssuedCountryCode());
		siteValidation.validateLength("issuedCountryCode", "issuedCountryCode", requestDto.getIssuedCountryCode(), 2, 2);

		if (requestDto.getAnnualIncomeRangeId() != null && !"".equals(requestDto.getAnnualIncomeRangeId())) {
			siteValidation.checkMandatoryTxtbox("annualIncomeRangeId", "annualIncomeRangeId", requestDto.getAnnualIncomeRangeId());
			siteValidation.checkNumberValue("annualIncomeRangeId", "annualIncomeRangeId", requestDto.getAnnualIncomeRangeId());
			siteValidation.validateLength("annualIncomeRangeId", "annualIncomeRangeId", requestDto.getAnnualIncomeRangeId(), 1, 10);
		}

		if (requestDto.getEmployerName() != null && !"".equals(requestDto.getEmployerName())) {
			siteValidation.checkMandatoryTxtbox("employerName", "employerName", requestDto.getEmployerName());
			siteValidation.validateMessage("employerName", "employerName", requestDto.getEmployerName());
			siteValidation.validateLength("employerName", "employerName", requestDto.getEmployerName(), 2, 150);
			siteValidation.checkSpaceValueEntered("employerName", "employerName", requestDto.getEmployerName());
		}

		if (requestDto.getIncomeType() != null && !"".equals(requestDto.getIncomeType())) {
			siteValidation.checkMandatoryTxtbox("incomeType", "incomeType", requestDto.getIncomeType());
			siteValidation.checkNumberValue("incomeType", "incomeType", requestDto.getIncomeType());
			siteValidation.validateLength("incomeType", "incomeType", requestDto.getIncomeType(), 1, 10);
		}

		if (requestDto.getTxVolMonth() != null && !"".equals(requestDto.getTxVolMonth())) {
			siteValidation.checkMandatoryTxtbox("txVolMonth", "txVolMonth", requestDto.getTxVolMonth());
			siteValidation.checkNumberValue("txVolMonth", "txVolMonth", requestDto.getTxVolMonth());
			// siteValidation.validateLength("txVolMonth", "txVolMonth", requestDto.getTxVolMonth(), 1, 10);
		}

		if (requestDto.getTxnCountMonth() != null && !"".equals(requestDto.getTxnCountMonth())) {
			siteValidation.checkMandatoryTxtbox("txnCountMonth", "txnCountMonth", requestDto.getTxnCountMonth());
			siteValidation.checkNumberValue("txnCountMonth", "txnCountMonth", requestDto.getTxnCountMonth());
			// siteValidation.validateLength("txnCountMonth", "txnCountMonth", requestDto.getTxnCountMonth(), 1, 10);
		}

		// addressType - PERMANENT
		if (null != requestDto.getAddressType() && !"".equals(requestDto.getAddressType())) {
			siteValidation.checkStringValue("addressType", "addressType", requestDto.getAddressType());
			siteValidation.validateLength("addressType", "addressType", requestDto.getAddressType(), 1, 50);
			siteValidation.checkSpaceValueEntered("addressType", "addressType", requestDto.getAddressType());
		}

		// line 3
		siteValidation.validateAddress("buildingNumber", "buildingNumber", requestDto.getBuildingNumber());
		siteValidation.validateLength("buildingNumber", "buildingNumber", requestDto.getBuildingNumber(), 1, 500);
		siteValidation.checkSpaceValueEntered("buildingNumber", "buildingNumber", requestDto.getBuildingNumber());

		// line 2
		siteValidation.validateAddress("streetName", "streetName", requestDto.getStreetName());
		siteValidation.checkSpaceValueEntered("streetName", "streetName", requestDto.getStreetName());
		siteValidation.validateLength("streetName", "streetName", requestDto.getStreetName(), 1, 900);

		// line 1
		siteValidation.validateAddress("addressLine", "addressLine", requestDto.getAddressLine());
		siteValidation.validateLength("addressLine", "addressLine", requestDto.getAddressLine(), 1, 900);
		siteValidation.checkSpaceValueEntered("addressLine", "addressLine", requestDto.getAddressLine());

		// address country
		siteValidation.checkMandatoryTxtbox("addressCountryCode", "addressCountryCode", requestDto.getAddressCountryCode());
		siteValidation.checkStringValue("addressCountryCode", "addressCountryCode", requestDto.getAddressCountryCode());
		siteValidation.validateLength("addressCountryCode", "addressCountryCode", requestDto.getAddressCountryCode(), 2, 2);
		siteValidation.checkSpaceValueEntered("addressCountryCode", "addressCountryCode", requestDto.getAddressCountryCode());

		// if (null != requestDto.getCountrySubdivision() && !"".equals(requestDto.getCountrySubdivision())) { // state
		siteValidation.validateCityState("countrySubdivision", "countrySubdivision", requestDto.getCountrySubdivision());
		siteValidation.validateLength("countrySubdivision", "countrySubdivision", requestDto.getCountrySubdivision(), 1, 60);
		siteValidation.checkSpaceValueEntered("countrySubdivision", "countrySubdivision", requestDto.getCountrySubdivision());
		// }

		siteValidation.validateCityState("townName", "townName", requestDto.getTownName());
		siteValidation.validateLength("townName", "townName", requestDto.getTownName(), 1, 60);
		siteValidation.checkSpaceValueEntered("townName", "townName", requestDto.getTownName());

		siteValidation.checkMandatoryTxtbox("postCode", "postCode", requestDto.getPostCode());
		siteValidation.checkSpaceValueEntered("postCode", "postCode", requestDto.getPostCode());
		siteValidation.validateCountryZipCode("postCode", "postCode", requestDto.getAddressCountryCode(), requestDto.getPostCode());

		// addressType - PRESENT
		if (null != requestDto.getAddressType2() && !"".equals(requestDto.getAddressType2())) {
			siteValidation.checkStringValue("addressType2", "addressType2", requestDto.getAddressType2());
			siteValidation.validateLength("addressType2", "addressType2", requestDto.getAddressType2(), 1, 50);
			siteValidation.checkSpaceValueEntered("addressType2", "addressType2", requestDto.getAddressType2());
		}

		// line 3
		if (null != requestDto.getBuildingNumber2() && !"".equals(requestDto.getBuildingNumber2())) {
			siteValidation.validateAddress("buildingNumber2", "buildingNumber2", requestDto.getBuildingNumber2());
			siteValidation.validateLength("buildingNumber2", "buildingNumber2", requestDto.getBuildingNumber2(), 1, 500);
			siteValidation.checkSpaceValueEntered("buildingNumber2", "buildingNumber2", requestDto.getBuildingNumber2());
		}

		// line 2
		if (null != requestDto.getStreetName2() && !"".equals(requestDto.getStreetName2())) {
			siteValidation.validateAddress("streetName2", "streetName2", requestDto.getStreetName2());
			siteValidation.checkSpaceValueEntered("streetName2", "streetName2", requestDto.getStreetName2());
			siteValidation.validateLength("streetName2", "streetName2", requestDto.getStreetName2(), 1, 900);
		}

		// line 1
		if (null != requestDto.getAddressLine2() && !"".equals(requestDto.getAddressLine2())) {
			siteValidation.validateAddress("addressLine2", "addressLine2", requestDto.getAddressLine2());
			siteValidation.validateLength("addressLine2", "addressLine2", requestDto.getAddressLine2(), 1, 900);
			siteValidation.checkSpaceValueEntered("addressLine2", "addressLine2", requestDto.getAddressLine2());
		}

		// address country
		if (null != requestDto.getAddressCountryCode2() && !"".equals(requestDto.getAddressCountryCode2())) {
			siteValidation.checkMandatoryTxtbox("addressCountryCode2", "addressCountryCode2", requestDto.getAddressCountryCode2());
			siteValidation.checkStringValue("addressCountryCode2", "addressCountryCode2", requestDto.getAddressCountryCode2());
			siteValidation.validateLength("addressCountryCode2", "addressCountryCode2", requestDto.getAddressCountryCode2(), 2, 2);
			siteValidation.checkSpaceValueEntered("addressCountryCode2", "addressCountryCode2", requestDto.getAddressCountryCode2());
		}

		if (null != requestDto.getCountrySubdivision2() && !"".equals(requestDto.getCountrySubdivision2())) { // state
			siteValidation.validateCityState("countrySubdivision2", "countrySubdivision2", requestDto.getCountrySubdivision2());
			siteValidation.validateLength("countrySubdivision2", "countrySubdivision2", requestDto.getCountrySubdivision2(), 1, 60);
			siteValidation.checkSpaceValueEntered("countrySubdivision2", "countrySubdivision2", requestDto.getCountrySubdivision2());
		}

		if (null != requestDto.getTownName2() && !"".equals(requestDto.getTownName2())) {
			siteValidation.validateCityState("townName2", "townName2", requestDto.getTownName2());
			siteValidation.validateLength("townName2", "townName2", requestDto.getTownName2(), 1, 60);
			siteValidation.checkSpaceValueEntered("townName2", "townName2", requestDto.getTownName2());
		}

		if (null != requestDto.getPostCode2() && !"".equals(requestDto.getPostCode2())) {
			siteValidation.checkMandatoryTxtbox("postCode2", "postCode2", requestDto.getPostCode2());
			siteValidation.checkSpaceValueEntered("postCode2", "postCode2", requestDto.getPostCode2());
			siteValidation.validateCountryZipCode("postCode2", "postCode2", requestDto.getAddressCountryCode2(), requestDto.getPostCode2());
		}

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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
			userData.add(requestDto.getGroupId()); // 0
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // 1
			userData.add(requestDto.getAccessToken() == null ? "" : requestDto.getAccessToken()); // 2

			userData.add(requestDto.getSalutation() == null ? "" : requestDto.getSalutation()); // 3
			userData.add(requestDto.getFirstName() == null ? "" : requestDto.getFirstName()); // 4
			userData.add(requestDto.getMiddleName() == null ? "NULL" : requestDto.getMiddleName()); // 5
			userData.add(requestDto.getLastName() == null ? "" : requestDto.getLastName());
			userData.add(requestDto.getNationality() == null ? "" : requestDto.getNationality());
			userData.add(requestDto.getDateOfBirth() == null ? "" : requestDto.getDateOfBirth());
			userData.add(requestDto.getCountryOfBirth() == null ? "" : requestDto.getCountryOfBirth());
			userData.add(requestDto.getVisaTypeCode() == null ? "" : requestDto.getVisaTypeCode());
			userData.add(requestDto.getGender() == null ? "" : requestDto.getGender());
			String mobileNumber = (requestDto.getMobilePhoneCode() == null ? "" : requestDto.getMobilePhoneCode()) + (requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());
			if (!mobileNumber.startsWith("+")) {
				mobileNumber = "+" + mobileNumber;
			}
			userData.add(mobileNumber); // 12
			userData.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());
			userData.add(requestDto.getProfessionCode() == null ? "" : requestDto.getProfessionCode());
			userData.add(requestDto.getCountryCode() == null ? "" : requestDto.getCountryCode()); // 15
			userData.add(requestDto.getCountryOfResidence() == null ? "" : requestDto.getCountryOfResidence());
			userData.add(requestDto.getIdCode() == null ? "" : requestDto.getIdCode()); // id_code
			userData.add(requestDto.getId() == null ? "" : requestDto.getId());// id
			userData.add(requestDto.getIssuedCountryCode() == null ? "" : requestDto.getIssuedCountryCode());
			// for first address type
			userData.add(requestDto.getAddressType() == null ? "" : requestDto.getAddressType()); // 20
			userData.add(requestDto.getBuildingNumber() == null ? "" : requestDto.getBuildingNumber());
			userData.add(requestDto.getStreetName() == null ? "" : requestDto.getStreetName());
			userData.add(requestDto.getAddressLine() == null ? "" : requestDto.getAddressLine());
			userData.add(requestDto.getAddressCountryCode() == null ? "" : requestDto.getAddressCountryCode());
			userData.add(requestDto.getCountrySubdivision() == null ? "" : requestDto.getCountrySubdivision()); // 25
			userData.add(requestDto.getTownName() == null ? "" : requestDto.getTownName());
			userData.add(requestDto.getPostCode() == null ? "" : requestDto.getPostCode());
			// for second address type
			userData.add(requestDto.getAddressType2() == null ? "" : requestDto.getAddressType2());
			userData.add(requestDto.getBuildingNumber2() == null ? "" : requestDto.getBuildingNumber2());
			userData.add(requestDto.getStreetName2() == null ? "" : requestDto.getStreetName2()); // 30
			userData.add(requestDto.getAddressLine2() == null ? "" : requestDto.getAddressLine2());
			userData.add(requestDto.getAddressCountryCode2() == null ? "" : requestDto.getAddressCountryCode2());
			userData.add(requestDto.getCountrySubdivision2() == null ? "" : requestDto.getCountrySubdivision2());
			userData.add(requestDto.getTownName2() == null ? "" : requestDto.getTownName2());
			userData.add(requestDto.getPostCode2() == null ? "" : requestDto.getPostCode2()); // 35

			userData.add(requestDto.getAnnualIncomeRangeId() == null ? "" : requestDto.getAnnualIncomeRangeId());
			userData.add(requestDto.getEmployerName() == null ? "" : requestDto.getEmployerName());
			userData.add(requestDto.getIncomeType() == null ? "" : requestDto.getIncomeType());
			userData.add(requestDto.getTxVolMonth() == null ? "" : requestDto.getTxVolMonth());
			userData.add(requestDto.getTxnCountMonth() == null ? "" : requestDto.getTxnCountMonth()); // 40

			Map<String, Object> resultData = controller.onBoarding(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while scanning individual");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in scanIndividual", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in scanning individual.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Individual scaning successfully done.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO getServiceCorridor(LuluGetServiceCorridorRequestDto requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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

			Map<String, Object> resultData = controller.getServiceCorridor(userData);

			if (resultData.isEmpty() || !resultData.containsKey("status") || resultData.get("status") == null || ((String) resultData.get("status")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error in getting codes.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in scanIndividual", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in getting access token");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got Service Corridor.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO getRates(LuluGetRatesRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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

			Map<String, Object> resultData = controller.getRates(userData);

			if (resultData.isEmpty() || !resultData.containsKey("status") || resultData.get("status") == null || ((String) resultData.get("status")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting rates.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in scanIndividual", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error occurred while getting rates.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got Rate.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO getMasterBanks(LuluMasterBanksRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		if (requestDto.getReceivingCountryCode() != null && !requestDto.getReceivingCountryCode().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("receivingCountryCode", "receivingCountryCode", requestDto.getReceivingCountryCode());
			siteValidation.checkSpaceValueEntered("receivingCountryCode", "receivingCountryCode", requestDto.getReceivingCountryCode());
		}

		if (requestDto.getReceivingMode() != null && !requestDto.getReceivingMode().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("receivingMode", "receivingMode", requestDto.getReceivingMode());
			siteValidation.checkSpaceValueEntered("receivingMode", "receivingMode", requestDto.getReceivingMode());
		}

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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

			// TODO set the remaining data here
			userData.add(requestDto.getReceivingCountryCode() == null ? "" : requestDto.getReceivingCountryCode());
			userData.add(requestDto.getReceivingMode() == null ? "" : requestDto.getReceivingMode());

			Map<String, Object> resultData = controller.getMasterBanks(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting Master Banks");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in masterBanks", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in getting Banks.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got Master Banks.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO getMasterBranches(LuluMasterBranchesRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		if (requestDto.getReceivingCountryCode() != null && !requestDto.getReceivingCountryCode().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("receivingCountryCode", "receivingCountryCode", requestDto.getReceivingCountryCode());
			siteValidation.checkSpaceValueEntered("receivingCountryCode", "receivingCountryCode", requestDto.getReceivingCountryCode());
		}

		siteValidation.checkMandatoryTxtbox("bankId", "bankId", requestDto.getBankId());
		siteValidation.checkSpaceValueEntered("bankId", "bankId", requestDto.getBankId());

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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

			// TODO set the remaining data here
			userData.add(requestDto.getBankId() == null ? "" : requestDto.getBankId());
			userData.add(requestDto.getReceivingCountryCode() == null ? "" : requestDto.getReceivingCountryCode());

			Map<String, Object> resultData = controller.getMasterBranches(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting Master Branches");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in masterBranches", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in getting Branches.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got Master Branches.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO createTransaction(LuluCreateTransactionReqDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());

		int minNameLen = 1, maxNameLen = 75;
		int minAccNo = 5, maxAccNo = 50;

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

		siteValidation.checkMandatoryTxtbox("firstName", "label.common.firstName", requestDto.getFirstName());
		siteValidation.checkSpaceValueEntered("firstName", "label.common.firstName", requestDto.getFirstName());
		siteValidation.validateName("firstName", "label.common.firstName", requestDto.getFirstName());
		siteValidation.validateLength("firstName", "label.common.firstName", requestDto.getFirstName(), minNameLen, maxNameLen);

		siteValidation.checkMandatoryTxtbox("lastName", "label.common.lastName", requestDto.getLastName());
		siteValidation.checkSpaceValueEntered("lastName", "label.common.lastName", requestDto.getLastName());
		siteValidation.validateName("lastName", "label.common.lastName", requestDto.getLastName());
		siteValidation.validateLength("lastName", "label.common.lastName", requestDto.getLastName(), minNameLen, maxNameLen);

		// luluCustomerNumber
		siteValidation.checkMandatoryTxtbox("customerNumber", "customerNumber", requestDto.getCustomerNumber());
		siteValidation.checkNumberValue("customerNumber", "customerNumber", requestDto.getCustomerNumber());
		siteValidation.validateLength("customerNumber", "customerNumber", requestDto.getCustomerNumber(), 1, 50);

		// lulu quoteId
		siteValidation.checkMandatoryTxtbox("quoteId", "quoteId", requestDto.getQuoteId());
		siteValidation.checkNumberValue("quoteId", "quoteId", requestDto.getQuoteId());
		siteValidation.validateLength("quoteId", "quoteId", requestDto.getQuoteId(), 1, 50);

		if (requestDto.getNationality() != null && !"".equals(requestDto.getNationality())) {
			siteValidation.checkMandatoryTxtbox("nationality", "nationality", requestDto.getNationality());
			siteValidation.checkSpaceValueEntered("nationality", "nationality", requestDto.getNationality());
			siteValidation.checkStringValue("nationality", "nationality", requestDto.getNationality());
			siteValidation.validateLength("nationality", "nationality", requestDto.getNationality(), 2, 2);
		}

		if (null != requestDto.getDateOfBirth() && !requestDto.getDateOfBirth().isEmpty()) {

			siteValidation.checkMandatoryTxtbox("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth()); // 1953-01-01
			siteValidation.checkSpaceValueEntered("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth());

			siteValidation.validateLength("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth(), 8, 10);

			if (requestDto.getDateOfBirth().indexOf("-") > -1) {
				String temp[] = requestDto.getDateOfBirth().split("-", -1);
				if (temp.length > 2) {
					// siteValidation.validateDOB("dateOfBirth", "dateOfBirth", "dateOfBirth", "label.common.dateOfBirth", "label.common.monthOfBirth", "label.common.yearOfBirth", temp[2], temp[1], temp[0]);
				} else {
					siteValidation.addErrorMessage("dateOfBirth", "constraint.AssertValid.violated", "context", "dateOfBirth", requestDto.getDateOfBirth());
				}
			} else {
				siteValidation.addErrorMessage("dateOfBirth", "constraint.AssertValid.violated", "context", "dateOfBirth", requestDto.getDateOfBirth());
			}
		}

		if (requestDto.getGender() != null && !"".equals(requestDto.getGender())) {
			siteValidation.checkSpaceValueEntered("gender", "label.common.gender", requestDto.getGender());
			siteValidation.checkStringValue("gender", "label.common.gender", requestDto.getGender());
			siteValidation.validateLength("gender", "label.common.gender", requestDto.getGender(), 1, 1);
		}

		siteValidation.checkMandatorySelectbox("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.checkSpaceValueEntered("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.validatePhoneNo("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode(), 1, 3);

		siteValidation.checkMandatoryTxtbox("mobileNo", "mobileNo", requestDto.getMobileNumber());
		siteValidation.checkSpaceValueEntered("mobileNo", "mobileNo", requestDto.getMobileNumber());
		siteValidation.validatePhoneNo("mobileNo", "mobileNo", requestDto.getMobileNumber(), 7, 20);

		siteValidation.checkMandatoryTxtbox("accountNumber", "accountNumber", requestDto.getAccountNumber());
		siteValidation.checkSpaceValueEntered("accountNumber", "accountNumber", requestDto.getAccountNumber());
		siteValidation.validateNumericOrAlphaNumeric("accountNo", "label.common.accountNo", requestDto.getAccountNumber(), minAccNo, maxAccNo);

		siteValidation.checkMandatoryTxtbox("routingCode", "routingCode", requestDto.getRoutingCode());
		siteValidation.checkSpaceValueEntered("routingCode", "routingCode", requestDto.getRoutingCode());
		siteValidation.checkAlphaAndNumeric("routingCode", "routingCode", requestDto.getRoutingCode());
		siteValidation.validateLength("routingCode", "routingCode", requestDto.getRoutingCode(), 11, 11);

		if (requestDto.getPurposeOfTxn() != null && !"".equals(requestDto.getPurposeOfTxn())) {
			siteValidation.checkMandatoryTxtbox("sourceOfpurposeOfTxnIncome", "purposeOfTxn", requestDto.getPurposeOfTxn());
			siteValidation.checkSpaceValueEntered("purposeOfTxn", "purposeOfTxn", requestDto.getPurposeOfTxn());
			siteValidation.validateLength("purposeOfTxn", "purposeOfTxn", requestDto.getPurposeOfTxn(), 1, 50);
//			siteValidation.checkNumberValue("purposeOfTxn", "purposeOfTxn", txnReqDto.getTxnSubPurposeId());
//			siteValidation.checkIsPositive("purposeOfTxn", "purposeOfTxn", txnReqDto.getTxnSubPurposeId());
		}

		if (requestDto.getSourceOfIncome() != null && !"".equals(requestDto.getSourceOfIncome())) {
			siteValidation.checkMandatoryTxtbox("sourceOfIncome", "sourceOfIncome", requestDto.getSourceOfIncome());
			siteValidation.checkSpaceValueEntered("sourceOfIncome", "sourceOfIncome", requestDto.getSourceOfIncome());
			siteValidation.validateLength("sourceOfIncome", "sourceOfIncome", requestDto.getSourceOfIncome(), 1, 50);
		}

		if (requestDto.getMessage() != null && !"".equals(requestDto.getMessage())) {
			siteValidation.checkMandatoryTxtbox("message", "message", requestDto.getMessage());
			siteValidation.validateMessage("message", "message", requestDto.getMessage());
			siteValidation.validateLength("message", "message", requestDto.getMessage(), 1, 150);
			siteValidation.checkSpaceValueEntered("message", "message", requestDto.getMessage());
		}

		if (requestDto.getRelationCode() != null && !"".equals(requestDto.getRelationCode())) {
			siteValidation.checkMandatoryTxtbox("relationCode", "relationCode", requestDto.getRelationCode());
			siteValidation.checkNumberValue("relationCode", "relationCode", requestDto.getRelationCode());
			siteValidation.validateLength("relationCode", "relationCode", requestDto.getRelationCode(), 1, 10);
		}

		if (requestDto.getAccountTypeCode() != null && !"".equals(requestDto.getAccountTypeCode())) {
			siteValidation.checkMandatoryTxtbox("accountTypeCode", "accountTypeCode", requestDto.getAccountTypeCode());
			siteValidation.checkNumberValue("accountTypeCode", "accountTypeCode", requestDto.getAccountTypeCode());
			siteValidation.validateLength("accountTypeCode", "accountTypeCode", requestDto.getAccountTypeCode(), 1, 10);
		}

		// addressType - PERMANENT
		if (null != requestDto.getAddressType() && !"".equals(requestDto.getAddressType())) {
			siteValidation.checkStringValue("addressType", "addressType", requestDto.getAddressType());
			siteValidation.validateLength("addressType", "addressType", requestDto.getAddressType(), 1, 50);
			siteValidation.checkSpaceValueEntered("addressType", "addressType", requestDto.getAddressType());
		}

		// line 3
		siteValidation.validateAddress("buildingNumber", "buildingNumber", requestDto.getBuildingNumber());
		siteValidation.validateLength("buildingNumber", "buildingNumber", requestDto.getBuildingNumber(), 1, 500);
		siteValidation.checkSpaceValueEntered("buildingNumber", "buildingNumber", requestDto.getBuildingNumber());

		// line 2
		siteValidation.validateAddress("streetName", "streetName", requestDto.getStreetName());
		siteValidation.checkSpaceValueEntered("streetName", "streetName", requestDto.getStreetName());
		siteValidation.validateLength("streetName", "streetName", requestDto.getStreetName(), 1, 900);

		// line 1
		siteValidation.validateAddress("addressLine", "addressLine", requestDto.getAddressLine());
		siteValidation.validateLength("addressLine", "addressLine", requestDto.getAddressLine(), 1, 900);
		siteValidation.checkSpaceValueEntered("addressLine", "addressLine", requestDto.getAddressLine());

		// address country
		siteValidation.checkMandatorySelectbox("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.validateLength("countryCode", "countryCode", requestDto.getCountryCode(), 2, 2);

		// if (null != requestDto.getCountrySubdivision() && !"".equals(requestDto.getCountrySubdivision())) { // state
		siteValidation.validateCityState("countrySubdivision", "countrySubdivision", requestDto.getCountrySubdivision());
		siteValidation.validateLength("countrySubdivision", "countrySubdivision", requestDto.getCountrySubdivision(), 1, 60);
		siteValidation.checkSpaceValueEntered("countrySubdivision", "countrySubdivision", requestDto.getCountrySubdivision());
		// }

		siteValidation.validateCityState("townName", "townName", requestDto.getTownName());
		siteValidation.validateLength("townName", "townName", requestDto.getTownName(), 1, 60);
		siteValidation.checkSpaceValueEntered("townName", "townName", requestDto.getTownName());

		siteValidation.checkMandatoryTxtbox("postCode", "postCode", requestDto.getPostCode());
		siteValidation.checkSpaceValueEntered("postCode", "postCode", requestDto.getPostCode());
		siteValidation.validateCountryZipCode("postCode", "postCode", requestDto.getCountryCode(), requestDto.getPostCode());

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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

			userData.add(requestDto.getType() == null ? "" : requestDto.getType()); // 3
			userData.add(requestDto.getSourceOfIncome() == null ? "" : requestDto.getSourceOfIncome());
			userData.add(requestDto.getPurposeOfTxn() == null ? "" : requestDto.getPurposeOfTxn()); // 5
			userData.add(requestDto.getInstrument() == null ? "" : requestDto.getInstrument());
			userData.add(requestDto.getMessage() == null ? "" : requestDto.getMessage());
			userData.add(requestDto.getCustomerNumber() == null ? "" : requestDto.getCustomerNumber());
			String mobileNumber = (requestDto.getMobilePhoneCode() == null ? "" : requestDto.getMobilePhoneCode()) + (requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());
			if (!mobileNumber.startsWith("+")) {
				mobileNumber = "+" + mobileNumber;
			}
			userData.add(mobileNumber);
			userData.add(requestDto.getFirstName() == null ? "" : requestDto.getFirstName()); // 10
			userData.add(requestDto.getLastName() == null ? "" : requestDto.getLastName());
			userData.add(requestDto.getDateOfBirth() == null ? "" : requestDto.getDateOfBirth());
			userData.add(requestDto.getGender() == null ? "" : requestDto.getGender());
			userData.add(requestDto.getAddressType() == null ? "" : requestDto.getAddressType());
			userData.add(requestDto.getAddressLine() == null ? "" : requestDto.getAddressLine()); // 15
			userData.add(requestDto.getStreetName() == null ? "" : requestDto.getStreetName());
			userData.add(requestDto.getBuildingNumber() == null ? "" : requestDto.getBuildingNumber());
			userData.add(requestDto.getPostCode() == null ? "" : requestDto.getPostCode());
			userData.add(requestDto.getTownName() == null ? "" : requestDto.getTownName()); // 19
			userData.add(requestDto.getCountrySubdivision() == null ? "" : requestDto.getCountrySubdivision()); // 20
			userData.add(requestDto.getCountryCode() == null ? "" : requestDto.getCountryCode());
			userData.add(requestDto.getNationality() == null ? "" : requestDto.getNationality());
			userData.add(requestDto.getRelationCode() == null ? "" : requestDto.getRelationCode());
			userData.add(requestDto.getAccountTypeCode() == null ? "" : requestDto.getAccountTypeCode());
			userData.add(requestDto.getAccountNumber() == null ? "" : requestDto.getAccountNumber());// 25
			userData.add(requestDto.getRoutingCode() == null ? "" : requestDto.getRoutingCode());
			userData.add(requestDto.getQuoteId() == null ? "" : requestDto.getQuoteId()); // 28

			Map<String, Object> resultData = controller.createTransaction(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while creating Transaction");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in masterBanks", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in createTransaction.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Transaction booked successfully.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO createQuote(LuluCreateQuoteRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		if (requestDto.getSendingCountryCode() != null && !requestDto.getSendingCountryCode().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("sendingCountryCode", "sendingCountryCode", requestDto.getSendingCountryCode());
			siteValidation.checkSpaceValueEntered("sendingCountryCode", "sendingCountryCode", requestDto.getSendingCountryCode());
			siteValidation.validateLength("sendingCountryCode", "sendingCountryCode", requestDto.getSendingCountryCode(), 2, 2);
		}

		if (requestDto.getSendingCurrencyCode() != null && !requestDto.getSendingCurrencyCode().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("sendingCurrencyCode", "sendingCurrencyCode", requestDto.getSendingCurrencyCode());
			siteValidation.checkSpaceValueEntered("sendingCurrencyCode", "sendingCurrencyCode", requestDto.getSendingCurrencyCode());
			siteValidation.validateLength("sendingCurrencyCode", "sendingCurrencyCode", requestDto.getSendingCurrencyCode(), 3, 3);
		}

		if (requestDto.getReceivingCountryCode() != null && !requestDto.getReceivingCountryCode().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("receivingCountryCode", "receivingCountryCode", requestDto.getReceivingCountryCode());
			siteValidation.checkSpaceValueEntered("receivingCountryCode", "receivingCountryCode", requestDto.getReceivingCountryCode());
			siteValidation.validateLength("receivingCountryCode", "receivingCountryCode", requestDto.getReceivingCountryCode(), 2, 2);
		}

		if (requestDto.getReceivingCurrencyCode() != null && !requestDto.getReceivingCurrencyCode().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("receivingCurrencyCode", "receivingCurrencyCode", requestDto.getReceivingCurrencyCode());
			siteValidation.checkSpaceValueEntered("receivingCurrencyCode", "receivingCurrencyCode", requestDto.getReceivingCurrencyCode());
			siteValidation.validateLength("receivingCurrencyCode", "receivingCurrencyCode", requestDto.getReceivingCurrencyCode(), 3, 3);
		}

		if (requestDto.getReceivingMode() != null && !requestDto.getReceivingMode().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("receivingMode", "receivingMode", requestDto.getReceivingMode());
			siteValidation.checkSpaceValueEntered("receivingMode", "receivingMode", requestDto.getReceivingMode());
		}

		if (requestDto.getQuoteType() != null && !requestDto.getQuoteType().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("quoteType", "quoteType", requestDto.getQuoteType());
			siteValidation.checkSpaceValueEntered("quoteType", "quoteType", requestDto.getQuoteType());
		}

		if (requestDto.getInstrument() != null && !requestDto.getInstrument().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("instrument", "instrument", requestDto.getInstrument());
			siteValidation.checkSpaceValueEntered("instrument", "instrument", requestDto.getInstrument());
		}

		siteValidation.checkMandatoryTxtbox("sendingAmount", "sendingAmount", requestDto.getSendingAmount());
		siteValidation.checkSpaceValueEntered("sendingAmount", "sendingAmount", requestDto.getSendingAmount());
		siteValidation.checkNumericValue("sendingAmount", "sendingAmount", requestDto.getSendingAmount());
		siteValidation.validateLength("sendingAmount", "sendingAmount", requestDto.getSendingAmount(), 1, 9);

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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

			userData.add(requestDto.getSendingCountryCode() == null ? "" : requestDto.getSendingCountryCode());
			userData.add(requestDto.getSendingCurrencyCode() == null ? "" : requestDto.getSendingCurrencyCode());
			userData.add(requestDto.getReceivingCountryCode() == null ? "" : requestDto.getReceivingCountryCode());
			userData.add(requestDto.getReceivingCurrencyCode() == null ? "" : requestDto.getReceivingCurrencyCode());

			userData.add(requestDto.getReceivingMode() == null ? "" : requestDto.getReceivingMode());
			userData.add(requestDto.getPaymentMode() == null ? "" : requestDto.getPaymentMode());
			userData.add(requestDto.getQuoteType() == null ? "" : requestDto.getQuoteType());
			userData.add(requestDto.getInstrument() == null ? "" : requestDto.getInstrument());
			userData.add(requestDto.getIsReverse());
			userData.add(requestDto.getSendingAmount() == null ? "" : requestDto.getSendingAmount());

			Map<String, Object> resultData = controller.createQuote(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while creating quote");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in CreateQuote", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in getting Create Quote.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got Create Quote.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO confirmTransaction(LuluConfirmTransactionReqDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("transactionRefNumber", "transactionRefNumber", requestDto.getTransactionRefNumber());
		siteValidation.checkNumericValue("transactionRefNumber", "transactionRefNumber", requestDto.getTransactionRefNumber());
		siteValidation.checkSpaceValueEntered("transactionRefNumber", "transactionRefNumber", requestDto.getTransactionRefNumber());
		siteValidation.validateLength("transactionRefNumber", "transactionRefNumber", requestDto.getTransactionRefNumber(), 10, 20); // max 16

		siteValidation.checkMandatoryTxtbox("bankRefNumber", "bankRefNumber", requestDto.getBankRefNumber());
		siteValidation.checkSpaceValueEntered("bankRefNumber", "bankRefNumber", requestDto.getBankRefNumber());
		siteValidation.validateLength("bankRefNumber", "bankRefNumber", requestDto.getBankRefNumber(), 5, 50);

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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
			userData.add(requestDto.getTransactionRefNumber() == null ? "" : requestDto.getTransactionRefNumber());
			userData.add(requestDto.getBankRefNumber() == null ? "" : requestDto.getBankRefNumber());

			Map<String, Object> resultData = controller.confirmTransaction(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while confirm Transaction");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in confirm-Transaction", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in confirm Transaction.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("transaction confirmed.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO uaepassPresentation(LuluUaePassRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		siteValidation.checkMandatorySelectbox("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.checkSpaceValueEntered("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.validatePhoneNo("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode(), 1, 3);

		siteValidation.checkMandatoryTxtbox("mobileNo", "mobileNo", requestDto.getMobileNumber());
		siteValidation.checkSpaceValueEntered("mobileNo", "mobileNo", requestDto.getMobileNumber());
		siteValidation.validatePhoneNo("mobileNo", "mobileNo", requestDto.getMobileNumber(), 7, 20);

		siteValidation.checkMandatoryTxtbox("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.checkSpaceValueEntered("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.validateEmailId("emailId", "label.common.emailId", requestDto.getEmail());

		// luluCustomerNumber
		siteValidation.checkMandatoryTxtbox("luluCustomerNumber", "luluCustomerNumber", requestDto.getLuluCustomerNumber());
		siteValidation.checkNumberValue("luluCustomerNumber", "luluCustomerNumber", requestDto.getLuluCustomerNumber());
		siteValidation.validateLength("luluCustomerNumber", "luluCustomerNumber", requestDto.getLuluCustomerNumber(), 1, 50);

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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
			String mobileNumber = (requestDto.getMobilePhoneCode() == null ? "" : requestDto.getMobilePhoneCode()) + (requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());
			if (!mobileNumber.startsWith("+")) {
				mobileNumber = "+" + mobileNumber;
			}
			userData.add(mobileNumber); // 3
			userData.add(requestDto.getLuluCustomerNumber() == null ? "" : requestDto.getLuluCustomerNumber());
			userData.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());

			Map<String, Object> resultData = controller.uaepassPresentation(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred getting response from UAEPass.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in lookup", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error occurred getting response from UAEPass.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("lookup successful.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO lookup(LuluLookupRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		siteValidation.checkMandatorySelectbox("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.checkSpaceValueEntered("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.validatePhoneNo("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode(), 1, 3);

		siteValidation.checkMandatoryTxtbox("mobileNumber", "mobileNumber", requestDto.getMobileNumber());
		siteValidation.checkSpaceValueEntered("mobileNumber", "mobileNumber", requestDto.getMobileNumber());
		siteValidation.validatePhoneNo("mobileNumber", "mobileNumber", requestDto.getMobileNumber(), 7, 20);

		siteValidation.checkMandatoryTxtbox("idCode", "idCode", requestDto.getIdCode());
		siteValidation.checkSpaceValueEntered("idCode", "idCode", requestDto.getIdCode());

		siteValidation.checkMandatoryTxtbox("id", "id", requestDto.getId());
		siteValidation.checkSpaceValueEntered("id", "id", requestDto.getId());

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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

			String mobileNumber = (requestDto.getMobilePhoneCode() == null ? "" : requestDto.getMobilePhoneCode()) + (requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());
			if (!mobileNumber.startsWith("+")) {
				mobileNumber = "+" + mobileNumber;
			}
			userData.add(mobileNumber);
			userData.add(requestDto.getIdCode() == null ? "" : requestDto.getIdCode());
			userData.add(requestDto.getId() == null ? "" : requestDto.getId());

			Map<String, Object> resultData = controller.lookup(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while lookup");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in lookup", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in lookup.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("lookup successful.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO checkAvailablity(LuluLookupRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		// Emirates ID
		siteValidation.checkMandatoryTxtbox("id", "id", requestDto.getId());
		siteValidation.checkSpaceValueEntered("id", "id", requestDto.getId());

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getId() == null ? "" : requestDto.getId());

			Map<String, Object> resultData = controller.checkAvailablity(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiStatus") || resultData.get("apiStatus") == null || ((String) resultData.get("apiStatus")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while checking availablity");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in lookup", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Not Available");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Available");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO enquireTransaction(LuluEnquireTransactionReqDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("transactionRefNumber", "transactionRefNumber", requestDto.getTransactionRefNumber());
		siteValidation.checkNumericValue("transactionRefNumber", "transactionRefNumber", requestDto.getTransactionRefNumber());
		siteValidation.validateLength("transactionRefNumber", "transactionRefNumber", requestDto.getTransactionRefNumber(), 10, 20); // max 16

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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
			userData.add(requestDto.getTransactionRefNumber() == null ? "" : requestDto.getTransactionRefNumber());

			Map<String, Object> resultData = controller.enquireTransaction(userData);

			if (resultData.isEmpty() || !resultData.containsKey("status") || resultData.get("status") == null || ((String) resultData.get("status")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error in enquire-transaction");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in enquire-transaction", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in enquire transaction.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Enquire Transaction Success.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public String getLuluCustomerNumber(RemitAPIRequestDTO requestDto) throws Throwable {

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

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());

			return controller.getLuluCustomerNumber(userData);

		} catch (Throwable t) {
			Logger.log("Error in getLuluCustomerNumber", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
			return null;
		}
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO requestEkyc(LuluRequestEkycDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		if (requestDto.getMobilePhoneCode() != null && !requestDto.getMobilePhoneCode().isEmpty()) {
			siteValidation.checkMandatorySelectbox("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
			siteValidation.checkSpaceValueEntered("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
			siteValidation.validatePhoneNo("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode(), 1, 3);
		}

		if (requestDto.getMobileNumber() != null && !requestDto.getMobileNumber().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("mobileNo", "mobileNo", requestDto.getMobileNumber());
			siteValidation.checkSpaceValueEntered("mobileNo", "mobileNo", requestDto.getMobileNumber());
			siteValidation.validatePhoneNo("mobileNo", "mobileNo", requestDto.getMobileNumber(), 7, 20);
		}

		siteValidation.checkMandatoryTxtbox("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.checkSpaceValueEntered("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.validateEmailId("emailId", "label.common.emailId", requestDto.getEmail());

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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
			String mobileNumber = (requestDto.getMobilePhoneCode() == null ? "" : requestDto.getMobilePhoneCode()) + (requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());
			if (!mobileNumber.startsWith("+")) {
				mobileNumber = "+" + mobileNumber;
			}
			userData.add(mobileNumber); // 3
			userData.add(requestDto.getEmail() == null ? "" : requestDto.getEmail()); // 4

			Map<String, Object> resultData = controller.requestEkyc(userData);

			Logger.log("userData : "+userData+" ::::: resultData : "+resultData, "LuluService.java", logFileName, null, Logger.INFO, requestDto.getGroupId());

			if (resultData.isEmpty() || !resultData.containsKey("ekyc_request_id") || resultData.get("ekyc_request_id") == null || ((String) resultData.get("ekyc_request_id")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred getting response from EKYC.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in requestEkyc", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		Logger.log("Before if check ", "LuluService.java", logFileName, null, Logger.INFO, requestDto.getGroupId());


		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error occurred getting response from EKYC.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("RequestEkyc successful.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO lookupV2(LuluLookupRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("idNumber", "idNumber", requestDto.getIdNumber());
		siteValidation.checkSpaceValueEntered("idNumber", "idNumber", requestDto.getIdNumber());
		siteValidation.validateLength("idNumber", "idNumber", requestDto.getIdNumber(), 1, 30);
		siteValidation.validateNumericOrAlphaNumeric("idNumber", "idNumber", requestDto.getIdNumber(), 1, 30);

		siteValidation.checkMandatoryTxtbox("idType", "idType", requestDto.getIdType());
		siteValidation.checkSpaceValueEntered("id", "idType", requestDto.getIdType());
		siteValidation.validateLength("idType", "idType", requestDto.getIdType(), 1, 3);
		siteValidation.validateNumericOrAlphaNumeric("idType", "idType", requestDto.getIdType(), 1, 3);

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

			LuluIntegrationController controller = new LuluIntegrationController();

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
			userData.add(requestDto.getIdNumber() == null ? "" : requestDto.getIdNumber());
			userData.add(requestDto.getIdType() == null ? "" : requestDto.getIdType());

			Map<String, Object> resultData = controller.lookupV2(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while lookup");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("errorCode") ? (String) resultData.get("errorCode") : null;

		} catch (Throwable t) {
			Logger.log("Error in lookup", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in lookup.");
			responseDTO.setStatus("F");
			
			EventHandler eh = new EventHandler();
			eh.setGroupId(requestDto.getGroupId());
			eh.setUserId(requestDto.getUserId());
			eh.setEventName("KYC_FAIL_SMS");					
			eh.raiseEvent();		

			eh.setEventName("KYC_FAIL_MAIL");
			eh.raiseEvent();
			
		} else {
			responseDTO.setMessage("lookup successful.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO onBoardingV2(LuluOnboardingRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());

		int minNameLen = 1, maxNameLen = 75;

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

		siteValidation.checkMandatoryTxtbox("salutation", "salutation", requestDto.getSalutation());
		siteValidation.validateNickName("salutation", "salutation", requestDto.getSalutation());
		siteValidation.validateLength("salutation", "salutation", requestDto.getSalutation(), 1, 4);
		siteValidation.checkSpaceValueEntered("salutation", "salutation", requestDto.getSalutation());

		siteValidation.checkMandatoryTxtbox("firstName", "label.common.firstName", requestDto.getFirstName());
		siteValidation.checkSpaceValueEntered("firstName", "label.common.firstName", requestDto.getFirstName());
		siteValidation.validateName("firstName", "label.common.firstName", requestDto.getFirstName());
		siteValidation.validateLength("firstName", "label.common.firstName", requestDto.getFirstName(), minNameLen, maxNameLen);

//		siteValidation.checkMandatoryTxtbox("middleName", "label.common.middleName", requestDto.getMiddleName());
//		siteValidation.validateName("middleName", "label.common.middleName", requestDto.getMiddleName());
//		siteValidation.checkSpaceValueEntered("middleName", "label.common.middleName", requestDto.getMiddleName());
//		siteValidation.validateLength("middleName", "label.common.middleName", requestDto.getMiddleName(), minNameLen, maxNameLen);

		siteValidation.checkMandatoryTxtbox("lastName", "label.common.lastName", requestDto.getLastName());
		siteValidation.checkSpaceValueEntered("lastName", "label.common.lastName", requestDto.getLastName());
		siteValidation.validateName("lastName", "label.common.lastName", requestDto.getLastName());
		siteValidation.validateLength("lastName", "label.common.lastName", requestDto.getLastName(), minNameLen, maxNameLen);

		siteValidation.checkMandatoryTxtbox("nationality", "nationality", requestDto.getNationality());
		siteValidation.checkSpaceValueEntered("nationality", "nationality", requestDto.getNationality());
		siteValidation.checkStringValue("nationality", "nationality", requestDto.getNationality());
		siteValidation.validateLength("nationality", "nationality", requestDto.getNationality(), 2, 2);

		siteValidation.checkMandatoryTxtbox("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth()); // 1953-01-01
		siteValidation.checkSpaceValueEntered("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth());

		if (null != requestDto.getDateOfBirth() && !requestDto.getDateOfBirth().isEmpty()) {
			siteValidation.validateLength("dateOfBirth", "dateOfBirth", requestDto.getDateOfBirth(), 8, 10);

			if (requestDto.getDateOfBirth().indexOf("-") > -1) {
				String temp[] = requestDto.getDateOfBirth().split("-", -1);
				if (temp.length > 2) {
					siteValidation.validateDOB("dateOfBirth", "dateOfBirth", "dateOfBirth", "label.common.dateOfBirth", "label.common.monthOfBirth", "label.common.yearOfBirth", temp[2], temp[1], temp[0]);
				} else {
					siteValidation.addErrorMessage("dateOfBirth", "constraint.AssertValid.violated", "context", "dateOfBirth", requestDto.getDateOfBirth());
				}
			} else {
				siteValidation.addErrorMessage("dateOfBirth", "constraint.AssertValid.violated", "context", "dateOfBirth", requestDto.getDateOfBirth());
			}
		}

		siteValidation.checkMandatoryTxtbox("countryOfBirth", "countryOfBirth", requestDto.getCountryOfBirth());
		siteValidation.checkSpaceValueEntered("countryOfBirth", "countryOfBirth", requestDto.getCountryOfBirth());
		siteValidation.checkStringValue("countryOfBirth", "countryOfBirth", requestDto.getCountryOfBirth());
		siteValidation.validateLength("countryOfBirth", "countryOfBirth", requestDto.getCountryOfBirth(), 2, 2);

		// if (requestDto.getVisaTypeCode() != null && !"".equals(requestDto.getVisaTypeCode())) {
		siteValidation.checkMandatoryTxtbox("visaTypeCode", "visaTypeCode", requestDto.getVisaTypeCode());
		siteValidation.checkNumberValue("visaTypeCode", "visaTypeCode", requestDto.getVisaTypeCode());
		siteValidation.validateLength("visaTypeCode", "visaTypeCode", requestDto.getVisaTypeCode(), 1, 3);
		// }

		siteValidation.checkSpaceValueEntered("gender", "label.common.gender", requestDto.getGender());
		siteValidation.checkStringValue("gender", "label.common.gender", requestDto.getGender());
		siteValidation.validateLength("gender", "label.common.gender", requestDto.getGender(), 1, 1);

		siteValidation.checkMandatorySelectbox("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.checkSpaceValueEntered("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode());
		siteValidation.validatePhoneNo("mobilePhoneCode", "mobilePhoneCode", requestDto.getMobilePhoneCode(), 1, 3);

		siteValidation.checkMandatoryTxtbox("mobileNo", "mobileNo", requestDto.getMobileNumber());
		siteValidation.checkSpaceValueEntered("mobileNo", "mobileNo", requestDto.getMobileNumber());
		siteValidation.validatePhoneNo("mobileNo", "mobileNo", requestDto.getMobileNumber(), 7, 20);

		siteValidation.checkMandatoryTxtbox("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.checkSpaceValueEntered("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.validateEmailId("emailId", "label.common.emailId", requestDto.getEmail());

		/*if (requestDto.getProfessionCode() != null && !"".equals(requestDto.getProfessionCode())) {
			siteValidation.checkMandatoryTxtbox("professionCode", "professionCode", requestDto.getProfessionCode());
			siteValidation.checkNumberValue("professionCode", "professionCode", requestDto.getProfessionCode());
			siteValidation.validateLength("professionCode", "professionCode", requestDto.getProfessionCode(), 1, 4);
		}*/

		siteValidation.checkMandatorySelectbox("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.validateLength("countryCode", "countryCode", requestDto.getCountryCode(), 2, 2);

		siteValidation.checkMandatorySelectbox("countryOfResidence", "countryOfResidence", requestDto.getCountryOfResidence());
		siteValidation.checkSpaceValueEntered("countryOfResidence", "countryOfResidence", requestDto.getCountryOfResidence());
		siteValidation.checkStringValue("countryOfResidence", "countryOfResidence", requestDto.getCountryOfResidence());
		siteValidation.validateLength("countryOfResidence", "countryOfResidence", requestDto.getCountryOfResidence(), 2, 2);

		// Emirates id
		siteValidation.checkMandatoryTxtbox("id", "id", requestDto.getId());
		siteValidation.checkNumberValue("id", "id", requestDto.getId());
		siteValidation.validateLength("id", "id", requestDto.getId(), 10, 15);

		siteValidation.checkMandatoryTxtbox("issued_counissuedCountryCodetry_code", "issuedCountryCode", requestDto.getIssuedCountryCode());
		siteValidation.checkSpaceValueEntered("issuedCountryCode", "issuedCountryCode", requestDto.getIssuedCountryCode());
		siteValidation.checkStringValue("issuedCountryCode", "issuedCountryCode", requestDto.getIssuedCountryCode());
		siteValidation.validateLength("issuedCountryCode", "issuedCountryCode", requestDto.getIssuedCountryCode(), 2, 2);

		if (requestDto.getAnnualIncomeRangeId() != null && !"".equals(requestDto.getAnnualIncomeRangeId())) {
			siteValidation.checkMandatoryTxtbox("annualIncomeRangeId", "annualIncomeRangeId", requestDto.getAnnualIncomeRangeId());
			siteValidation.checkNumberValue("annualIncomeRangeId", "annualIncomeRangeId", requestDto.getAnnualIncomeRangeId());
			siteValidation.validateLength("annualIncomeRangeId", "annualIncomeRangeId", requestDto.getAnnualIncomeRangeId(), 1, 10);
		}

		if (requestDto.getEmployerName() != null && !"".equals(requestDto.getEmployerName())) {
			siteValidation.checkMandatoryTxtbox("employerName", "employerName", requestDto.getEmployerName());
			siteValidation.validateMessage("employerName", "employerName", requestDto.getEmployerName());
			siteValidation.validateLength("employerName", "employerName", requestDto.getEmployerName(), 2, 150);
			siteValidation.checkSpaceValueEntered("employerName", "employerName", requestDto.getEmployerName());
		}

		if (requestDto.getIncomeType() != null && !"".equals(requestDto.getIncomeType())) {
			siteValidation.checkMandatoryTxtbox("incomeType", "incomeType", requestDto.getIncomeType());
			siteValidation.checkNumberValue("incomeType", "incomeType", requestDto.getIncomeType());
			siteValidation.validateLength("incomeType", "incomeType", requestDto.getIncomeType(), 1, 10);
		}

		if (requestDto.getTxVolMonth() != null && !"".equals(requestDto.getTxVolMonth())) {
			siteValidation.checkMandatoryTxtbox("txVolMonth", "txVolMonth", requestDto.getTxVolMonth());
			siteValidation.checkNumberValue("txVolMonth", "txVolMonth", requestDto.getTxVolMonth());
			// siteValidation.validateLength("txVolMonth", "txVolMonth", requestDto.getTxVolMonth(), 1, 10);
		}

		if (requestDto.getTxnCountMonth() != null && !"".equals(requestDto.getTxnCountMonth())) {
			siteValidation.checkMandatoryTxtbox("txnCountMonth", "txnCountMonth", requestDto.getTxnCountMonth());
			siteValidation.checkNumberValue("txnCountMonth", "txnCountMonth", requestDto.getTxnCountMonth());
			// siteValidation.validateLength("txnCountMonth", "txnCountMonth", requestDto.getTxnCountMonth(), 1, 10);
		}

		// addressType - PERMANENT
		if (null != requestDto.getAddressType() && !"".equals(requestDto.getAddressType())) {
			siteValidation.checkStringValue("addressType", "addressType", requestDto.getAddressType());
			siteValidation.validateLength("addressType", "addressType", requestDto.getAddressType(), 1, 50);
			siteValidation.checkSpaceValueEntered("addressType", "addressType", requestDto.getAddressType());
		}

		// line 3
		siteValidation.validateAddress("buildingNumber", "buildingNumber", requestDto.getBuildingNumber());
		siteValidation.validateLength("buildingNumber", "buildingNumber", requestDto.getBuildingNumber(), 1, 500);
		siteValidation.checkSpaceValueEntered("buildingNumber", "buildingNumber", requestDto.getBuildingNumber());

		// line 2
		siteValidation.validateAddress("streetName", "streetName", requestDto.getStreetName());
		siteValidation.checkSpaceValueEntered("streetName", "streetName", requestDto.getStreetName());
		siteValidation.validateLength("streetName", "streetName", requestDto.getStreetName(), 1, 900);

		// line 1
		siteValidation.validateAddress("addressLine", "addressLine", requestDto.getAddressLine());
		siteValidation.validateLength("addressLine", "addressLine", requestDto.getAddressLine(), 1, 900);
		siteValidation.checkSpaceValueEntered("addressLine", "addressLine", requestDto.getAddressLine());

		// address country
		siteValidation.checkMandatoryTxtbox("addressCountryCode", "addressCountryCode", requestDto.getAddressCountryCode());
		siteValidation.checkStringValue("addressCountryCode", "addressCountryCode", requestDto.getAddressCountryCode());
		siteValidation.validateLength("addressCountryCode", "addressCountryCode", requestDto.getAddressCountryCode(), 2, 2);
		siteValidation.checkSpaceValueEntered("addressCountryCode", "addressCountryCode", requestDto.getAddressCountryCode());

		// if (null != requestDto.getCountrySubdivision() && !"".equals(requestDto.getCountrySubdivision())) { // state
		siteValidation.validateCityState("countrySubdivision", "countrySubdivision", requestDto.getCountrySubdivision());
		siteValidation.validateLength("countrySubdivision", "countrySubdivision", requestDto.getCountrySubdivision(), 1, 60);
		siteValidation.checkSpaceValueEntered("countrySubdivision", "countrySubdivision", requestDto.getCountrySubdivision());
		// }

		siteValidation.validateCityState("townName", "townName", requestDto.getTownName());
		siteValidation.validateLength("townName", "townName", requestDto.getTownName(), 1, 60);
		siteValidation.checkSpaceValueEntered("townName", "townName", requestDto.getTownName());

		siteValidation.checkMandatoryTxtbox("postCode", "postCode", requestDto.getPostCode());
		siteValidation.checkSpaceValueEntered("postCode", "postCode", requestDto.getPostCode());
		siteValidation.validateCountryZipCode("postCode", "postCode", requestDto.getAddressCountryCode(), requestDto.getPostCode());

		// addressType - PRESENT
		if (null != requestDto.getAddressType2() && !"".equals(requestDto.getAddressType2())) {
			siteValidation.checkStringValue("addressType2", "addressType2", requestDto.getAddressType2());
			siteValidation.validateLength("addressType2", "addressType2", requestDto.getAddressType2(), 1, 50);
			siteValidation.checkSpaceValueEntered("addressType2", "addressType2", requestDto.getAddressType2());
		}

		// line 3
		if (null != requestDto.getBuildingNumber2() && !"".equals(requestDto.getBuildingNumber2())) {
			siteValidation.validateAddress("buildingNumber2", "buildingNumber2", requestDto.getBuildingNumber2());
			siteValidation.validateLength("buildingNumber2", "buildingNumber2", requestDto.getBuildingNumber2(), 1, 500);
			siteValidation.checkSpaceValueEntered("buildingNumber2", "buildingNumber2", requestDto.getBuildingNumber2());
		}

		// line 2
		if (null != requestDto.getStreetName2() && !"".equals(requestDto.getStreetName2())) {
			siteValidation.validateAddress("streetName2", "streetName2", requestDto.getStreetName2());
			siteValidation.checkSpaceValueEntered("streetName2", "streetName2", requestDto.getStreetName2());
			siteValidation.validateLength("streetName2", "streetName2", requestDto.getStreetName2(), 1, 900);
		}

		// line 1
		if (null != requestDto.getAddressLine2() && !"".equals(requestDto.getAddressLine2())) {
			siteValidation.validateAddress("addressLine2", "addressLine2", requestDto.getAddressLine2());
			siteValidation.validateLength("addressLine2", "addressLine2", requestDto.getAddressLine2(), 1, 900);
			siteValidation.checkSpaceValueEntered("addressLine2", "addressLine2", requestDto.getAddressLine2());
		}

		// address country
		if (null != requestDto.getAddressCountryCode2() && !"".equals(requestDto.getAddressCountryCode2())) {
			siteValidation.checkMandatoryTxtbox("addressCountryCode2", "addressCountryCode2", requestDto.getAddressCountryCode2());
			siteValidation.checkStringValue("addressCountryCode2", "addressCountryCode2", requestDto.getAddressCountryCode2());
			siteValidation.validateLength("addressCountryCode2", "addressCountryCode2", requestDto.getAddressCountryCode2(), 2, 2);
			siteValidation.checkSpaceValueEntered("addressCountryCode2", "addressCountryCode2", requestDto.getAddressCountryCode2());
		}

		if (null != requestDto.getCountrySubdivision2() && !"".equals(requestDto.getCountrySubdivision2())) { // state
			siteValidation.validateCityState("countrySubdivision2", "countrySubdivision2", requestDto.getCountrySubdivision2());
			siteValidation.validateLength("countrySubdivision2", "countrySubdivision2", requestDto.getCountrySubdivision2(), 1, 60);
			siteValidation.checkSpaceValueEntered("countrySubdivision2", "countrySubdivision2", requestDto.getCountrySubdivision2());
		}

		if (null != requestDto.getTownName2() && !"".equals(requestDto.getTownName2())) {
			siteValidation.validateCityState("townName2", "townName2", requestDto.getTownName2());
			siteValidation.validateLength("townName2", "townName2", requestDto.getTownName2(), 1, 60);
			siteValidation.checkSpaceValueEntered("townName2", "townName2", requestDto.getTownName2());
		}

		if (null != requestDto.getPostCode2() && !"".equals(requestDto.getPostCode2())) {
			siteValidation.checkMandatoryTxtbox("postCode2", "postCode2", requestDto.getPostCode2());
			siteValidation.checkSpaceValueEntered("postCode2", "postCode2", requestDto.getPostCode2());
			siteValidation.validateCountryZipCode("postCode2", "postCode2", requestDto.getAddressCountryCode2(), requestDto.getPostCode2());
		}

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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
			userData.add(requestDto.getGroupId()); // 0
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // 1
			userData.add(requestDto.getAccessToken() == null ? "" : requestDto.getAccessToken()); // 2

			userData.add(requestDto.getSalutation() == null ? "" : requestDto.getSalutation()); // 3
			userData.add(requestDto.getFirstName() == null ? "" : requestDto.getFirstName()); // 4
			userData.add(requestDto.getMiddleName() == null ? "NULL" : requestDto.getMiddleName()); // 5
			userData.add(requestDto.getLastName() == null ? "" : requestDto.getLastName());
			userData.add(requestDto.getNationality() == null ? "" : requestDto.getNationality());
			userData.add(requestDto.getDateOfBirth() == null ? "" : requestDto.getDateOfBirth());
			userData.add(requestDto.getCountryOfBirth() == null ? "" : requestDto.getCountryOfBirth());
			userData.add(requestDto.getVisaTypeCode() == null ? "" : requestDto.getVisaTypeCode());
			userData.add(requestDto.getGender() == null ? "" : requestDto.getGender());
			String mobileNumber = (requestDto.getMobilePhoneCode() == null ? "" : requestDto.getMobilePhoneCode()) + (requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());
			if (!mobileNumber.startsWith("+")) {
				mobileNumber = "+" + mobileNumber;
			}
			userData.add(mobileNumber); // 12
			userData.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());
			userData.add(requestDto.getProfessionCode() == null ? "" : requestDto.getProfessionCode());
			userData.add(requestDto.getCountryCode() == null ? "" : requestDto.getCountryCode()); // 15
			userData.add(requestDto.getCountryOfResidence() == null ? "" : requestDto.getCountryOfResidence());
			userData.add(requestDto.getIdCode() == null ? "" : requestDto.getIdCode()); // id_code
			userData.add(requestDto.getId() == null ? "" : requestDto.getId());// id
			userData.add(requestDto.getIssuedCountryCode() == null ? "" : requestDto.getIssuedCountryCode());
			// for first address type
			userData.add(requestDto.getAddressType() == null ? "" : requestDto.getAddressType()); // 20
			userData.add(requestDto.getBuildingNumber() == null ? "" : requestDto.getBuildingNumber());
			userData.add(requestDto.getStreetName() == null ? "" : requestDto.getStreetName());
			userData.add(requestDto.getAddressLine() == null ? "" : requestDto.getAddressLine());
			userData.add(requestDto.getAddressCountryCode() == null ? "" : requestDto.getAddressCountryCode());
			userData.add(requestDto.getCountrySubdivision() == null ? "" : requestDto.getCountrySubdivision()); // 25
			userData.add(requestDto.getTownName() == null ? "" : requestDto.getTownName());
			userData.add(requestDto.getPostCode() == null ? "" : requestDto.getPostCode());
			// for second address type
			userData.add(requestDto.getAddressType2() == null ? "" : requestDto.getAddressType2());
			userData.add(requestDto.getBuildingNumber2() == null ? "" : requestDto.getBuildingNumber2());
			userData.add(requestDto.getStreetName2() == null ? "" : requestDto.getStreetName2()); // 30
			userData.add(requestDto.getAddressLine2() == null ? "" : requestDto.getAddressLine2());
			userData.add(requestDto.getAddressCountryCode2() == null ? "" : requestDto.getAddressCountryCode2());
			userData.add(requestDto.getCountrySubdivision2() == null ? "" : requestDto.getCountrySubdivision2());
			userData.add(requestDto.getTownName2() == null ? "" : requestDto.getTownName2());
			userData.add(requestDto.getPostCode2() == null ? "" : requestDto.getPostCode2()); // 35

			userData.add(requestDto.getAnnualIncomeRangeId() == null ? "" : requestDto.getAnnualIncomeRangeId());
			userData.add(requestDto.getEmployerName() == null ? "" : requestDto.getEmployerName());
			userData.add(requestDto.getIncomeType() == null ? "" : requestDto.getIncomeType());
			userData.add(requestDto.getTxVolMonth() == null ? "" : requestDto.getTxVolMonth());
			userData.add(requestDto.getTxnCountMonth() == null ? "" : requestDto.getTxnCountMonth()); // 40
			
			userData.add(requestDto.getOccupationId() == null ? "" : requestDto.getOccupationId()); // 41

			Logger.log("OccupationId :"+requestDto.getOccupationId(), "LuluService.java", logFileName, null, Logger.INFO, requestDto.getGroupId());
			Logger.log("userData :"+userData, "LuluService.java", logFileName, null, Logger.INFO, requestDto.getGroupId());

			Map<String, Object> resultData = controller.onBoardingV2(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while scanning individual");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in scanIndividual", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in scanning individual.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Individual scaning successfully done.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO luluRegFailNotification(LuluLookupRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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
			
			
			EventHandler eh = new EventHandler(); 
			eh.setGroupId(requestDto.getGroupId()); 
			eh.setUserId(requestDto.getUserId()); 
			eh.setEventName("KYC_FAIL_SMS"); 
			eh.raiseEvent(); 
			eh.setEventName("KYC_FAIL_MAIL"); 
			eh.raiseEvent();

			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in requestEkyc", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		Logger.log("Before if check ", "LuluService.java", logFileName, null, Logger.INFO, requestDto.getGroupId());


		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error occurred in sending notification.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Notification sent successfully.");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public LuluResponseDTO getLuluAPIDetails(LuluEnquireTransactionReqDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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
		String message = null, errorCode = null;

		try {

			LuluIntegrationController controller = new LuluIntegrationController();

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
			userData.add(requestDto.getGroupId()); //0
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); //1
			userData.add(requestDto.getAccessToken() == null ? "" : requestDto.getAccessToken()); //2
			userData.add(requestDto.getTransactionRefNumber() == null ? "" : requestDto.getTransactionRefNumber());

			Map<String, Object> resultData = controller.getLuluAPIDetails(userData);
			
			Logger.log("Error in getLuluAPIDetails userData :"+userData+" :: resultData :"+resultData, "LuluService.java", logFileName, null, Logger.INFO, requestDto.getGroupId());

			if (resultData.isEmpty() || !resultData.containsKey("apiStatus") || resultData.get("apiStatus") == null || ((String) resultData.get("apiStatus")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error in getLuluAPIDetails");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = resultData.containsKey("apiStatus") ? (String) resultData.get("apiStatus") : "F";
			message = resultData.containsKey("message") ? (String) resultData.get("message") : null;
			errorCode = resultData.containsKey("error_code") ? (String) resultData.get("error_code") : null;

		} catch (Throwable t) {
			Logger.log("Error in getLuluAPIDetails", "LuluService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode(errorCode != null ? errorCode : "9012");
			responseDTO.setErrorMessage(message != null ? message : "Error in getLuluAPIDetails.");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Success");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}
}

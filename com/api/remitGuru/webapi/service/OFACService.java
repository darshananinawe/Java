package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.OFACIntegrationsController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.OFACResponseDTO;
import com.api.remitGuru.webapi.entity.OFACScreenClientRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class OFACService {

	private static final String logFileName = "OFACIntegration";

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public OFACResponseDTO screenClient(OFACScreenClientRequestDTO requestDto) throws Throwable {

		OFACResponseDTO responseDTO = new OFACResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("name", "name", requestDto.getName());
		siteValidation.checkSpaceValueEntered("name", "name", requestDto.getName());
		siteValidation.validateName("name", "name", requestDto.getName());
		siteValidation.validateLength("name", "name", requestDto.getName(), 1, 150);

		if (requestDto.getAddress1() != null && !requestDto.getAddress1().isEmpty()) {
			siteValidation.validateAddress("address1", "address1", requestDto.getAddress1());
			siteValidation.checkSpaceValueEntered("address1", "address1", requestDto.getAddress1());
			siteValidation.validateLength("address1", "address1", requestDto.getAddress1(), 1, 120);
		}

		if (requestDto.getPhoneNumber() != null && !requestDto.getPhoneNumber().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("phoneNumber", "phoneNumber", requestDto.getPhoneNumber());
			siteValidation.checkSpaceValueEntered("phoneNumber", "phoneNumber", requestDto.getPhoneNumber());
			siteValidation.validateLength("phoneNumber", "phoneNumber", requestDto.getPhoneNumber(), 1, 50);
		}

		if (null != requestDto.getDob() && !requestDto.getDob().isEmpty()) {
			siteValidation.checkMandatoryTxtbox("dob", "dob", requestDto.getDob());
			siteValidation.checkSpaceValueEntered("dob", "dob", requestDto.getDob());
			siteValidation.validateLength("dob", "dob", requestDto.getDob(), 8, 10);
			if (requestDto.getDob().indexOf("-") > -1) {
				String temp[] = requestDto.getDob().split("-", -1);
				if (temp.length > 2) {
					siteValidation.validateDOB("dob", "dob", "dob", "label.common.dateOfBirth", "label.common.monthOfBirth", "label.common.yearOfBirth", temp[2], temp[1], temp[0]);
				} else {
					siteValidation.addErrorMessage("dob", "constraint.AssertValid.violated", "context", "dob", requestDto.getDob());
				}
			} else {
				siteValidation.addErrorMessage("dob", "constraint.AssertValid.violated", "context", "dob", requestDto.getDob());
			}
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
			OFACIntegrationsController controller = new OFACIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId()); // 0
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // 1
			userData.add(requestDto.getApiKey() == null ? "" : requestDto.getApiKey());
			userData.add(requestDto.getIncludeAlias() == null ? "" : requestDto.getIncludeAlias());
			userData.add(requestDto.getInformalName() == null ? "" : requestDto.getInformalName());
			userData.add(requestDto.getMinScore() == null ? "" : requestDto.getMinScore()); // 5
			userData.add(requestDto.getFormat() == null ? "" : requestDto.getFormat());
			userData.add(requestDto.getSource() == null ? "" : requestDto.getSource());
			userData.add(requestDto.getType() == null ? "" : requestDto.getType());
			userData.add(requestDto.getName() == null ? "" : requestDto.getName()); // 9
			userData.add(requestDto.getDob() == null ? "" : requestDto.getDob()); // 10
			userData.add(requestDto.getCitizenship() == null ? "" : requestDto.getCitizenship());
			userData.add(requestDto.getPhoneNumber() == null ? "" : requestDto.getPhoneNumber());
			userData.add(requestDto.getAddress1() == null ? "" : requestDto.getAddress1());
			userData.add(requestDto.getAddress2() == null ? "" : requestDto.getAddress2());
			userData.add(requestDto.getAddress3() == null ? "" : requestDto.getAddress3()); // 15
			userData.add(requestDto.getAddress4() == null ? "" : requestDto.getAddress4());
			userData.add(requestDto.getCity() == null ? "" : requestDto.getCity());
			userData.add(requestDto.getStateOrProvince() == null ? "" : requestDto.getStateOrProvince());
			userData.add(requestDto.getPostalCode() == null ? "" : requestDto.getPostalCode());
			userData.add(requestDto.getCountry() == null ? "" : requestDto.getCountry());// 20
			userData.add(requestDto.getPassportNumber() == null ? "" : requestDto.getPassportNumber());
			userData.add(requestDto.getPassportCountry() == null ? "" : requestDto.getPassportCountry());
			userData.add(requestDto.getLicenseNumber() == null ? "" : requestDto.getLicenseNumber());
			userData.add(requestDto.getLicenseCountry() == null ? "" : requestDto.getLicenseCountry());
			userData.add(requestDto.getGender() == null ? "" : requestDto.getGender());// 25
			userData.add(requestDto.getSsn() == null ? "" : requestDto.getSsn());
			userData.add(requestDto.getTaxId() == null ? "" : requestDto.getTaxId());
			userData.add(requestDto.getDigitalCurrencyAddress() == null ? "" : requestDto.getDigitalCurrencyAddress());
			userData.add(requestDto.getIdSource() == null ? "" : requestDto.getIdSource());
			userData.add(requestDto.getSourceId() == null ? "" : requestDto.getSourceId());// 30
			userData.add(requestDto.getIdType() == null ? "" : requestDto.getIdType());
			userData.add(requestDto.getIdNumber() == null ? "" : requestDto.getIdNumber());
			userData.add(requestDto.getIdCountry() == null ? "" : requestDto.getIdCountry());
			userData.add(requestDto.getIdIssueDate() == null ? "" : requestDto.getIdIssueDate());
			userData.add(requestDto.getIdExpirationDate() == null ? "" : requestDto.getIdExpirationDate());// 35
			userData.add(requestDto.getIdDetailsString() == null ? "" : requestDto.getIdDetailsString()); // 36

			Map<String, Object> resultData = controller.screenClient(userData);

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
			Logger.log("Error in getPayoutAgents", "OFACService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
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

}

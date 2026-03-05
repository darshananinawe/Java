package com.api.remitGuru.webapi.service;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.FraudCheckIntegrationsController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.FraudCheckResponseDTO;
import com.api.remitGuru.webapi.entity.FraudCheckTxnCheckRequestDTO;
import com.api.remitGuru.webapi.entity.FraudCheckTxnUpdtRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class FraudCheckService {

	private final String logFileName = "FraudCheckIntegration";

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public FraudCheckResponseDTO transactionCheck(FraudCheckTxnCheckRequestDTO requestDto) throws Throwable {

		FraudCheckResponseDTO responseDTO = new FraudCheckResponseDTO();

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

		siteValidation.validateAddress("address1", "address1", requestDto.getAddress1());
		siteValidation.validateLength("address1", "address1", requestDto.getAddress1(), 1, 900);
		siteValidation.checkSpaceValueEntered("address1", "address1", requestDto.getAddress1());

		siteValidation.validateAddress("address2", "address2", requestDto.getAddress2());
		siteValidation.checkSpaceValueEntered("address2", "address2", requestDto.getAddress2());
		siteValidation.validateLength("address2", "address2", requestDto.getAddress2(), 1, 500);

		siteValidation.validateCityState("city", "label.common.city", requestDto.getCity());
		siteValidation.validateLength("city", "label.common.city", requestDto.getCity(), 2, 60);
		siteValidation.checkSpaceValueEntered("city", "label.common.city", requestDto.getCity());

		siteValidation.validateCityState("country", "label.common.country", requestDto.getCountry());
		siteValidation.validateLength("country", "label.common.country", requestDto.getCountry(), 1, 5);
		siteValidation.checkSpaceValueEntered("country", "label.common.country", requestDto.getCountry());

		siteValidation.checkMandatoryTxtbox("zipCode", "zipCode", requestDto.getPostal_code());
		siteValidation.checkSpaceValueEntered("zipCode", "zipCode", requestDto.getPostal_code());

		siteValidation.checkMandatoryTxtbox("region", "label.common.region", requestDto.getRegion());
		siteValidation.checkSpaceValueEntered("region", "label.common.region", requestDto.getRegion());
		siteValidation.validateName("region", "label.common.region", requestDto.getRegion());
		siteValidation.validateLength("region", "label.common.region", requestDto.getRegion(), 2, 5);

		siteValidation.checkMandatoryTxtbox("firstName", "label.common.firstName", requestDto.getFirst_name());
		siteValidation.checkSpaceValueEntered("firstName", "label.common.firstName", requestDto.getFirst_name());
		siteValidation.validateName("firstName", "label.common.firstName", requestDto.getFirst_name());
		siteValidation.validateLength("firstName", "label.common.firstName", requestDto.getFirst_name(), 2, 150);

		siteValidation.checkMandatoryTxtbox("lastName", "label.common.lastName", requestDto.getLast_name());
		siteValidation.checkSpaceValueEntered("lastName", "label.common.lastName", requestDto.getLast_name());
		siteValidation.validateName("lastName", "label.common.lastName", requestDto.getLast_name());
		siteValidation.validateLength("lastName", "label.common.lastName", requestDto.getLast_name(), 2, 150);

		siteValidation.checkMandatoryTxtbox("mobileNo", "mobileNo", requestDto.getPhone());
		siteValidation.checkSpaceValueEntered("mobileNo", "mobileNo", requestDto.getPhone());

		siteValidation.checkMandatoryTxtbox("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.checkSpaceValueEntered("emailId", "label.common.emailId", requestDto.getEmail());
		siteValidation.validateEmailId("emailId", "label.common.emailId", requestDto.getEmail());

		if (requestDto.getCompany() != null && !"".equals(requestDto.getCompany())) {
			siteValidation.checkMandatoryTxtbox("companyName", "companyName", requestDto.getCompany());
			siteValidation.validateMessage("companyName", "companyName", requestDto.getCompany());
			siteValidation.validateLength("companyName", "companyName", requestDto.getCompany(), 2, 30);
			siteValidation.checkSpaceValueEntered("companyName", "companyName", requestDto.getCompany());
		}

		siteValidation.checkMandatoryTxtbox("order_id", "label.common.order_id", requestDto.getOrder_id());
		siteValidation.checkSpaceValueEntered("order_id", "label.common.order_id", requestDto.getOrder_id());
		siteValidation.validateMessage("order_id", "label.common.order_id", requestDto.getOrder_id());

		siteValidation.checkMandatoryTxtbox("order_total", "order_total", requestDto.getOrder_total());
		siteValidation.checkNumericValueUserMsg("order_total", "order_total", requestDto.getOrder_total());
		siteValidation.checkIsPositive("order_total", "order_total", requestDto.getOrder_total());
		siteValidation.checkSpaceValueEntered("order_total", "order_total", requestDto.getOrder_total());
		siteValidation.validateLength("order_total", "order_total", requestDto.getOrder_total(), 1, 9);

		siteValidation.checkMandatoryTxtbox("order_currency", "label.common.order_currency", requestDto.getOrder_currency());
		siteValidation.checkSpaceValueEntered("order_currency", "label.common.order_currency", requestDto.getOrder_currency());
		siteValidation.validateName("order_currency", "label.common.admin.order_currency", requestDto.getOrder_currency());
		siteValidation.validateLength("order_currency", "label.common.admin.order_currency", requestDto.getOrder_currency(), 3, 3);

		if (requestDto.getActual_amt() != null && !"".equals(requestDto.getActual_amt())) {
			siteValidation.checkMandatoryTxtbox("actual_amt", "actual_amt", requestDto.getActual_amt());
			siteValidation.checkNumericValueUserMsg("actual_amt", "actual_amt", requestDto.getActual_amt());
			siteValidation.checkIsPositive("actual_amt", "actual_amt", requestDto.getActual_amt());
			siteValidation.checkSpaceValueEntered("actual_amt", "actual_amt", requestDto.getActual_amt());
			siteValidation.validateLength("actual_amt", "actual_amt", requestDto.getActual_amt(), 1, 9);
		}

		if (requestDto.getActual_ccy() != null && !"".equals(requestDto.getActual_ccy())) {
			siteValidation.checkMandatoryTxtbox("actual_ccy", "label.common.actual_ccy", requestDto.getActual_ccy());
			siteValidation.checkSpaceValueEntered("actual_ccy", "label.common.actual_ccy", requestDto.getActual_ccy());
			siteValidation.validateName("actual_ccy", "label.common.admin.actual_ccy", requestDto.getActual_ccy());
			siteValidation.validateLength("actual_ccy", "label.common.admin.actual_ccy", requestDto.getActual_ccy(), 3, 3);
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

		try {
			FraudCheckIntegrationsController controller = new FraudCheckIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			// customer
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // 1
			userData.add(requestDto.getAddress1() == null ? "" : requestDto.getAddress1()); // 2
			userData.add(requestDto.getAddress2() == null ? "" : requestDto.getAddress2()); // 3
			userData.add(requestDto.getCity() == null ? "" : requestDto.getCity()); // 4
			userData.add(requestDto.getCompany() == null ? "" : requestDto.getCompany()); // 5
			userData.add(requestDto.getCountry() == null ? "" : requestDto.getCountry()); // 6
			userData.add(requestDto.getEmail() == null ? "" : requestDto.getEmail()); // 7
			userData.add(requestDto.getFirst_name() == null ? "" : requestDto.getFirst_name()); // 8
			userData.add(requestDto.getLast_name() == null ? "" : requestDto.getLast_name()); // 9
			userData.add(requestDto.getPhone() == null ? "" : requestDto.getPhone()); // 10
			userData.add(requestDto.getPostal_code() == null ? "" : requestDto.getPostal_code()); // 11
			userData.add(requestDto.getRegion() == null ? "" : requestDto.getRegion()); // 12
			// payment
			userData.add(requestDto.getActual_amt() == null ? "" : requestDto.getActual_amt()); // 13
			userData.add(requestDto.getActual_ccy() == null ? "" : requestDto.getActual_ccy()); // 14
			userData.add(requestDto.getMethod() == null ? "" : requestDto.getMethod()); // 15
			userData.add(requestDto.getPayment_status() == null ? "" : requestDto.getPayment_status()); // 16
			// transaction
			userData.add(requestDto.getOrder_id() == null ? "" : requestDto.getOrder_id()); // 17
			userData.add(requestDto.getOrder_total() == null ? "" : requestDto.getOrder_total()); // 18
			userData.add(requestDto.getOrder_currency() == null ? "" : requestDto.getOrder_currency()); // 19
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // 20
			userData.add(requestDto.getSession_id() == null ? "" : requestDto.getSession_id()); // 21
			// device
			userData.add(requestDto.getIpAddress() == null ? "" : requestDto.getIpAddress()); // 22
			// account
			userData.add(requestDto.getAccount_id() == null ? "" : requestDto.getAccount_id()); // 23
			userData.add(requestDto.getIs_fraud() == null ? "" : requestDto.getIs_fraud()); // 24

			Map<String, Object> resultData = controller.transactionCheck(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting rate details.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in getRateDetails", "FraudCheckService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in while getting rate details.");
			responseDTO.setStatus(status);
		} else {
			responseDTO.setMessage("Rate details fetched successfully.");
			responseDTO.setStatus(status);
		}

		return responseDTO;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public FraudCheckResponseDTO transactionUpdate(FraudCheckTxnUpdtRequestDTO requestDto) throws Throwable {

		FraudCheckResponseDTO responseDTO = new FraudCheckResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("order_id", "order_id", requestDto.getOrder_id());
		siteValidation.checkSpaceValueEntered("order_id", "order_id", requestDto.getOrder_id());
		siteValidation.validateLength("order_id", "label.common.admin.order_id", requestDto.getOrder_id(), 1, 100);

		siteValidation.checkMandatoryTxtbox("event", "event", requestDto.getEvent());
		siteValidation.checkSpaceValueEntered("event", "event", requestDto.getEvent());
		siteValidation.validateLength("event", "label.common.admin.event", requestDto.getEvent(), 1, 50);

		siteValidation.checkMandatoryTxtbox("is_fraud", "is_fraud", requestDto.getIs_fraud());
		siteValidation.checkSpaceValueEntered("is_fraud", "is_fraud", requestDto.getIs_fraud());

		siteValidation.checkMandatoryTxtbox("is_locked", "is_locked", requestDto.getIs_locked());
		siteValidation.checkSpaceValueEntered("is_locked", "is_locked", requestDto.getIs_locked());

		siteValidation.checkMandatoryTxtbox("order_total", "order_total", requestDto.getOrder_total());
		siteValidation.checkSpaceValueEntered("order_total", "order_total", requestDto.getOrder_total());
		siteValidation.validateLength("order_total", "label.common.admin.order_total", requestDto.getOrder_total(), 1, 50);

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
			FraudCheckIntegrationsController controller = new FraudCheckIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId()); // 0
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // 1
			userData.add(requestDto.getOrder_id() == null ? "" : requestDto.getOrder_id()); // 2
			userData.add(requestDto.getEvent() == null ? "" : requestDto.getEvent()); // 3
			userData.add(requestDto.getIs_fraud() == null ? "" : requestDto.getIs_fraud()); // 4
			userData.add(requestDto.getIs_locked() == null ? "" : requestDto.getIs_locked()); // 5
			userData.add(requestDto.getOrder_total() == null ? "" : requestDto.getOrder_total()); // 6
			userData.add(ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT)); // 7 | "updated_on": "2022-02-04T04:15:22Z",
			userData.add(requestDto.getStatus() == null ? "" : requestDto.getStatus()); // 8
			userData.add(requestDto.getFraud_type() == null ? "" : requestDto.getFraud_type()); // 9
			userData.add(requestDto.getNote() == null ? "" : requestDto.getNote()); // 10
			userData.add(requestDto.getAccount_is_active() == null ? "" : requestDto.getAccount_is_active());// 11
			userData.add(requestDto.getAccount_is_fraud() == null ? "" : requestDto.getAccount_is_fraud());// 12
			userData.add(requestDto.getAgent_code()==null ? "" : requestDto.getAgent_code());//13
 			userData.add(requestDto.getSendCountry() == null ? "" : requestDto.getSendCountry() );//14
			
			Map<String, Object> resultData = controller.transactionUpdate(userData);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting rate details.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in getRateDetails", "FraudCheckService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in while getting rate details.");
			responseDTO.setStatus(status);
		} else {
			responseDTO.setMessage("Rate details fetched successfully.");
			responseDTO.setStatus(status);
		}

		return responseDTO;
	}

}

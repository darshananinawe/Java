package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RexIntegrationController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RexAuthorizeTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.RexGetExchangeRatesRequestDTO;
import com.api.remitGuru.webapi.entity.RexResponseDTO;
import com.api.remitGuru.webapi.entity.RexSendTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.RexStatusCheckRequestDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class RexIntegrationServices {

	private final String logFileName = "RexIntegration";

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public RexResponseDTO statusCheck(RexStatusCheckRequestDTO requestDto) throws Throwable {

		RexResponseDTO responseDTO = new RexResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("partnerTransactionNo", "partnerTransactionNo", requestDto.getPartnerTransactionNo());
		siteValidation.checkSpaceValueEntered("partnerTransactionNo", "partnerTransactionNo", requestDto.getPartnerTransactionNo());
		// siteValidation.validateLength("authToken", "authToken", requestDto.getAuthToken(), 5, 100);

		siteValidation.checkMandatoryTxtbox("productID", "productID", requestDto.getProductID());
		siteValidation.checkSpaceValueEntered("productID", "productID", requestDto.getProductID());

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

			RexIntegrationController controller = new RexIntegrationController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getPartnerTransactionNo() == null ? "" : requestDto.getPartnerTransactionNo());
			userData.add(requestDto.getProductID() == null ? "" : requestDto.getProductID());

			Map<String, Object> resultData = controller.statusCheck(userData);

			if (resultData.isEmpty() || !resultData.containsKey("Status") || resultData.get("Status") == null || ((String) resultData.get("Status")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while doing status check");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in statusCheck", "RexService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error occurred while doing status check");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("status checked");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public RexResponseDTO getExchangeRates(RexGetExchangeRatesRequestDTO requestDto) throws Throwable {

		RexResponseDTO responseDTO = new RexResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("sourceCurrency", "sourceCurrency", requestDto.getSourceCurrency());
		siteValidation.checkSpaceValueEntered("sourceCurrency", "sourceCurrency", requestDto.getSourceCurrency());
		// siteValidation.validateLength("authToken", "authToken", requestDto.getAuthToken(), 5, 100);

		siteValidation.checkMandatoryTxtbox("destinationCurrency", "destinationCurrency", requestDto.getDestinationCurrency());
		siteValidation.checkSpaceValueEntered("destinationCurrency", "destinationCurrency", requestDto.getDestinationCurrency());

		siteValidation.checkMandatoryTxtbox("productID", "productID", requestDto.getProductID());
		siteValidation.checkSpaceValueEntered("productID", "productID", requestDto.getProductID());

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

			RexIntegrationController controller = new RexIntegrationController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getSourceCurrency() == null ? "" : requestDto.getSourceCurrency());
			userData.add(requestDto.getDestinationCurrency() == null ? "" : requestDto.getDestinationCurrency());
			userData.add(requestDto.getProductID() == null ? "" : requestDto.getProductID());

			Map<String, Object> resultData = controller.getExchangeRates(userData);

			if (resultData.isEmpty() || !resultData.containsKey("ExchangeRate") || resultData.get("ExchangeRate") == null || ((String) resultData.get("ExchangeRate")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting exchange rate");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in getExchangeRates", "RexService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error occurred while getting exchange rate");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Got exchange rate");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public RexResponseDTO authorizeTransaction(RexAuthorizeTransactionRequestDTO requestDto) throws Throwable {

		RexResponseDTO responseDTO = new RexResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("partnerTransactionNo", "partnerTransactionNo", requestDto.getPartnerTransactionNo());
		siteValidation.checkSpaceValueEntered("partnerTransactionNo", "partnerTransactionNo", requestDto.getPartnerTransactionNo());
		// siteValidation.validateLength("authToken", "authToken", requestDto.getAuthToken(), 5, 100);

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

			RexIntegrationController controller = new RexIntegrationController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
			userData.add(requestDto.getPartnerTransactionNo() == null ? "" : requestDto.getPartnerTransactionNo());

			Map<String, Object> resultData = controller.authorizeTransaction(userData);

			if (resultData.isEmpty() || !resultData.containsKey("Status") || resultData.get("Status") == null || ((String) resultData.get("Status")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while autorizing transaction");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in authorizeTransaction", "RexService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error occurred while autorizing transaction");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Transaction autorized");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public RexResponseDTO sendTransaction(RexSendTransactionRequestDTO requestDto) throws Throwable {

		RexResponseDTO responseDTO = new RexResponseDTO();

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

		siteValidation.checkMandatoryTxtbox("productID", "productID", requestDto.getProductId());
		siteValidation.checkSpaceValueEntered("productID", "productID", requestDto.getProductId());
		// siteValidation.validateLength("authToken", "authToken", requestDto.getAuthToken(), 5, 100);
		// TODO add other validation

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

			RexIntegrationController controller = new RexIntegrationController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId()); // 0
			userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // 1
			userData.add(requestDto.getCustomerNo() == null ? "" : requestDto.getCustomerNo()); // 2
			userData.add(requestDto.getSenderFirstName() == null ? "" : requestDto.getSenderFirstName()); // 3
			userData.add(requestDto.getSenderLastName() == null ? "" : requestDto.getSenderLastName()); // 4
			userData.add(requestDto.getSenderMiddleName1() == null ? "" : requestDto.getSenderMiddleName1()); // 5
			userData.add(requestDto.getSenderDOB() == null ? "" : requestDto.getSenderDOB()); // 6
			userData.add(requestDto.getSenderGender() == null ? "" : requestDto.getSenderGender()); // 7
			userData.add(requestDto.getSenderAddress() == null ? "" : requestDto.getSenderAddress()); // 8
			userData.add(requestDto.getSenderPostorZipCode() == null ? "" : requestDto.getSenderPostorZipCode()); // 9
			userData.add(requestDto.getSenderStateorCounty() == null ? "" : requestDto.getSenderStateorCounty()); // 10
			userData.add(requestDto.getSenderCity() == null ? "" : requestDto.getSenderCity()); // 11
			userData.add(requestDto.getSenderCountryCode() == null ? "" : requestDto.getSenderCountryCode()); // 12
			userData.add(requestDto.getSenderTelephone() == null ? "" : requestDto.getSenderTelephone()); // 13
			userData.add(requestDto.getSenderDocType() == null ? "" : requestDto.getSenderDocType()); // 14
			userData.add(requestDto.getSenderDOC() == null ? "" : requestDto.getSenderDOC()); // 15
			userData.add(requestDto.getSenderDOCDateOfIssue() == null ? "" : requestDto.getSenderDOCDateOfIssue()); // 16
			userData.add(requestDto.getSenderDOCDateOfExpiry() == null ? "" : requestDto.getSenderDOCDateOfExpiry()); // 17
			userData.add(requestDto.getSenderDOCCountryOfIssue() == null ? "" : requestDto.getSenderDOCCountryOfIssue()); // 18
			userData.add(requestDto.getSenderPlaceOfBirth() == null ? "" : requestDto.getSenderPlaceOfBirth()); // 19
			userData.add(requestDto.getSenderOccupation() == null ? "" : requestDto.getSenderOccupation()); // 20
			userData.add(requestDto.getSenderSocialSecurityNo() == null ? "" : requestDto.getSenderSocialSecurityNo()); // 21
			userData.add(requestDto.getSenderStateOfIssue() == null ? "" : requestDto.getSenderStateOfIssue()); // 22
			userData.add(requestDto.getSenderNationality() == null ? "" : requestDto.getSenderNationality()); // 23
			userData.add(requestDto.getReceiverNo() == null ? "" : requestDto.getReceiverNo()); // 24
			userData.add(requestDto.getReceiverFirstName() == null ? "" : requestDto.getReceiverFirstName()); // 25
			userData.add(requestDto.getReceiverLastName() == null ? "" : requestDto.getReceiverLastName()); // 26
			userData.add(requestDto.getReceiverMiddleName1() == null ? "" : requestDto.getReceiverMiddleName1()); // 27
			userData.add(requestDto.getReceiverDOB() == null ? "" : requestDto.getReceiverDOB()); // 28
			userData.add(requestDto.getReceiverGender() == null ? "" : requestDto.getReceiverGender()); // 29
			userData.add(requestDto.getReceiverAddress() == null ? "" : requestDto.getReceiverAddress()); // 30
			userData.add(requestDto.getReceiverPostorZipCode() == null ? "" : requestDto.getReceiverPostorZipCode()); // 31
			userData.add(requestDto.getReceiverStateorCounty() == null ? "" : requestDto.getReceiverStateorCounty()); // 32
			userData.add(requestDto.getReceiverCity() == null ? "" : requestDto.getReceiverCity()); // 33
			userData.add(requestDto.getReceiverCountryCode() == null ? "" : requestDto.getReceiverCountryCode()); // 34
			userData.add(requestDto.getReceiverTelephone() == null ? "" : requestDto.getReceiverTelephone()); // 35
			userData.add(requestDto.getReceiverEmail() == null ? "" : requestDto.getReceiverEmail()); // 36
			userData.add(requestDto.getReceiverDocType() == null ? "" : requestDto.getReceiverDocType()); // 37
			userData.add(requestDto.getReceiverDOC() == null ? "" : requestDto.getReceiverDOC()); // 38
			userData.add(requestDto.getReceiverDOCDateOfIssue() == null ? "" : requestDto.getReceiverDOCDateOfIssue()); // 39
			userData.add(requestDto.getReceiverDOCDateOfExpiry() == null ? "" : requestDto.getReceiverDOCDateOfExpiry()); // 40
			userData.add(requestDto.getReceiverDOCCountryOfIssue() == null ? "" : requestDto.getReceiverDOCCountryOfIssue()); // 41
			userData.add(requestDto.getReceiverPlaceOfBirth() == null ? "" : requestDto.getReceiverPlaceOfBirth()); // 42
			userData.add(requestDto.getTestQuestion() == null ? "" : requestDto.getTestQuestion()); // 43
			userData.add(requestDto.getTestAnswer() == null ? "" : requestDto.getTestAnswer()); // 44
			userData.add(requestDto.getReasonForPayment() == null ? "" : requestDto.getReasonForPayment()); // 45
			userData.add(requestDto.getSourceOfFund() == null ? "" : requestDto.getSourceOfFund()); // 46
			userData.add(requestDto.getBankAccount() == null ? "" : requestDto.getBankAccount()); // 47
			userData.add(requestDto.getBank() == null ? "" : requestDto.getBank()); // 48
			userData.add(requestDto.getLocalBankCode() == null ? "" : requestDto.getLocalBankCode()); // 49
			userData.add(requestDto.getBankBranch() == null ? "" : requestDto.getBankBranch()); // 50
			userData.add(requestDto.getBankAddress() == null ? "" : requestDto.getBankAddress()); // 51
			userData.add(requestDto.getBankCity() == null ? "" : requestDto.getBankCity()); // 52
			userData.add(requestDto.getiBAN() == null ? "" : requestDto.getiBAN()); // 53
			userData.add(requestDto.getBankState() == null ? "" : requestDto.getBankState()); // 54
			userData.add(requestDto.getBankCountry() == null ? "" : requestDto.getBankCountry()); // 55
			userData.add(requestDto.getcPFNumber() == null ? "" : requestDto.getcPFNumber()); // 56
			userData.add(requestDto.getBankAccountType() == null ? "" : requestDto.getBankAccountType()); // 57
			userData.add(requestDto.getReceiverMobile() == null ? "" : requestDto.getReceiverMobile()); // 58
			userData.add(requestDto.getRelationship() == null ? "" : requestDto.getRelationship()); // 59
			userData.add(requestDto.getTransServiceType() == null ? "" : requestDto.getTransServiceType()); // 60
			userData.add(requestDto.getEmployerName() == null ? "" : requestDto.getEmployerName()); // 61
			userData.add(requestDto.getEmployerAddress() == null ? "" : requestDto.getEmployerAddress()); // 62
			userData.add(requestDto.getEmployerPhone() == null ? "" : requestDto.getEmployerPhone()); // 63
			userData.add(requestDto.getSwiftCode() == null ? "" : requestDto.getSwiftCode()); // 64
			userData.add(requestDto.getSortCode() == null ? "" : requestDto.getSortCode()); // 65
			userData.add(requestDto.getAccountType() == null ? "" : requestDto.getAccountType()); // 66
			userData.add(requestDto.getTransitNo() == null ? "" : requestDto.getTransitNo()); // 67
			userData.add(requestDto.getaCHCode() == null ? "" : requestDto.getaCHCode()); // 68
			userData.add(requestDto.getReceiverNationality() == null ? "" : requestDto.getReceiverNationality()); // 69
			userData.add(requestDto.getPartnerTransactionNo() == null ? "" : requestDto.getPartnerTransactionNo()); // 70
			userData.add(requestDto.getProcessDateTime() == null ? "" : requestDto.getProcessDateTime()); // 71
			userData.add(requestDto.getSourceCountry() == null ? "" : requestDto.getSourceCountry()); // 72
			userData.add(requestDto.getSourceCurrency() == null ? "" : requestDto.getSourceCurrency()); // 73
			userData.add(requestDto.getDestinationCountry() == null ? "" : requestDto.getDestinationCountry()); // 74
			userData.add(requestDto.getDestinationCurrency() == null ? "" : requestDto.getDestinationCurrency()); // 75
			userData.add(requestDto.getProductId() == null ? "" : requestDto.getProductId()); // 76
			userData.add(requestDto.getLocalAmount() == null ? "" : requestDto.getLocalAmount()); // 77
			userData.add(requestDto.getPayoutAmount() == null ? "" : requestDto.getPayoutAmount()); // 78
			userData.add(requestDto.getExchangeRate() == null ? "" : requestDto.getExchangeRate()); // 79
			userData.add(requestDto.getPayoutAgentID() == null ? "" : requestDto.getPayoutAgentID()); // 80
			userData.add(requestDto.getTransferCharge() == null ? "" : requestDto.getTransferCharge()); // 81

			Map<String, Object> resultData = controller.sendTransaction(userData);

			if (resultData.isEmpty() || !resultData.containsKey("Status") || resultData.get("Status") == null || ((String) resultData.get("Status")).isEmpty()) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error in sending transaction");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in sendTransaction", "RexService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in sending transaction");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setMessage("Transaction send");
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}

	private String getProductId(String key) {
		String value = "";
		switch (key) {
		case "Cash":
			value = "1";
			break;
		case "Bank":
			value = "5";
			break;
		case "Card":
			value = "7";
			break;
		case "Wallet":
			value = "8";
			break;
		}
		return value;
	}

	private String getDocType(String key) {
		String value = "";
		switch (key) {
		case "Passport":
		case "PP":
			value = "1";
			break;
		case "National ID":
		case "National ID Card":
		case "EEA":
			value = "2";
			break;
		case "Driving License":
		case "DL":
			value = "3";
			break;
		case "Other Government ID":
			value = "4";
			break;
		case "Other":
		default:
			value = "5";
			break;
		}
		return value;
	}

	private String getOccupation(String key) {
		String value = "";
		switch (key) {
		case "1":
			value = "BUSINESSMAN";
			break;
		case "2":
			value = "DIRECTOR";
			break;
		case "3":
			value = "DOMESTIC HELPER";
			break;
		case "4":
			value = "GENERAL WORKER-AGRICULTURE";
			break;
		case "5":
			value = "GENERAL WORKER-CONSTRUCTION";
			break;
		case "6":
			value = "GENERAL WORKER-MANUFACTURING/SERVICES/OTHERS";
			break;
		case "7":
			value = "GENERAL WORKER-OIL/GAS/MINING/FORESTRY";
			break;
		case "8":
			value = "HOUSE MAID";
			break;
		case "9":
			value = "HOUSE WIFE";
			break;
		case "10":
			value = "PROFESSIONAL";
			break;
		case "11":
			value = "PUBLIC OFFICIAL/CIVIL SERVANT";
			break;
		case "12":
			value = "RETIREE/PENSIONER";
			break;
		case "13":
			value = "SECURITY GUARD";
			break;
		case "14":
			value = "SELF-EMPLOYED";
			break;
		case "15":
			value = "STUDENT";
			break;
		case "16":
			value = "SUPERVISOR";
			break;
		case "17":
			value = "TOURIST";
			break;
		case "18":
			value = "UNEMPLOYED";
			break;
		}
		return value;
	}

	private String getAccountType(String key) {
		String value = "";
		switch (key) {
		case "NRE":
			value = "1";
			break;
		case "NRO":
			value = "2";
			break;
		case "Savings":
		case "Saving":
		case "S":
			value = "3";
			break;
		case "Current":
		case "C":
			value = "4";
			break;
		}
		return value;
	}

	private String getTransServiceType(String key) {
		String value = "";
		switch (key) {
		case "2":
			value = "IMPS";
			break;
		case "3":
			value = "Own Bank Transfer";
			break;
		case "4":
			value = "NEFT";
			break;
		case "5":
			value = "RTGS";
			break;
		case "6":
			value = "UPI";
			break;
		}
		return value;
	}

	private String getRelationship(String key) {
		String value = "";
		switch (key) {
		case "R01":
			value = "Sister";
			break;
		case "R02":
			value = "Father";
			break;
		case "R04":
			value = "Mother";
			break;
		case "R05":
			value = "Son";
			break;
		case "R06":
			value = "Cousin";
			break;
		case "R07":
			value = "Friend";
			break;
		case "R08":
			value = "Father in Law";
			break;
		case "R09":
			value = "Wife";
			break;
		case "R010":
			value = "Friend-s Mother";
			break;
		case "R011":
			value = "Daughter";
			break;
		case "R012":
			value = "Mother In Law";
			break;
		case "R013":
			value = "Nephew";
			break;
		case "R014":
			value = "Niece";
			break;
		case "R015":
			value = "Grand Daughter";
			break;
		case "R016":
			value = "Grand Son";
			break;
		case "R017":
			value = "Aunty";
			break;
		case "R018":
			value = "Grand Mother";
			break;
		case "R019":
			value = "Husband";
			break;
		case "R020":
			value = "Grand Father";
			break;
		case "R021":
			value = "Friend-s Father";
			break;
		case "R022":
			value = "Brother";
			break;
		case "R025":
			value = "Own";
			break;
		case "R026":
			value = "Uncle";
			break;
		default:
			break;
		}
		return value;
	}

}

package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.DisbPartnerServicesController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.DisbPartnerRequestDTO;
import com.api.remitGuru.webapi.entity.AlfaNowResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;


public class DisbPartnerService {

	private static final String logFileName = "AlfaNowIntegration";

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public AlfaNowResponseDTO getQuoteDetails(DisbPartnerRequestDTO requestDto) throws Throwable {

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

		/*siteValidation.checkMandatoryTxtbox("agentType", "agentType", requestDto.getAgentType());
		siteValidation.checkSpaceValueEntered("agentType", "agentType", requestDto.getAgentType());
		siteValidation.checkStringValue("agentType", "agentType", requestDto.getAgentType());
		siteValidation.validateLength("agentType", "agentType", requestDto.getAgentType(), 1, 5);*/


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
			DisbPartnerServicesController controller = new DisbPartnerServicesController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(requestDto.getGroupId());
			userData.add(requestDto.getAmount() == null ? "" : requestDto.getAmount());
			userData.add(requestDto.getRecvCountry() == null ? "" : requestDto.getRecvCountry());
			userData.add(requestDto.getRecvCurrency() == null ? "" : requestDto.getRecvCurrency());

			ArrayList apiResult = controller.getQuoteDetails(userData);
			
			Map<String, Object> resultData = null;
			
			if(apiResult != null && apiResult.size() > 0)
			{	
				resultData.put("quote_id", apiResult.get(1));
				resultData.put("quote_rate", apiResult.get(2));
			}
			else
			{
				resultData.put("quote_id", "");
				resultData.put("quote_rate", "");
			}
			

			if (apiResult.isEmpty() || apiResult == null) {
				// return error
				responseDTO.setResultData(resultData);
				responseDTO.setErrorMessage("Error occurred while getting quote details.");
				responseDTO.setStatus("F");
				return responseDTO;
			}

			responseDTO.setResultData(resultData);
			status = "S";

		} catch (Throwable t) {
			Logger.log("Error in getPayoutAgents", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if ("F".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("90012");
			responseDTO.setErrorMessage("Error in while getting quote details.");
			responseDTO.setStatus(status);
		} else {
			responseDTO.setMessage("Quote details fetched successfully.");
			responseDTO.setStatus(status);
		}

		return responseDTO;
	}
	
	public Boolean processTxnForDisbursement(ArrayList alData) throws Throwable {
		
		Logger.log("In processTxnForDisbursement() alData :"+alData.toString(), "AlfaNowService.java", logFileName, null, Logger.INFO, (String)alData.get(0));

		String groupId = alData.get(0) == null ? "" : (String) (alData.get(0));
		String rgtn = alData.get(1) == null ? "" : (String) (alData.get(1));
		
		try {
			DisbPartnerServicesController controller = new DisbPartnerServicesController();
			

			controller.processDisbursementAtTxnBooking(groupId,rgtn,"CREATE_TXN");
		}
		catch(Exception e)
		{
			
		}
		return null;	
	}
}

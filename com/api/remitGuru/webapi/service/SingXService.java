package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.SingXIntegrations;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.SingXIntegrationsController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.webapi.entity.CustomerSingXResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.SingXAddSenderApiRequestDTO;
import com.api.remitGuru.webapi.entity.SingxApiRequestDTO;
import com.api.remitGuru.webapi.entity.SingxApiResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;


public class SingXService 
{
	public SingxApiResponseDTO checkExistingCustomer(SingxApiRequestDTO singxApiReqDTO) throws Throwable 
	{
		SingxApiResponseDTO remitAPIResDTO = new SingxApiResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkStringValue("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.validateLength("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry(), 2, 2);
		siteValidation.checkSpaceValueEntered("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry());
		
		if(null != singxApiReqDTO.getSendCountry() && "AU".equalsIgnoreCase(singxApiReqDTO.getSendCountry()))
		{
			if(!(null != singxApiReqDTO.getDocumentType() && singxApiReqDTO.getDocumentType().length > 0))
				siteValidation.checkMandatoryTxtbox("documentType", "documentType", "");
			
			if(!(null != singxApiReqDTO.getDocumentNumber() && singxApiReqDTO.getDocumentNumber().length > 0))
				siteValidation.checkMandatoryTxtbox("documentNumber", "documentNumber", "");
			
			if(!(null != singxApiReqDTO.getDocumentLabel() && singxApiReqDTO.getDocumentLabel().length > 0))
				siteValidation.checkMandatoryTxtbox("documentLabel", "documentLabel", "");
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.checkExistingCustomer(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling checkExistingCustomer ", "SingXService.java","checkExistingCustomer_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				int updateResult = -1;
				
				ArrayList updRecData = new ArrayList();
				
				updRecData.add(singxApiReqDTO.getGroupId());//0 groupId
				updRecData.add(singxApiReqDTO.getUserId());//1 userId
				updRecData.add(resultMap.get("customerId") == null ? "" : resultMap.get("customerId"));//2 customerId
				updRecData.add("");//3
				updRecData.add("");//4
				updRecData.add("");//5
				updRecData.add("");//6
				updRecData.add("");//7
				updRecData.add("");//8
				updRecData.add(resultMap.get("existingCustomer") == null ? "" : resultMap.get("existingCustomer"));//9
				
				SingXIntegrationsController singXCntrl = new SingXIntegrationsController();
				
				try
				{
					updateResult = singXCntrl.updateSingxCustomerId(updRecData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateSingxCustomerId tfData : " + updRecData, "SingXService.java", "checkExistingCustomer_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
				}
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setCustomerId(resultMap.get("customerId") == null ? "" : resultMap.get("customerId"));
				remitAPIResDTO.setExistingCustomer(resultMap.get("existingCustomer") == null ? "" : resultMap.get("existingCustomer"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setExistingCustomer(resultMap.get("existingCustomer") == null ? "" : resultMap.get("existingCustomer"));
				remitAPIResDTO.setErrorMessage(resultMap.get("errors") == null ? "Something went wrong." : resultMap.get("errors"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public SingxApiResponseDTO getExchangeRate(SingxApiRequestDTO singxApiReqDTO) throws Throwable 
	{
		SingxApiResponseDTO remitAPIResDTO = new SingxApiResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
				
		siteValidation.checkMandatoryTxtbox("sendCurrency", "label.common.sendCurrency", singxApiReqDTO.getSendCurrency());
		siteValidation.checkStringValue("sendCurrency", "label.common.sendCountry", singxApiReqDTO.getSendCurrency());
		siteValidation.validateLength("sendCurrency", "label.common.sendCurrency", singxApiReqDTO.getSendCurrency(), 3, 3);
		siteValidation.checkSpaceValueEntered("sendCurrency", "label.common.sendCurrency", singxApiReqDTO.getSendCurrency());
		
		siteValidation.checkMandatoryTxtbox("recvCurrency", "label.common.recvCurrency", singxApiReqDTO.getReceiverCurrency());
		siteValidation.checkStringValue("recvCurrency", "label.common.recvCurrency", singxApiReqDTO.getReceiverCurrency());
		siteValidation.validateLength("recvCurrency", "label.common.recvCurrency", singxApiReqDTO.getReceiverCurrency(), 3, 3);
		siteValidation.checkSpaceValueEntered("recvCurrency", "label.common.recvCurrency", singxApiReqDTO.getReceiverCurrency());
			
		siteValidation.checkMandatoryTxtbox("type", "type", singxApiReqDTO.getType());
		siteValidation.checkSpaceValueEntered("type", "type", singxApiReqDTO.getType());
		siteValidation.checkStringValue("type", "type", singxApiReqDTO.getType());
		
		siteValidation.checkMandatoryTxtbox("amount", "amount", singxApiReqDTO.getAmount());
		siteValidation.checkSpaceValueEntered("amount", "amount", singxApiReqDTO.getAmount());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.getExchangeRate(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getExchangeRate ", "SingXService.java","getExchangeRate_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setCorridorName(resultMap.get("corridorName") == null ? "" : resultMap.get("corridorName"));
				remitAPIResDTO.setExchangeRate(resultMap.get("exchangeRate") == null ? "" : resultMap.get("exchangeRate"));
				remitAPIResDTO.setSingxFee(resultMap.get("singxFee") == null ? "" : resultMap.get("singxFee"));
				remitAPIResDTO.setTotalPayable(resultMap.get("totalPayable") == null ? "" : resultMap.get("totalPayable"));
				remitAPIResDTO.setReceiversingxFee(resultMap.get("receiversingxFee") == null ? "" : resultMap.get("receiversingxFee"));
				remitAPIResDTO.setQuoteId(resultMap.get("quoteId") == null ? "" : resultMap.get("quoteId"));
				remitAPIResDTO.setBaseRate(resultMap.get("baseRate") == null ? "" : resultMap.get("baseRate"));
				remitAPIResDTO.setSendAmount(resultMap.get("sendAmount") == null ? "" : resultMap.get("sendAmount"));
				remitAPIResDTO.setReceiveAmount(resultMap.get("receiveAmount") == null ? "" : resultMap.get("receiveAmount"));
				remitAPIResDTO.setValidUntil(resultMap.get("validUntil") == null ? "" : resultMap.get("validUntil"));
				remitAPIResDTO.setTotalReceiveAmount(resultMap.get("totalReceiveAmount") == null ? "" : resultMap.get("totalReceiveAmount"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("errors") == null ? "Something went wrong." : resultMap.get("errors"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO addReceiver(SingxApiRequestDTO singxApiReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
		
		/*siteValidation.checkMandatoryTxtbox("countryId", "countryId", singxApiReqDTO.getCountryId());
		siteValidation.checkStringValue("countryId", "countryId", singxApiReqDTO.getCountryId());
		siteValidation.checkSpaceValueEntered("countryId", "countryId", singxApiReqDTO.getCountryId());
		
		siteValidation.checkMandatoryTxtbox("receiverCurrency", "receiverCurrency", singxApiReqDTO.getReceiverCurrency());
		siteValidation.checkStringValue("receiverCurrency", "receiverCurrency", singxApiReqDTO.getReceiverCurrency());
		siteValidation.validateLength("receiverCurrency", "receiverCurrency", singxApiReqDTO.getReceiverCurrency(),3,3);
		siteValidation.checkSpaceValueEntered("receiverCurrency", "receiverCurrency", singxApiReqDTO.getReceiverCurrency());
			
		siteValidation.checkMandatoryTxtbox("receiverType", "receiverType", singxApiReqDTO.getReceiverType());
		siteValidation.checkSpaceValueEntered("receiverType", "receiverType", singxApiReqDTO.getReceiverType());
		siteValidation.checkStringValue("receiverType", "receiverType", singxApiReqDTO.getReceiverType());
		
		siteValidation.checkMandatoryTxtbox("email", "email", singxApiReqDTO.getEmail());
		siteValidation.checkSpaceValueEntered("email", "email", singxApiReqDTO.getEmail());
		siteValidation.validateEmailId("email", "email", singxApiReqDTO.getEmail());
		
		siteValidation.checkMandatoryTxtbox("receiverFirstName", "receiverFirstName", singxApiReqDTO.getReceiverFirstName());
		siteValidation.checkSpaceValueEntered("receiverFirstName", "receiverFirstName", singxApiReqDTO.getReceiverFirstName());
				
		siteValidation.checkMandatoryTxtbox("receiverLastName", "receiverLastName", singxApiReqDTO.getReceiverLastName());
		siteValidation.checkSpaceValueEntered("receiverLastName", "receiverLastName", singxApiReqDTO.getReceiverLastName());
		
		siteValidation.checkMandatoryTxtbox("senderRelationship", "senderRelationship", singxApiReqDTO.getSenderRelationship());
		siteValidation.checkSpaceValueEntered("senderRelationship", "senderRelationship", singxApiReqDTO.getSenderRelationship());
		
		siteValidation.checkMandatoryTxtbox("accountNumber", "accountNumber", singxApiReqDTO.getAccountNumber());
		siteValidation.checkSpaceValueEntered("accountNumber", "accountNumber", singxApiReqDTO.getAccountNumber());
		
		siteValidation.checkMandatoryTxtbox("address", "address", singxApiReqDTO.getAddress());
		siteValidation.checkSpaceValueEntered("address", "address", singxApiReqDTO.getAddress());
		siteValidation.validateAddress("address", "address", singxApiReqDTO.getAddress());
		
		siteValidation.checkMandatoryTxtbox("ifsc", "ifsc", singxApiReqDTO.getIfsc());
		siteValidation.checkSpaceValueEntered("ifsc", "ifsc", singxApiReqDTO.getIfsc());
		
		siteValidation.checkMandatoryTxtbox("accountType", "accountType", singxApiReqDTO.getAccountType());
		siteValidation.checkSpaceValueEntered("accountType", "accountType", singxApiReqDTO.getAccountType());
		*/
		
		siteValidation.checkMandatoryTxtbox("receiverId", "receiverId", singxApiReqDTO.getReceiverId());
		siteValidation.checkSpaceValueEntered("receiverId", "receiverId", singxApiReqDTO.getReceiverId());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
			
		ArrayList<String> recvDataVia = new ArrayList<String>();
		ArrayList recvResult = new ArrayList<String>();
		ReceiverController receiverCntrl = new ReceiverController();
		
		try
		{
			recvDataVia.add(singxApiReqDTO.getGroupId());
			recvDataVia.add(singxApiReqDTO.getUserId());
			recvDataVia.add("");//loginid
			recvDataVia.add(singxApiReqDTO.getReceiverId());
			
			recvResult  = receiverCntrl.getReceiverDetails(recvDataVia);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getReceiverDetails()  ", "SingXService.java","addReceiver_service", t, Logger.CRITICAL,singxApiReqDTO.getGroupId());
		}	
		
		String firstName = "", lastName = "", middleName = "";
		
		if(recvResult != null &&recvResult.size() > 0)
		{	
			for(int i=0;i<recvResult.size();i++)
			{
				String [] temp	= (String [])recvResult.get(i);
				
				singxApiReqDTO.setCountryId(temp[44] == null ? "" : temp[44]);
				singxApiReqDTO.setReceiverCurrency(temp[51] == null ? "" : temp[51]);
				singxApiReqDTO.setReceiverType(temp[38] == null ? "" : temp[38]);
				singxApiReqDTO.setEmail(temp[16] == null ? "" : temp[16]);
				singxApiReqDTO.setReceiverFirstName(temp[6] == null ? "" : temp[6]);
				singxApiReqDTO.setReceiverLastName(temp[8] == null ? "" : temp[8]);
				singxApiReqDTO.setSenderRelationship(temp[34] == null ? "" : temp[34]);
				singxApiReqDTO.setSenderIdOthers("");
				singxApiReqDTO.setAccountNumber(temp[23] == null ? "" : temp[23]);
				singxApiReqDTO.setAddress(temp[11] == null ? "" : temp[11]);
				singxApiReqDTO.setIfsc(temp[25] == null ? "" : temp[25]);
				singxApiReqDTO.setSenderId(temp[73] == null ? "" : temp[73]);
				singxApiReqDTO.setAccountType("SAVINGS");
				
				firstName = temp[6] == null ? "" : temp[6];
				lastName = temp[8] == null ? "" : temp[8];
			}
		}
		
		if(!"".equals(firstName) && "".equals(lastName == null ? "" : lastName) && singxApiReqDTO.getUserId().startsWith("1111"))
		{
			try
			{
				firstName = firstName.replaceAll("[^A-Za-z']"," ").replaceAll("\\s+", " ");
				
				String[] splitStr = firstName.split("\\s+");
				
				if(splitStr.length == 2)
				{
					firstName  = splitStr[0];
					lastName   = splitStr[1];
				}
				else if(splitStr.length == 3)
				{
					firstName  = splitStr[0];
					middleName = splitStr[1];
					lastName   = splitStr[2];
				}
				else if(splitStr.length == 4)
				{
					firstName  = splitStr[0] + " " + splitStr[1];
					middleName = splitStr[2];
					lastName   = splitStr[3];
				}
				else if(splitStr.length > 4)
				{
					String fullname = firstName;
					int start = fullname.indexOf(' ');
					int end = fullname.lastIndexOf(' ');
				  
					if (start >= 0) 
					{
						firstName = fullname.substring(0, start);
						if (end > start)
							middleName = fullname.substring(start + 1, end).replaceAll("\\s+", " ");
						lastName = fullname.substring(end + 1, fullname.length());
					} 
				}
				else
				{
					firstName = firstName;
				}
			}
			catch(Throwable t)
			{
				firstName = firstName.replaceAll("[^A-Za-z']"," ").replaceAll("\\s+", " ");
				
				Logger.log("Error : while spliting firstName : " + t + "\n firstName : " + firstName, "SingXService.java", "addReceiver_service", t, Logger.CRITICAL);
			}
			
			singxApiReqDTO.setReceiverFirstName(firstName == null ? "" : firstName);
			singxApiReqDTO.setReceiverLastName(lastName == null ? "" : lastName);
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.addReceiver(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getExchangeRate ", "SingXService.java","addReceiver_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				int updateResult = -1;
				
				ArrayList updRecData = new ArrayList();
				
				updRecData.add(singxApiReqDTO.getGroupId());//0 groupId
				updRecData.add(singxApiReqDTO.getUserId());//1 userId
				updRecData.add(singxApiReqDTO.getReceiverId());//2 nickName
				updRecData.add(singxApiReqDTO.getReceiverId()+""+singxApiReqDTO.getUserId());//3 viAmericareceiverid
				
				SingXIntegrationsController singXCntrl = new SingXIntegrationsController();
				
				try
				{
					updateResult = singXCntrl.updateReceiverSingxStatus(updRecData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateReceiverSingxStatus tfData : " + updRecData, "SingXService.java", "addReceiver_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
				}
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("errors") == null ? "Something went wrong." : resultMap.get("errors"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO createTransaction(SingxApiRequestDTO singxApiReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
		
		/*siteValidation.checkMandatoryTxtbox("senderId", "senderId", singxApiReqDTO.getSenderId());
		siteValidation.checkSpaceValueEntered("senderId", "senderId", singxApiReqDTO.getSenderId());
		
		siteValidation.checkMandatoryTxtbox("receiverId", "receiverId", singxApiReqDTO.getReceiverId());
		siteValidation.checkSpaceValueEntered("receiverId", "receiverId", singxApiReqDTO.getReceiverId());
		
		siteValidation.checkMandatoryTxtbox("sendCurrency", "sendCurrency", singxApiReqDTO.getSendCurrency());
		siteValidation.checkStringValue("sendCurrency", "sendCurrency", singxApiReqDTO.getSendCurrency());
		siteValidation.validateLength("sendCurrency", "sendCurrency", singxApiReqDTO.getSendCurrency(),3,3);
		siteValidation.checkSpaceValueEntered("sendCurrency", "sendCurrency", singxApiReqDTO.getSendCurrency());
			
		siteValidation.checkMandatoryTxtbox("receiverCurrency", "receiverCurrency", singxApiReqDTO.getReceiverCurrency());
		siteValidation.checkStringValue("receiverCurrency", "receiverCurrency", singxApiReqDTO.getReceiverCurrency());
		siteValidation.validateLength("receiverCurrency", "receiverCurrency", singxApiReqDTO.getReceiverCurrency(),3,3);
		siteValidation.checkSpaceValueEntered("receiverCurrency", "receiverCurrency", singxApiReqDTO.getReceiverCurrency());

		siteValidation.checkMandatoryTxtbox("type", "type", singxApiReqDTO.getType());
		siteValidation.checkSpaceValueEntered("type", "type", singxApiReqDTO.getType());
		
		siteValidation.checkMandatoryTxtbox("amount", "amount", singxApiReqDTO.getAmount());
		siteValidation.checkSpaceValueEntered("amount", "amount", singxApiReqDTO.getAmount());
		
		siteValidation.checkMandatoryTxtbox("purposeCode", "purposeCode", singxApiReqDTO.getPurposeCode());
		siteValidation.checkSpaceValueEntered("purposeCode", "purposeCode", singxApiReqDTO.getPurposeCode());
		
		siteValidation.checkSpaceValueEntered("comments", "comments", singxApiReqDTO.getComments());
		
		siteValidation.checkMandatoryTxtbox("quoteId", "quoteId", singxApiReqDTO.getQuoteId());
		siteValidation.checkSpaceValueEntered("quoteId", "quoteId", singxApiReqDTO.getQuoteId());
		
		siteValidation.checkMandatoryTxtbox("txnFeeType", "txnFeeType", singxApiReqDTO.getTxnFeeType());
		siteValidation.checkSpaceValueEntered("txnFeeType", "txnFeeType", singxApiReqDTO.getTxnFeeType());*/
		
		siteValidation.checkMandatoryTxtbox("transactionId", "transactionId", singxApiReqDTO.getTransactionId());
		siteValidation.checkSpaceValueEntered("transactionId", "transactionId", singxApiReqDTO.getTransactionId());
					
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(singxApiReqDTO.getGroupId(), "", singxApiReqDTO.getTransactionId());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "SingXService.java", "createTransaction_service", t, Logger.CRITICAL,singxApiReqDTO.getGroupId());
		}
				
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			singxApiReqDTO.setSenderId(temp[151] == null ? "" : temp[151]);
			singxApiReqDTO.setTransactionId(temp[35] == null ? "" : temp[35]);
			singxApiReqDTO.setReceiverId(temp[152] == null ? "" : temp[152]);
			singxApiReqDTO.setSendCurrency(temp[6] == null ? "" : temp[6]);
			singxApiReqDTO.setType("Send");
			singxApiReqDTO.setReceiverCurrency(temp[25] == null ? "" : temp[25]);
			singxApiReqDTO.setAmount(temp[7] == null ? "" : temp[7]);
			singxApiReqDTO.setPurposeCode(temp[76] == null ? "" : temp[76]);
			singxApiReqDTO.setComments(temp[51] == null ? "" : temp[51]);
			singxApiReqDTO.setQuoteId(temp[126] == null ? "" : temp[126]);
			singxApiReqDTO.setTxnFeeType("OUR");
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.createTransaction(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling createTransaction ", "SingXService.java","createTransaction_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("errors") == null ? "Something went wrong." : resultMap.get("errors"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO transactionHistory(SingxApiRequestDTO singxApiReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
			
		siteValidation.checkMandatoryTxtbox("transactionId", "transactionId", singxApiReqDTO.getTransactionId());
		siteValidation.checkSpaceValueEntered("transactionId", "transactionId", singxApiReqDTO.getTransactionId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.transactionHistory(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling transactionHistory ", "SingXService.java","transactionHistory_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("txnStatus") == null ? "" : resultMap.get("txnStatus"));
				remitAPIResDTO.setStatusFlag(resultMap.get("fableStatusCode") == null ? "" : resultMap.get("fableStatusCode"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("errors") == null ? "Something went wrong." : resultMap.get("errors"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public CustomerSingXResponseDTO getCustomerdetails(SingxApiRequestDTO singxApiReqDTO) throws Throwable
	{
		CustomerSingXResponseDTO remitAPIResDTO = new CustomerSingXResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
			
		siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkSpaceValueEntered("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkStringValue("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.validateLength("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry(), 2, 2);
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", singxApiReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", singxApiReqDTO.getCustomerId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.getCustomerdetails(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getCustomerdetails ", "SingXService.java","getCustomerdetails_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setDob(resultMap.get("dob") == null ? "" : resultMap.get("dob"));
				remitAPIResDTO.setIdNumber(resultMap.get("idNumber") == null ? "" : resultMap.get("idNumber"));
				remitAPIResDTO.setCountry(resultMap.get("country") == null ? "" : resultMap.get("country"));
				remitAPIResDTO.setUserRefIdInfo(resultMap.get("senderId") == null ? "" : resultMap.get("senderId"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("errors") == null ? "Something went wrong." : resultMap.get("errors"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO cancelTransaction(SingxApiRequestDTO singxApiReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
	
		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
			
		siteValidation.checkMandatoryTxtbox("transactionId", "transactionId", singxApiReqDTO.getTransactionId());
		siteValidation.checkSpaceValueEntered("transactionId", "transactionId", singxApiReqDTO.getTransactionId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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
	
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());
	
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.cancelTransaction(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getCustomerdetails ", "SingXService.java","getCustomerdetails_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("status") == null ? "" : resultMap.get("status"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("errors") == null ? "Something went wrong." : resultMap.get("errors"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO getAuthenticate(SingxApiRequestDTO singxApiReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
	
		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkSpaceValueEntered("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", singxApiReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", singxApiReqDTO.getCustomerId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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
	
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());
	
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.getAuthenticate(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getAuthenticate ", "SingXService.java","getAuthenticate_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setToken(resultMap.get("token") == null ? "" : resultMap.get("token"));
				remitAPIResDTO.setMessage(resultMap.get("senderId") == null ? "" : resultMap.get("senderId"));
				
				if(!"".equalsIgnoreCase((resultMap.get("senderId") == null ? "" : resultMap.get("senderId")).trim()) || !"".equals((resultMap.get("token") == null ? "" : resultMap.get("token")).trim()))
				{
					ArrayList apiData = new ArrayList();
					
					apiData.add(singxApiReqDTO.getGroupId());	//0
					apiData.add(singxApiReqDTO.getUserId());	//1
					apiData.add(""); //customerId	2
					apiData.add((resultMap.get("senderId") == null ? "" : resultMap.get("senderId")).trim()); //senderId	3
					apiData.add(""); //isSingXOTPVerified	4
					apiData.add(""); //	5
					apiData.add(""); //	6
					apiData.add(""); //	7
					apiData.add(""); //	8
					apiData.add("token"); //	9
					apiData.add(resultMap.get("token") == null ? "" : resultMap.get("token")); //10
					
					SingXIntegrationsController singxCntrl = new SingXIntegrationsController();
					
					int updData = singxCntrl.updateSingxCustomerId(apiData);
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("errors") == null ? "Something went wrong." : resultMap.get("errors"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO addSender(SingXAddSenderApiRequestDTO singxApiReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
	
		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("source", "source", singxApiReqDTO.getSource());
		siteValidation.checkSpaceValueEntered("source", "source", singxApiReqDTO.getSource());
		siteValidation.validateLength("source", "source", singxApiReqDTO.getSource(), 2, 2);
		siteValidation.checkSpaceValueEntered("source", "source", singxApiReqDTO.getSource());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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
	
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());
	
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		RGUserController usrCntrl = new RGUserController();
		ArrayList resultArray = new ArrayList();
		
		try
		{
			resultArray  = usrCntrl.getUserVerificationDetails(singxApiReqDTO.getGroupId(), singxApiReqDTO.getSource(), singxApiReqDTO.getUserId(), "");
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getSenderDetailsPartner  ", "SingXService.java","addSender_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
				
		if(null != resultArray && resultArray.size() > 0)
		{
			String [] temp = (String []) resultArray.get(0);
			
			singxApiReqDTO.setSource(temp[25]==null?"":temp[25]);
			singxApiReqDTO.setEmail(temp[53]==null?"":temp[53]);

			String mobile = (temp[17] == null ? "" : temp[17]);
			String mobileCountryCode = "";
			
			if(!"".equals(mobile))
			{
				mobileCountryCode = mobile.split("-")[0];
				mobile = mobile.split("-")[1];
			}
			
			String occupation = "", occupationOther = "";
			
			if("SINGX".equalsIgnoreCase(temp[57] == null ? "" : temp[57]))
			{
				occupation = temp[41] == null ? "" : temp[41];
				occupationOther = temp[58] == null ? "" : temp[58];
			}
			else
				occupationOther = temp[41] == null ? "" : temp[41];
			
			singxApiReqDTO.setPhoneNumber(mobile);
			singxApiReqDTO.setPhoneCountryCode(mobileCountryCode);
			
			singxApiReqDTO.setFirstName(temp[0]==null?"":temp[0]);
			singxApiReqDTO.setMiddleName(temp[1]==null?"":temp[1]);
			singxApiReqDTO.setLastName(temp[2]==null?"":temp[2]);
			singxApiReqDTO.setOccupation(occupation);				
			singxApiReqDTO.setOccupationOthers(occupationOther);		
			singxApiReqDTO.setResidentStatus("");		
			singxApiReqDTO.setEmployerName(temp[37]==null?"":temp[37]);		
			singxApiReqDTO.setUnitNo("");
			singxApiReqDTO.setBlockNo("");
			singxApiReqDTO.setStreetName("");
			singxApiReqDTO.setBuildingName("");
			singxApiReqDTO.setCity(temp[5]==null?"":temp[5]);
			singxApiReqDTO.setState(temp[6]==null?"":temp[6]);			
			singxApiReqDTO.setPostalCode(temp[4]==null?"":temp[4]);
			
			String ppNo			= temp[8] == null ? "" : temp[8];
			String dlNo			= temp[13] == null ? "" : temp[13];
			String docExpiry	= temp[10] == null ? "" : temp[10];
			String medicare		= temp[56] == null ? "" : temp[56];
			String dob		= temp[3] == null ? "" : temp[3];
			
			String documenttype = "", documentnumber = "";
			
			if(!"".equals(dlNo))
			{
				documenttype = "Australian Driving License";
				documentnumber = dlNo;
			}
			
			if(!"".equals(ppNo))
			{
				documenttype = "Passport";
				documentnumber = ppNo;
			}
			
			singxApiReqDTO.setDocumentnumber(documentnumber);
			singxApiReqDTO.setDocumenttype(documenttype);
			singxApiReqDTO.setDateOfExpiry(docExpiry);
			singxApiReqDTO.setMedicareNumber(medicare);
			singxApiReqDTO.setDob(dob);
			singxApiReqDTO.setAddress(temp[45] == null ? "" : temp[45]);
			singxApiReqDTO.setCountry(temp[54] == null ? "" : temp[54]);
		}
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.register(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling register ", "SingXService.java","addSender_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("customerId") == null ? "" : resultMap.get("customerId"));
				
				if(!"".equals(resultMap.get("customerId") == null ? "" : resultMap.get("customerId")))
				{
					try
					{
						ArrayList apiData = new ArrayList();
						
						apiData.add(singxApiReqDTO.getGroupId());
						apiData.add(singxApiReqDTO.getUserId());
						apiData.add(resultMap.get("customerId") == null ? "" : resultMap.get("customerId")); //customerId
						apiData.add(""); //3
						apiData.add(""); //4
						apiData.add("");//5
						apiData.add("");//6
						apiData.add("");//7
						apiData.add("");//8
						apiData.add("");//9
						
						SingXIntegrationsController singxCntrl = new SingXIntegrationsController();
						
						int updData = singxCntrl.updateSingxCustomerId(apiData);
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in calling updateSingxData ", "SingXService.java","addSender_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
					}
				}
				
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO updateSingxData(SingxApiRequestDTO singxApiReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
	
		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
		
		if(null != singxApiReqDTO.getSenderId() && !"".equals(singxApiReqDTO.getSenderId()))
		{
			siteValidation.checkMandatoryTxtbox("senderId", "senderId", singxApiReqDTO.getSenderId());
			siteValidation.checkSpaceValueEntered("senderId", "senderId", singxApiReqDTO.getSenderId());
		}
		
		if(null != singxApiReqDTO.getCustomerId() && !"".equals(singxApiReqDTO.getCustomerId()))
		{
			siteValidation.checkMandatoryTxtbox("customerId", "customerId", singxApiReqDTO.getCustomerId());
			siteValidation.checkSpaceValueEntered("customerId", "customerId", singxApiReqDTO.getCustomerId());
		}
		
		if(null != singxApiReqDTO.getIsOTPVerified() && !"".equals(singxApiReqDTO.getIsOTPVerified()))
		{
			siteValidation.checkMandatoryTxtbox("isOTPVerified", "isOTPVerified", singxApiReqDTO.getIsOTPVerified());
			siteValidation.checkSpaceValueEntered("isOTPVerified", "isOTPVerified", singxApiReqDTO.getIsOTPVerified());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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
	
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());
	
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		try
		{
			ArrayList apiData = new ArrayList();
			
			apiData.add(singxApiReqDTO.getGroupId());	//0
			apiData.add(singxApiReqDTO.getUserId());	//1
			apiData.add(singxApiReqDTO.getCustomerId() == null ? "" : singxApiReqDTO.getCustomerId()); //customerId	2
			apiData.add(singxApiReqDTO.getSenderId() == null ? "" : singxApiReqDTO.getSenderId()); //senderId	3
			apiData.add(singxApiReqDTO.getIsOTPVerified() == null ? "" : singxApiReqDTO.getIsOTPVerified()); //isSingXOTPVerified	4
			apiData.add(singxApiReqDTO.getNationalId() == null ? "" : singxApiReqDTO.getNationalId()); //nationalId	5
			apiData.add(singxApiReqDTO.getMedicareCardNo() == null ? "" : singxApiReqDTO.getMedicareCardNo()); //medicareCardNo	6
			apiData.add(singxApiReqDTO.getSendCountry() == null ? "" : singxApiReqDTO.getSendCountry()); //countryCode	7
			apiData.add(singxApiReqDTO.getIsMedicareCardNoAvail() == null ? "" : singxApiReqDTO.getIsMedicareCardNoAvail()); //isMedicareCardNoAvail 8
			apiData.add(""); // 9
			
			SingXIntegrationsController singxCntrl = new SingXIntegrationsController();
			
			int updData = singxCntrl.updateSingxCustomerId(apiData);
			
			if(updData > -1)
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage("Data updated successfully.");
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage("Error in updating data.");
			}
		} 
		catch(Throwable t)
		{	
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in updating data.");
			
			Logger.log("4003 Error in calling updateSingxData ", "SingXService.java","addSender_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO generateOtp(SingxApiRequestDTO singxApiReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
				
		siteValidation.checkMandatoryTxtbox("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkStringValue("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.validateLength("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry(), 2, 2);
		siteValidation.checkSpaceValueEntered("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry());
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", singxApiReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", singxApiReqDTO.getCustomerId());
					
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.generateOtp(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling generateOtp ", "SingXService.java","getExchangeRate_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO verifyOtp(SingxApiRequestDTO singxApiReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
				
		siteValidation.checkMandatoryTxtbox("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkStringValue("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.validateLength("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry(), 2, 2);
		siteValidation.checkSpaceValueEntered("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry());
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", singxApiReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", singxApiReqDTO.getCustomerId());
		
		siteValidation.checkMandatoryTxtbox("otp", "otp", singxApiReqDTO.getOtp());
		siteValidation.checkSpaceValueEntered("otp", "otp", singxApiReqDTO.getOtp());
					
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.verifyOtp(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling generateOtp ", "SingXService.java","getExchangeRate_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
				
				ArrayList apiData = new ArrayList();
				
				apiData.add(singxApiReqDTO.getGroupId());	//0
				apiData.add(singxApiReqDTO.getUserId());	//1
				apiData.add(singxApiReqDTO.getCustomerId() == null ? "" : singxApiReqDTO.getCustomerId()); //customerId	2
				apiData.add((resultMap.get("senderid") == null ? "" : resultMap.get("senderid")).trim()); //senderId	3
				apiData.add("Y"); //isSingXOTPVerified	4
				apiData.add(""); //	5
				apiData.add(""); //	6
				apiData.add(""); //	7
				apiData.add(""); //	8
				apiData.add(""); //	9
				
				SingXIntegrationsController singxCntrl = new SingXIntegrationsController();
				
				int updData = singxCntrl.updateSingxCustomerId(apiData);
			}
			else if(!"".equals(resultMap.get("message") == null ? "" : resultMap.get("message")) && "F".equals("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status"))))
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO syncSingxUaerData(SingxApiRequestDTO singxApiReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
			
		siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkSpaceValueEntered("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkStringValue("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.validateLength("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry(), 2, 2);
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", singxApiReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", singxApiReqDTO.getCustomerId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.getCustomerdetails(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getCustomerdetails ", "SingXService.java","syncSingxUaerData_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		Logger.log("resultMap : " + resultMap + " :: " +  singxApiReqDTO.getUserId(), "SingXService.java","syncSingxUaerData_service", null, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				ArrayList result = new ArrayList();
				RGUserController usrCntrl = new RGUserController();
				
				try
				{
					result  = usrCntrl.getUserVerificationDetails(singxApiReqDTO.getGroupId(), singxApiReqDTO.getSendCountry(), singxApiReqDTO.getUserId(), "");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getUserVerificationDetails  ", "SingXService.java","syncSingxUaerData_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
				}

				Logger.log("result : " + result.size() + " :: " +  singxApiReqDTO.getUserId(), "SingXService.java","syncSingxUaerData_service", null, Logger.CRITICAL, singxApiReqDTO.getGroupId());
				
				String sDob = "", idNumber = "", docType = "", country = "", nationalId = "", medicareCardNo = "", firstName = "", middleName = "", lastName = "", address = "", pinCode = "";
				
				Boolean updateFlag = false;
				
				ArrayList<Map<String, String>> errorMessageList = new ArrayList<>();
				Map<String, String> apiErrorData = new HashMap<String, String>();
								
				if(result != null && result.size() > 0)
				{	
					String [] temp	= (String [])result.get(0);	
					
					sDob			= (temp[3] == null ? "" : (String)temp[3]).trim();
					country 		= (temp[54] == null ? "" : (String)temp[54]).trim();					
					nationalId 		= (temp[55] == null ? "" : (String)temp[55]).trim();
					medicareCardNo	= (temp[56] == null ? "" : (String)temp[56]).trim();
					firstName		= (temp[0] == null ? "" : (String)temp[0]).trim();
					middleName		= (temp[1] == null ? "" : (String)temp[1]).trim();
					lastName		= (temp[2] == null ? "" : (String)temp[2]).trim();
					address			= (temp[45] == null ? "" : (String)temp[45]).trim();
					pinCode			= (temp[4] == null ? "" : (String)temp[4]).trim();
					
					if(!"".equals(temp[8] == null ? "" : (String)temp[8]))
					{
						docType = "PA";
						idNumber = (temp[8] == null ? "" : (String)temp[8]).trim();
					}
					else if(!"".equals(temp[13] == null ? "" : (String)temp[13]))
					{
						docType = "DL";
						idNumber = (temp[13] == null ? "" : (String)temp[13]).trim();
					}
				}
				
				Logger.log("sDob : " + sDob + "\n country : " + country + "\n idNumber : " + idNumber + "\n docType : " + docType + "\n nationalId : " + nationalId + "\n medicareCardNo : " + medicareCardNo + " :: for user ::  " +  singxApiReqDTO.getUserId(), "SingXService.java","syncSingxUaerData_service", null, Logger.CRITICAL, singxApiReqDTO.getGroupId());
				
				if("AU".equals(singxApiReqDTO.getSendCountry()))
				{
					try
					{
						String singxIdNumber = (resultMap.get("idNumber") == null ? "" : resultMap.get("idNumber")).trim();
						
						if(!"".equals(singxIdNumber) && singxIdNumber.startsWith("["))
						{
							org.json.JSONArray arrJson = new org.json.JSONArray(singxIdNumber);
							
							if(singxIdNumber.indexOf("referenceNumber") > -1)
							{	
								for(int i=0; i<arrJson.length(); i++)
								{
									org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
									
									if("true".equalsIgnoreCase(singxApiReqDTO.getCheckDocumentId()))
									{
										if("PA".equals(docType) && "Passport".equalsIgnoreCase((jsonProductObject.getString("documentName") == null ? "" : jsonProductObject.getString("documentName")).trim()))
										{
											if(!idNumber.equalsIgnoreCase((jsonProductObject.getString("referenceNumber") == null ? "" : jsonProductObject.getString("referenceNumber")).trim()))
											{
												apiErrorData.put("checkDocumentId", "false");
											}
										}									
										else if("DL".equals(docType) && "Australian Driving License".equalsIgnoreCase((jsonProductObject.getString("documentName") == null ? "" : jsonProductObject.getString("documentName")).trim()))
										{
											if(!idNumber.equalsIgnoreCase((jsonProductObject.getString("referenceNumber") == null ? "" : jsonProductObject.getString("referenceNumber")).trim()))
											{
												apiErrorData.put("checkDocumentId", "false");
											}
										}
									}
									
									if(!"".equals(medicareCardNo) && "Medicare Card".equalsIgnoreCase((jsonProductObject.getString("documentName") == null ? "" : jsonProductObject.getString("documentName")).trim()) && "true".equalsIgnoreCase(singxApiReqDTO.getCheckMedicare()))
									{
										if(!medicareCardNo.equalsIgnoreCase((jsonProductObject.getString("referenceNumber") == null ? "" : jsonProductObject.getString("referenceNumber")).trim()))
										{
											apiErrorData.put("checkMedicare", "false");
										}
									}
								}								
							}
						}
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in parsing idNumber ", "SingXService.java","syncSingxUaerData_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
					}
				}
				else if("true".equalsIgnoreCase(singxApiReqDTO.getCheckDocumentId()))
				{
					String singxIdNumber = (resultMap.get("idNumber") == null ? "" : resultMap.get("idNumber")).trim();
					
					if(!singxIdNumber.equalsIgnoreCase(idNumber))
					{
						apiErrorData.put("checkDocumentId", "false");
					}
				}
				else if("true".equalsIgnoreCase(singxApiReqDTO.getCheckNationalId()))
				{
					String singxIdNumber = (resultMap.get("idNumber") == null ? "" : resultMap.get("idNumber")).trim();
					
					if(!singxIdNumber.equalsIgnoreCase(nationalId))
					{
						apiErrorData.put("checkNationalId", "false");
					}
				}
				
				if("true".equalsIgnoreCase(singxApiReqDTO.getCheckDob()))
				{
					if(!sDob.equalsIgnoreCase(resultMap.get("dob") == null ? "" : resultMap.get("dob")))
					{
						apiErrorData.put("checkDob", "false");	
						updateFlag = true;
					}
				}
				
				if("true".equalsIgnoreCase(singxApiReqDTO.getCheckCountry()))
				{
					if(!country.equalsIgnoreCase(resultMap.get("country") == null ? "" : resultMap.get("country")))
						apiErrorData.put("checkCountry", "false");
				}	
				
				if("true".equalsIgnoreCase(singxApiReqDTO.getCheckAddres()))
				{
					if(!address.equalsIgnoreCase(resultMap.containsKey("address") ? resultMap.get("address") : ""))
					{
						apiErrorData.put("checkAddress", "false");
						updateFlag = true;
					}
				}
				
				if("true".equalsIgnoreCase(singxApiReqDTO.getCheckPostal()))
				{
					if(!pinCode.equalsIgnoreCase(resultMap.containsKey("postalCode") ? resultMap.get("postalCode") : ""))
					{
						apiErrorData.put("checkPostal", "false");
						updateFlag = true;
					}
				}	
				
				if("true".equalsIgnoreCase(singxApiReqDTO.getCheckName()))
				{
					String name = (firstName + " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim();
					String nameRes = ((resultMap.get("firstName") == null ? "" : resultMap.get("firstName")) + " " + (resultMap.get("middleName") == null ? "" : resultMap.get("middleName")) + " " + (resultMap.get("lastName") == null ? "" : resultMap.get("lastName"))).replaceAll("\\s+", " ").trim();
					
					if(!name.equalsIgnoreCase(nameRes))
					{
						apiErrorData.put("checkName", "false");
						updateFlag = true;
					}
				}
	
				if(updateFlag)
				{
					int updKycDetails = -1;
					
					ArrayList kycData = new ArrayList();
					
					kycData.add(singxApiReqDTO.getGroupId());			//0
					kycData.add(singxApiReqDTO.getUserId()); 			//1
					kycData.add("");									//2
					kycData.add(singxApiReqDTO.getSendCountry());		//3
					kycData.add("");									//4
					kycData.add("");									//5
					
					if(((apiErrorData.containsKey("checkName") ? (String)apiErrorData.get("checkName") : "")).equalsIgnoreCase("false"))
					{
						kycData.add((resultMap.get("firstName") == null ? "" : resultMap.get("firstName")).trim());		//6
						kycData.add((resultMap.get("middleName") == null ? "" : resultMap.get("middleName")).trim());	//7
						kycData.add((resultMap.get("lastName") == null ? "" : resultMap.get("lastName")).trim());		//8
					}
					else
					{
						kycData.add("");									//6
						kycData.add("");									//7
						kycData.add("");									//8
					}	
					
					if(((apiErrorData.containsKey("checkAddress") ? (String)apiErrorData.get("checkAddress") : "")).equalsIgnoreCase("false"))
					{
						if(!"".equals((resultMap.containsKey("address") ? resultMap.get("address") : "").trim()))
							kycData.add((resultMap.containsKey("address") ? resultMap.get("address") : "").trim());		//9
						else
							kycData.add("NA");									//9
					}
					else
						kycData.add("");									//9
									
					if(((apiErrorData.containsKey("checkDob") ? (String)apiErrorData.get("checkDob") : "")).equalsIgnoreCase("false"))
						kycData.add((resultMap.containsKey("dob") ? resultMap.get("dob") : "").trim());				//10
					else
						kycData.add("");									//10
					
					kycData.add("SINGX");									//11
					
					if(((apiErrorData.containsKey("checkPostal") ? (String)apiErrorData.get("checkPostal") : "")).equalsIgnoreCase("false"))
					{
						if(!"".equals((resultMap.containsKey("postalCode") ? resultMap.get("postalCode") : "").trim()))
							kycData.add((resultMap.containsKey("postalCode") ? resultMap.get("postalCode") : "").trim());	//12
						else
							kycData.add("NA");								//12
					}
					else
						kycData.add("");									//12
					
					kycData.add((resultMap.containsKey("state") ? resultMap.get("state") : "").trim());	//13
					kycData.add((resultMap.containsKey("city") ? resultMap.get("city") : "").trim());	//14
					
					try
					{
						updKycDetails = usrCntrl.updateUserVerificationDetails(kycData);
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in updateUserVerificationDetails IFRKYC ",  "SingXService.java","syncSingxUaerData_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
					}
					
					if(((apiErrorData.containsKey("checkName") ? (String)apiErrorData.get("checkName") : "")).equalsIgnoreCase("false") || ((apiErrorData.containsKey("checkDob") ? (String)apiErrorData.get("checkDob") : "")).equalsIgnoreCase("false") || (apiErrorData.containsKey("checkAddress") ? (String)apiErrorData.get("checkAddress") : "").equalsIgnoreCase("false") || (apiErrorData.containsKey("checkPostal") ? (String)apiErrorData.get("checkPostal") : "").equalsIgnoreCase("false"))
					{
						updKycDetails = -1;
						kycData = new ArrayList();
						
						kycData.add(singxApiReqDTO.getGroupId());			//0
						kycData.add(singxApiReqDTO.getUserId()); 			//1	
						
						if(((apiErrorData.containsKey("checkName") ? (String)apiErrorData.get("checkName") : "")).equalsIgnoreCase("false"))
						{
							kycData.add((resultMap.get("firstName") == null ? "" : resultMap.get("firstName")).trim());		//2
							kycData.add((resultMap.get("middleName") == null ? "" : resultMap.get("middleName")).trim());	//3
							kycData.add((resultMap.get("lastName") == null ? "" : resultMap.get("lastName")).trim());		//4
						}
						else
						{
							kycData.add("");	//2
							kycData.add("");	//3
							kycData.add("");	//4
						}
						
						if(((apiErrorData.containsKey("checkDob") ? (String)apiErrorData.get("checkDob") : "")).equalsIgnoreCase("false"))
							kycData.add((resultMap.containsKey("dob") ? resultMap.get("dob") : "").trim());				//5
						else
							kycData.add("");	//5
												
						if(((apiErrorData.containsKey("checkAddress") ? (String)apiErrorData.get("checkAddress") : "")).equalsIgnoreCase("false"))
						{
							if(!"".equals((resultMap.containsKey("address") ? resultMap.get("address") : "").trim()))
								kycData.add((resultMap.containsKey("address") ? resultMap.get("address") : "").trim());		//6
							else
								kycData.add("NA");									//6
						}
						else
							kycData.add("");									//6
						
						if(((apiErrorData.containsKey("checkPostal") ? (String)apiErrorData.get("checkPostal") : "")).equalsIgnoreCase("false"))
						{
							if(!"".equals((resultMap.containsKey("postalCode") ? resultMap.get("postalCode") : "").trim()))
								kycData.add((resultMap.containsKey("postalCode") ? resultMap.get("postalCode") : "").trim());	//7
							else
								kycData.add("NA");								//7
						}
						else
							kycData.add("");									//7
						
						kycData.add((resultMap.containsKey("state") ? resultMap.get("state") : "").trim());	//8
						kycData.add((resultMap.containsKey("city") ? resultMap.get("city") : "").trim());	//9
						
						try
						{
							updKycDetails = usrCntrl.updateNameDetails(kycData);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in updateNameDetails IFRKYC ",  "SingXService.java","syncSingxUaerData_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
						}
					}
				}
				
				errorMessageList.add(apiErrorData);
				
				if(null != apiErrorData && apiErrorData.size() > 0 && null != errorMessageList && errorMessageList.size() > 0)
				{
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorList(errorMessageList);
				}
				else 
				{
					remitAPIResDTO.setStatus("S");
					remitAPIResDTO.setMessage("Data synced successfully.");
				}	
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("errors") == null ? "Something went wrong." : resultMap.get("errors"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO getCustomerStatus(SingxApiRequestDTO singxApiReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
			
		siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkSpaceValueEntered("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.checkStringValue("sendCountry", "sendCountry", singxApiReqDTO.getSendCountry());
		siteValidation.validateLength("sendCountry", "label.common.sendCountry", singxApiReqDTO.getSendCountry(), 2, 2);
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", singxApiReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", singxApiReqDTO.getCustomerId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.getCustomerStatus(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getCustomerStatus ", "SingXService.java","getCustomerStatus_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("onboardedStatus") == null ? "" : resultMap.get("onboardedStatus"));
				
				//if the status is onboarded then no need to verify singx otp
				if("Onboarded".equalsIgnoreCase(resultMap.get("onboardedStatus") == null ? "" : resultMap.get("onboardedStatus")))
				{
					ArrayList apiData = new ArrayList();
					
					apiData.add(singxApiReqDTO.getGroupId());	//0
					apiData.add(singxApiReqDTO.getUserId());	//1
					apiData.add(""); //customerId	2
					apiData.add(""); //senderId	3
					apiData.add("Y"); //isSingXOTPVerified	4
					apiData.add(""); //	5
					apiData.add(""); //	6
					apiData.add(""); //	7
					apiData.add(""); //	8
					apiData.add(""); //	9
					
					SingXIntegrationsController singxCntrl = new SingXIntegrationsController();
					
					int updData = singxCntrl.updateSingxCustomerId(apiData);
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO downloadPdf(SingxApiRequestDTO singxApiReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(singxApiReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(singxApiReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(singxApiReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(singxApiReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(singxApiReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(singxApiReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(singxApiReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(singxApiReqDTO.getRemitRequestId());
			
		siteValidation.checkMandatoryTxtbox("transactionId", "transactionId", singxApiReqDTO.getTransactionId());
		siteValidation.checkSpaceValueEntered("transactionId", "transactionId", singxApiReqDTO.getTransactionId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(singxApiReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "SingXService.java",
					"SiteValidation", null, Logger.WARNING, singxApiReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + singxApiReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		SingXIntegrations singXIntg = new SingXIntegrations();
		
		try 
		{
			resultMap = singXIntg.downloadPdf(singxApiReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling downloadPdf ", "SingXService.java","downloadPdf_service", t, Logger.CRITICAL, singxApiReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("filePath") == null ? "" : resultMap.get("filePath"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Error in getting response.");
		}
		
		return remitAPIResDTO;
	}
}

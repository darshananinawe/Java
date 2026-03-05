package com.api.remitGuru.webapi.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.CrossPayIntegration;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.CrossPayIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.CrossPayIntegrationResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class CrossPayIntegrationService {

	public CrossPayIntegrationResponseDTO getRateExhange(CrossPayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		CrossPayIntegrationResponseDTO remitAPIResDTO = new CrossPayIntegrationResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatorySelectbox("sendCountry", "sendCountry", remitAPIReqDTO.getSendCountry());
		siteValidation.checkSpaceValueEntered("sendCountry", "sendCountry", remitAPIReqDTO.getSendCountry());
		siteValidation.checkStringValue("sendCountry", "sendCountry", remitAPIReqDTO.getSendCountry());
		siteValidation.validateLength("sendCountry", "sendCountry", remitAPIReqDTO.getSendCountry(), 2 ,2);
		
		siteValidation.checkMandatorySelectbox("sendCurrencyCode", "sendCurrencyCode", remitAPIReqDTO.getSendCurrencyCode());
		siteValidation.checkSpaceValueEntered("sendCurrencyCode", "sendCurrencyCode", remitAPIReqDTO.getSendCurrencyCode());
		siteValidation.validateLength("sendCurrencyCode", "sendCurrencyCode", remitAPIReqDTO.getSendCurrencyCode(), 3 ,3);
		
		siteValidation.checkMandatoryTxtbox("recvCountryCode", "recvCountryCode", remitAPIReqDTO.getRecvCountryCode());
		siteValidation.checkSpaceValueEntered("recvCountryCode", "recvCountryCode", remitAPIReqDTO.getRecvCountryCode());
		siteValidation.checkStringValue("recvCountryCode", "recvCountryCode", remitAPIReqDTO.getRecvCountryCode());
		siteValidation.validateLength("recvCountryCode", "recvCountryCode", remitAPIReqDTO.getRecvCountryCode(), 2 ,2);

		siteValidation.checkMandatorySelectbox("recvCurrencyCode", "recvCurrencyCode", remitAPIReqDTO.getRecvCurrencyCode());
		siteValidation.checkSpaceValueEntered("recvCurrencyCode", "recvCurrencyCode", remitAPIReqDTO.getRecvCurrencyCode());
		siteValidation.validateLength("recvCurrencyCode", "recvCurrencyCode", remitAPIReqDTO.getRecvCurrencyCode(), 3 ,3);
		
		siteValidation.checkMandatorySelectbox("serviceType", "serviceType", remitAPIReqDTO.getServiceType());
		siteValidation.checkSpaceValueEntered("serviceType", "serviceType", remitAPIReqDTO.getServiceType());
		
		siteValidation.checkMandatorySelectbox("amount", "amount", remitAPIReqDTO.getAmount());
		siteValidation.checkSpaceValueEntered("amount", "amount", remitAPIReqDTO.getAmount());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "CrossPayIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
	
		Map<String, String> resMap = new HashMap<String, String>();
		CrossPayIntegration crossPayIntg = new CrossPayIntegration();
		
		try
		{
			resMap = crossPayIntg.getExchangeRate(remitAPIReqDTO);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getExchangeRate", "CrossPayIntegrationService.java", "getRateExhange_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(null != resMap && resMap.size() > -1)
		{
			if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{			
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setRate((String)resMap.get("rate") == null ? "" : (String)resMap.get("rate"));
				remitAPIResDTO.setCharges((String)resMap.get("charges") == null ? "" : (String)resMap.get("charges"));
				remitAPIResDTO.setAmount((String)resMap.get("amount") == null ? "" : (String)resMap.get("amount"));
				remitAPIResDTO.setAmountType((String)resMap.get("amountType") == null ? "" : (String)resMap.get("amountType"));
				remitAPIResDTO.setTotalPayInAmount((String)resMap.get("totalPayInAmount") == null ? "" : (String)resMap.get("totalPayInAmount"));				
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
			remitAPIResDTO.setErrorMessage("Technical issue. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO createTransaction(CrossPayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatorySelectbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "CrossPayIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
	
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "CrossPayIntegrationService.java", "createTransaction_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String payinDate = "", senderFirstName = "", senderLastName = "", senderAddress1 = "", senderContactNumber = "", userId = "", senderGender = "", senderDateOfBirth = "", senderContactEmail = "", senderCountryCode = "", senderNationality = "", fromCurrencyCode = "", receiverFirstName = "", receiverLastName = "", receiverAddress1 = "", receiverAddress2 = "", receiverCountryCode = "", sourceOfFunds = "", purposeOfTransfer = "", payoutAmount = "", branchIdentifier = "", receiverAccountNumber = "", toCurrencyCode = "", senderMiddleName = "", senderAddress2 = "", senderPinCode = "", senderCity = "", senderState = "", senderIDType = "", senderIDNumber = "", receiverMiddleName = "", receiverState = "", receiverPinCode = "", receiverNationality = "", receiverDateOfBirth = "", receiverGender = "", bankBranchName = "", bankCode = "", cashPickupAgentName = "", walletProviderName = "", receiverMobileNumber = "", txnRefNo = "", recvNickName = "", receiverType = "I";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			payinDate 			= (temp[4] == null ? "" : temp[4]).trim();
			senderFirstName 	= (temp[160] == null ? "" : temp[160]).trim();
			senderMiddleName 	= (temp[161] == null ? "" : temp[161]).trim();
			senderLastName		= (temp[162] == null ? "" : temp[162]).trim();
			senderAddress1 		= (temp[170] == null ? "" : temp[170]).trim();
			senderAddress2 		= (temp[171] == null ? "" : temp[171]).trim();
			userId				= (temp[53] == null ? "" : temp[53]).trim();
			senderCountryCode	= (temp[5] == null ? "" : temp[5]).trim();
			fromCurrencyCode	= (temp[6] == null ? "" : temp[6]).trim();
			receiverFirstName	= (temp[11] == null ? "" : temp[11]).trim();
			receiverMiddleName	= (temp[12] == null ? "" : temp[12]).trim();
			receiverLastName	= (temp[13] == null ? "" : temp[13]).trim();
			receiverCountryCode	= (temp[24] == null ? "" : temp[24]).trim();
			receiverAddress1	= (temp[14] == null ? "" : temp[14]).trim();
			receiverAddress2	= (temp[69] == null ? "" : (temp[69]+(temp[68] == null ? "" : (", "+temp[68])))).trim();
			purposeOfTransfer	= (temp[189] == null ? "" : temp[189]).trim();
			payoutAmount		= (temp[23] == null ? "" : temp[23]).trim();
			branchIdentifier	= (temp[73] == null ? "" : temp[73]).trim();
			receiverAccountNumber	= (temp[18] == null ? "" : temp[18]).trim();
			toCurrencyCode		= (temp[25] == null ? "" : temp[25]).trim();
			receiverState		= (temp[68] == null ? "" : temp[68]).trim();
			receiverPinCode		= (temp[70] == null ? "" : temp[70]).trim();
			bankBranchName		= (temp[21] == null ? "" : temp[21]).trim();
			receiverMobileNumber= (temp[15] == null ? "" : temp[15]).trim();
			txnRefNo			= (temp[35] == null ? "" : temp[35]).trim();
			recvNickName		= (temp[10] == null ? "" : temp[10]).trim();
			receiverType		= (temp[191] == null ? "" : temp[191]).trim();
		}
		
		SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS+00:00");
		SimpleDateFormat inputFormat  = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		
		if(!"".equals(payinDate))
		{
			try 
			{				
				Date parsedDate = inputFormat.parse(payinDate);
				payinDate		= outputFormat.format(parsedDate);
			} 
			catch(Throwable t)
			{	
				Logger.log("Error while formatting payinDate : " + payinDate, "CrossPayIntegrationService.java", "createTransaction_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
		}
		
		ArrayList userData = new ArrayList();
		RGUserController rgUserCntrl = new RGUserController();
		
		try
		{
			userData = rgUserCntrl.getSenderDetails(remitAPIReqDTO.getGroupId(), "", userId);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getSenderDetails" , "CrossPayIntegrationService.java", "createTransaction_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(userData != null && userData.size() > 0)
		{
			String [] temp = (String []) userData.get(0);
		
			senderContactNumber = (temp[7] == null ? "" : temp[7]).trim();
			senderGender		= (temp[3] == null ? "" : temp[3]).trim();
			senderDateOfBirth	= (temp[4] == null ? "" : temp[4]).trim();
			senderContactEmail	= (temp[5] == null ? "" : temp[5]).trim();
			senderNationality	= (temp[48] == null ? "" : temp[48]).trim();
			sourceOfFunds		= (temp[90] == null ? "" : temp[90]).trim();
			senderPinCode		= (temp[11] == null ? "" : temp[11]).trim();
			senderCity			= (temp[101] == null ? "" : temp[101]).trim();
			senderState			= (temp[100] == null ? "" : temp[100]).trim();
		}
			
		ReceiverController recvCntrl = new ReceiverController();
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<String> recvData = new ArrayList<String>();
		
		recvData.add(remitAPIReqDTO.getGroupId());
		recvData.add(userId);
		recvData.add(""); //loginid
		recvData.add(recvNickName);
		recvData.add(""); // search
		
		try
		{
			result  = recvCntrl.getReceiverDetails(recvData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getReceiverDetails method calling ",  "CrossPayIntegrationService.java", "createTransaction_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(result != null && result.size() > 0)
		{				
			String [] temp	= (String [])result.get(0);
			
			bankCode = (temp[87] == null ? "" : temp[87]).trim();
		}
		
		String timeStamp = new SimpleDateFormat("yyyyMMddhhmmssSSS").format(Calendar.getInstance().getTime());
		
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
		
		if(!"".equals(senderFirstName))
			senderFirstName = encDec.decryptString(senderFirstName);
		
		if(!"".equals(senderLastName))
			senderLastName = encDec.decryptString(senderLastName);
		
		if(!"".equals(senderAddress1))
			senderAddress1 = encDec.decryptString(senderAddress1);
		
		if(!"".equals(senderContactNumber))
			senderContactNumber = encDec.decryptString(senderContactNumber);
		
		if(!"".equals(receiverFirstName))
			receiverFirstName = encDec.decryptString(receiverFirstName);
		
		if(!"".equals(receiverLastName))
			receiverLastName = encDec.decryptString(receiverLastName);
		
		if(!"".equals(receiverAccountNumber))
			receiverAccountNumber = encDec.decryptString(receiverAccountNumber);
		
		if(!"".equals(receiverAddress1))
			receiverAddress1 = encDec.decryptString(receiverAddress1);
		
		if(!"".equals(senderMiddleName))
			senderMiddleName = encDec.decryptString(senderMiddleName);
		
		if(!"".equals(senderAddress2))
			senderAddress2 = encDec.decryptString(senderAddress2);
		
		if(!"".equals(receiverMiddleName))
			receiverMiddleName = encDec.decryptString(receiverMiddleName);
		
		if(!"".equals(receiverMobileNumber))
			receiverMobileNumber = encDec.decryptString(receiverMobileNumber);
		
		if("F".equals(senderGender))
			senderGender = "Female";
		else
			senderGender = "Male";
		
		remitAPIReqDTO.setPayinDate(payinDate);
		//remitAPIReqDTO.setTpTransactionReferenceNumber("XMONIES"+timeStamp);
		remitAPIReqDTO.setTpTransactionReferenceNumber(txnRefNo);
		remitAPIReqDTO.setSenderEntityName("");
		remitAPIReqDTO.setSenderFirstName(senderFirstName);
		remitAPIReqDTO.setSenderLastName(senderLastName);
		remitAPIReqDTO.setSenderAddress1(senderAddress1);
		remitAPIReqDTO.setSenderContactNumber(!"".equals(senderContactNumber) ? ("+"+senderContactNumber) : "");
		remitAPIReqDTO.setSenderGender(senderGender);
		remitAPIReqDTO.setSenderDateOfBirth(senderDateOfBirth);
		remitAPIReqDTO.setSenderContactEmail(senderContactEmail);
		remitAPIReqDTO.setSenderCountryCode(senderCountryCode);
		remitAPIReqDTO.setSenderNationality(senderNationality);
		remitAPIReqDTO.setFromCurrencyCode(fromCurrencyCode);		
		remitAPIReqDTO.setReceiverAddress1(receiverAddress1);
		remitAPIReqDTO.setReceiverAddress2(receiverAddress2);
		remitAPIReqDTO.setReceiverCountryCode(receiverCountryCode);
		remitAPIReqDTO.setSourceOfFunds(sourceOfFunds);
		remitAPIReqDTO.setPurposeOfTransfer(purposeOfTransfer);
		remitAPIReqDTO.setPayoutAmount(payoutAmount);
		remitAPIReqDTO.setBranchIdentifier(branchIdentifier);
		remitAPIReqDTO.setReceiverAccountNumber(receiverAccountNumber);
		remitAPIReqDTO.setToCurrencyCode(toCurrencyCode);
		remitAPIReqDTO.setSenderMiddleName(senderMiddleName);
		remitAPIReqDTO.setSenderAddress2(senderAddress2);
		remitAPIReqDTO.setSenderPinCode(senderPinCode);
		remitAPIReqDTO.setSenderCity(senderCity);
		remitAPIReqDTO.setSenderState(senderState);
		remitAPIReqDTO.setSenderIDType(senderIDType);
		remitAPIReqDTO.setSenderState(senderState);
		remitAPIReqDTO.setSenderIDNumber(senderIDNumber);
		remitAPIReqDTO.setReceiverState(receiverState);
		remitAPIReqDTO.setReceiverPinCode(receiverPinCode);
		remitAPIReqDTO.setReceiverNationality(receiverNationality);
		remitAPIReqDTO.setReceiverDateOfBirth(receiverDateOfBirth);
		remitAPIReqDTO.setReceiverGender(receiverGender);
		remitAPIReqDTO.setBankBranchName(bankBranchName);
		remitAPIReqDTO.setBankCode(bankCode);
		remitAPIReqDTO.setCashPickupAgentName(cashPickupAgentName);
		remitAPIReqDTO.setWalletProviderName(walletProviderName);
		remitAPIReqDTO.setReceiverMobileNumber(!"".equals(receiverMobileNumber) ? ("+"+receiverMobileNumber) : "");
		remitAPIReqDTO.setReceiverType("".equals(receiverType == null ? "" : receiverType) ? "I" : receiverType);
		
		if(null != remitAPIReqDTO.getReceiverType() && "C".equalsIgnoreCase(remitAPIReqDTO.getReceiverType()))
		{
			remitAPIReqDTO.setReceiverEntityName((receiverFirstName+ " " + receiverMiddleName + " " + receiverLastName).replaceAll("\\s+", " ").trim());
			remitAPIReqDTO.setReceiverFirstName("");
			remitAPIReqDTO.setReceiverLastName("");
			remitAPIReqDTO.setReceiverMiddleName("");
		}
		
		if(null != remitAPIReqDTO.getReceiverType() && "I".equalsIgnoreCase(remitAPIReqDTO.getReceiverType()))
		{
			remitAPIReqDTO.setReceiverEntityName("");
			remitAPIReqDTO.setReceiverFirstName(receiverFirstName);
			remitAPIReqDTO.setReceiverLastName(receiverLastName);
			remitAPIReqDTO.setReceiverMiddleName(receiverMiddleName);
		}
						
		Map<String, String> resMap = new HashMap<String, String>();
		CrossPayIntegration crossPayIntg = new CrossPayIntegration();
		
		try
		{
			resMap = crossPayIntg.createTransaction(remitAPIReqDTO);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling createTransaction", "CrossPayIntegrationService.java", "createTransaction_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(null != resMap && resMap.size() > -1)
		{
			if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((String)resMap.get("message") == null ? "" : (String)resMap.get("message"));
				
				ArrayList<String> updTxnData = new ArrayList<String>();
				WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
				
				updTxnData.add(remitAPIReqDTO.getGroupId());//0 groupId
				updTxnData.add("152");//1 Status
				updTxnData.add("15201");//2 SubStatus
				updTxnData.add(remitAPIReqDTO.getRgtn());//3 rgtn
				
				try
				{
					int updateResult = intgCntrl.updateTransactionStatus(updTxnData);
					
					if(updateResult > 0)
					{
						EventHandler eh = new EventHandler();
						
						eh.setGroupId(remitAPIReqDTO.getGroupId());
						eh.setUserId(remitAPIReqDTO.getUserId());
						eh.setRgtn(remitAPIReqDTO.getRgtn());
						
						eh.setEventName("MAIL_TXN_STATUS_152");
						eh.raiseEvent();
						
						eh.setEventName("SMS_TXN_STATUS_152");
						eh.raiseEvent();
					}
				}
				catch(Throwable t1)
				{
					Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData,"CrossPayIntegrationService.java", "createTransaction_service", t1, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage((String)resMap.get("message") == null ? "Something went wrong. Please try again later." : (String)resMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Technical issue. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO transactionEnquiry(CrossPayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatorySelectbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "CrossPayIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
	
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "CrossPayIntegrationService.java", "createTransaction_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String txnRefNo = "";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			txnRefNo = (temp[35] == null ? "" : temp[35]).trim();
			remitAPIReqDTO.setTransactionReferenceNumber((temp[163] == null ? "" : temp[163]).trim());
		}
		
		String timeStamp = new SimpleDateFormat("yyyyMMddhhmmssSSS").format(Calendar.getInstance().getTime());
		//remitAPIReqDTO.setTpTransactionReferenceNumber("XMONIES"+timeStamp);
		remitAPIReqDTO.setTpTransactionReferenceNumber(txnRefNo);
		
		if(null != remitAPIReqDTO.getTransactionReferenceNumber() && !"".equals(remitAPIReqDTO.getTransactionReferenceNumber()))
		{
			Map<String, String> resMap = new HashMap<String, String>();
			CrossPayIntegration crossPayIntg = new CrossPayIntegration();
			
			try
			{
				resMap = crossPayIntg.transactionEnquiry(remitAPIReqDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling transactionEnquiry", "CrossPayIntegrationService.java", "transactionEnquiry_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			if(null != resMap && resMap.size() > -1)
			{
				if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
				{				
					remitAPIResDTO.setStatus("S");
					remitAPIResDTO.setMessage((String)resMap.get("message") == null ? "" : (String)resMap.get("message"));
					remitAPIResDTO.setUserRefIdInfo((String)resMap.get("code") == null ? "" : (String)resMap.get("code"));
				}
				else
				{
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorMessage((String)resMap.get("message") == null ? "Something went wrong. Please try again later." : (String)resMap.get("message"));
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage("Technical issue. Please try again later.");
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Crosspay transaction number not found.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO transactionAuthorized(CrossPayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatorySelectbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
				
		siteValidation.checkMandatorySelectbox("approved", "approved", remitAPIReqDTO.getApproved());
		siteValidation.checkSpaceValueEntered("approved", "approved", remitAPIReqDTO.getApproved());
		
		siteValidation.checkMandatorySelectbox("denied", "denied", remitAPIReqDTO.getDenied());
		siteValidation.checkSpaceValueEntered("denied", "denied", remitAPIReqDTO.getDenied());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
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

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "CrossPayIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
	
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "CrossPayIntegrationService.java", "transactionAuthorized_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setTransactionReferenceNumber((temp[163] == null ? "" : temp[163]).trim());
		}
		
		if(null != remitAPIReqDTO.getTransactionReferenceNumber() && !"".equals(remitAPIReqDTO.getTransactionReferenceNumber()))
		{
			Map<String, String> resMap = new HashMap<String, String>();
			CrossPayIntegration crossPayIntg = new CrossPayIntegration();
			
			try
			{
				resMap = crossPayIntg.transactionAuthorized(remitAPIReqDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling transactionAuthorized", "CrossPayIntegrationService.java", "transactionAuthorized_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			String apiMessage = "";
			
			if(null != resMap && resMap.size() > -1)
			{
				if("S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
				{				
					remitAPIResDTO.setStatus("S");
					remitAPIResDTO.setMessage((String)resMap.get("message") == null ? "" : (String)resMap.get("message"));
					
					apiMessage = ((String)resMap.get("message") == null ? "" : (String)resMap.get("message")).trim();
				}
				else
				{
					apiMessage = ((String)resMap.get("message") == null ? "" : (String)resMap.get("message")).trim();
					
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorMessage((String)resMap.get("message") == null ? "Something went wrong. Please try again later." : (String)resMap.get("message"));
				}
				
				apiMessage = apiMessage.replaceAll("\\s+","").trim().toUpperCase();
				
				if(!"".equals(apiMessage) && ("AUTHORIZED".equalsIgnoreCase(apiMessage) || "TRANSACTIONALREADYAUTHORIZED".equalsIgnoreCase(apiMessage)))
				{
					ArrayList<String> updTxnData = new ArrayList<String>();
					WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
					
					updTxnData.add(remitAPIReqDTO.getGroupId());//0 groupId
					updTxnData.add("154");//1 Status
					updTxnData.add("15401");//2 SubStatus
					updTxnData.add(remitAPIReqDTO.getRgtn());//3 rgtn
					
					try
					{
						int updateResult = intgCntrl.updateTransactionStatus(updTxnData);
						
						if(updateResult > 0)
						{
							EventHandler eh = new EventHandler();
							
							eh.setGroupId(remitAPIReqDTO.getGroupId());
							eh.setUserId(remitAPIReqDTO.getUserId());
							eh.setRgtn(remitAPIReqDTO.getRgtn());
							
							eh.setEventName("MAIL_TXN_STATUS_154");
							eh.raiseEvent();
							
							eh.setEventName("SMS_TXN_STATUS_154");
							eh.raiseEvent();
						}
					}
					catch(Throwable t1)
					{
						Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData,"CrossPayIntegrationService.java", "transactionAuthorized_service", t1, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage("Technical issue. Please try again later.");
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Crosspay transaction number not found.");
		}
		
		return remitAPIResDTO;
	}
}

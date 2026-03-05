package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.Base64Coder;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.BannerRequestDTO;
import com.api.remitGuru.webapi.entity.IntgSimulatorRequestDTO;
import com.api.remitGuru.webapi.entity.IntgSimulatorResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpRequestDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpResponseDTO;
import com.api.remitGuru.webapi.entity.TxnCountRequestDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class Group {

	public UserDataListResponseDTO getBannerList(BannerRequestDTO bannerAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO bannerListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.GroupController grpCntrl = new com.api.remitGuru.web.controller.GroupController();
		ArrayList<Map<String,String>> bannerList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(bannerAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(bannerAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(bannerAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(bannerAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", bannerAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", bannerAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", bannerAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", bannerAPIReqDto.getCountryCode(), 2 ,2);
	
		siteValidation.validateNickName("position", "label.common.position", bannerAPIReqDto.getPosition());
		siteValidation.validateLength("position", "label.common.position", bannerAPIReqDto.getPosition(), 1 ,30);			
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_User.java", "SiteValidation", null, Logger.WARNING, bannerAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+bannerAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(bannerAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
				
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		bannerListRespDTO.setRequestId(bannerAPIReqDto.getRequestId());
		bannerListRespDTO.setResponseType(bannerAPIReqDto.getRequestType());
		bannerListRespDTO.setGroupId(bannerAPIReqDto.getGroupId());
		bannerListRespDTO.setResponseId(bannerAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntrl.getBannerList(bannerAPIReqDto.getGroupId(), bannerAPIReqDto.getCountryCode(), bannerAPIReqDto.getPosition());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, bannerAPIReqDto.getGroupId());
		}

		Logger.log( "result : " + result.size(), "API_Country.java","CountryEP", null, Logger.INFO , bannerAPIReqDto.getGroupId());

		
		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> banner = new HashMap<String, String>();
				banner.put("countryCode", temp[0]);
				banner.put("filePath", temp[1]);
				banner.put("header", temp[2] == null ? "" : temp[2]);
				banner.put("subHeader", temp[3] == null ? "" : temp[3]);
				banner.put("bannerDesc", temp[4] == null ? "" : temp[4]);
				banner.put("displayOrder",  temp[5]);
				banner.put("position",  temp[6]);
				
				bannerList.add(banner);
			}
           	
			bannerListRespDTO.setHasNext("0");
			bannerListRespDTO.setResponseData(bannerList);
			bannerListRespDTO.setStatus("S");
			bannerListRespDTO.setMessage("Success");
		}
		else
		{
			bannerListRespDTO.setErrorCode("4003");
			bannerListRespDTO.setErrorMessage("No Records Found");
			bannerListRespDTO.setStatus("F");
		}
		
		return bannerListRespDTO;
	}

	public UserDataListResponseDTO getTickerData(BannerRequestDTO bannerAPIReqDto) throws Throwable{

		UserDataListResponseDTO bannerListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.GroupController grpCntrl = new com.api.remitGuru.web.controller.GroupController();
		ArrayList<Map<String,String>> bannerList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(bannerAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(bannerAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(bannerAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(bannerAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", bannerAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", bannerAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", bannerAPIReqDto.getCountryCode(), 2 ,2);		
		
		siteValidation.validateNickName("position", "label.common.position", bannerAPIReqDto.getPosition());
		siteValidation.validateLength("position", "label.common.position", bannerAPIReqDto.getPosition(), 1 ,30);		
			
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_User.java", "SiteValidation", null, Logger.WARNING, bannerAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+bannerAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(bannerAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		bannerListRespDTO.setRequestId(bannerAPIReqDto.getRequestId());
		bannerListRespDTO.setResponseType(bannerAPIReqDto.getRequestType());
		bannerListRespDTO.setGroupId(bannerAPIReqDto.getGroupId());
		bannerListRespDTO.setResponseId(bannerAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntrl.getTickerData(bannerAPIReqDto.getGroupId(), bannerAPIReqDto.getCountryCode(), bannerAPIReqDto.getPosition());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getTickerData()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, bannerAPIReqDto.getGroupId());
		}

		Logger.log( "result : " + result.size(), "API_Country.java","CountryEP", null, Logger.INFO , bannerAPIReqDto.getGroupId());

		
		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> banner = new HashMap<String, String>();
				banner.put("countryCode", temp[0]);				
				banner.put("displayOrder", ""+(i+1));
				banner.put("message",  temp[1]);
				banner.put("position",  temp[2]);
				
				if("RXM".equals(bannerAPIReqDto.getGroupId()))
					banner.put("messagType",  temp[7]);
				
				bannerList.add(banner);
			}
           	
			bannerListRespDTO.setHasNext("0");
			bannerListRespDTO.setResponseData(bannerList);
			bannerListRespDTO.setStatus("S");
			bannerListRespDTO.setMessage("Success");
		}
		else
		{
			bannerListRespDTO.setErrorCode("4003");
			bannerListRespDTO.setErrorMessage("No Records Found");
			bannerListRespDTO.setStatus("F");
		}
		
		return bannerListRespDTO;
	}
	
	public IntgSimulatorResponseDTO getIntegrationSimulatedResponse(IntgSimulatorRequestDTO intgSimReqDto) throws Throwable {

		IntgSimulatorResponseDTO intgSimRespDTO = new IntgSimulatorResponseDTO();
		com.api.remitGuru.web.controller.IntegrationsController intgCntrl = new com.api.remitGuru.web.controller.IntegrationsController();
		ArrayList<Map<String,String>> bannerList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String apiSimResponse = "";
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(intgSimReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(intgSimReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(intgSimReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(intgSimReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", intgSimReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", intgSimReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("intgName", "intgName", intgSimReqDto.getIntgName());
		siteValidation.checkSpaceValueEntered("intgName", "intgName", intgSimReqDto.getIntgName());
		siteValidation.validateLength("intgName", "intgName", intgSimReqDto.getIntgName(),1,100);
		
		if(null != intgSimReqDto.getIntgRequest() && !"".equals(intgSimReqDto.getIntgRequest())) {
			siteValidation.checkMandatoryTxtbox("intgRequest", "intgRequest", intgSimReqDto.getIntgRequest());
		}
	
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_User.java", "SiteValidation", null, Logger.WARNING, intgSimReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+intgSimReqDto.getGroupId(),SQLRepository.getDBLanguage(intgSimReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		intgSimRespDTO.setRequestId(intgSimReqDto.getRequestId());
		intgSimRespDTO.setResponseType(intgSimReqDto.getRequestType());
		intgSimRespDTO.setGroupId(intgSimReqDto.getGroupId());
		intgSimRespDTO.setResponseId(intgSimReqDto.getRemitRequestId());
		
		try
		{
			apiSimResponse = intgCntrl.getApiSimulatorResponse(intgSimReqDto.getGroupId(), intgSimReqDto.getIntgName());
			apiSimResponse = new Base64Coder().encodeString(apiSimResponse);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getTickerData()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, intgSimReqDto.getGroupId());
		}

		Logger.log( "result : " + result.size(), "API_Country.java","CountryEP", null, Logger.INFO , intgSimReqDto.getGroupId());

		
		if(null != apiSimResponse && !"".equals(apiSimResponse))
		{	
			intgSimRespDTO.setIntgResponse(apiSimResponse);
			intgSimRespDTO.setStatus("S");
			intgSimRespDTO.setMessage("Success");
		}
		else
		{
			intgSimRespDTO.setErrorCode("4003");
			intgSimRespDTO.setErrorMessage("No Records Found");
			intgSimRespDTO.setStatus("F");
		}
		
		return intgSimRespDTO;
	}
	
	public UserDataListResponseDTO getOTPData(RemitAPIRequestDTO remitAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO otpListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.GroupController grpCntrl = new com.api.remitGuru.web.controller.GroupController();
		ArrayList<Map<String,String>> otpList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());	

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_User.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
				
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		otpListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		otpListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		otpListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		otpListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntrl.getOTPData(remitAPIReqDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		Logger.log( "result : " + result.size(), "API_Country.java","CountryEP", null, Logger.INFO , remitAPIReqDto.getGroupId());

		
		if(result != null && result.size() > 0)
		{	
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> otpData = new HashMap<String, String>();
				otpData.put("UserId", temp[9] == null ? "" : temp[9]);
				otpData.put("MobileNo", temp[10] == null ? "" : temp[10]);
				otpData.put("EmailId", temp[11] == null ? "" : temp[11]);
				otpData.put("OTP", base64.decodeString(temp[1] == null ? "" : temp[1]));
				otpData.put("CreatedDate", temp[7] == null ? "" : temp[7]);
				otpData.put("ValidUpto",  temp[2] == null ? "" : temp[2]);
				otpData.put("NoofAttempt",  temp[3] == null ? "" : temp[3]);
				otpData.put("Status",  temp[4] == null ? "" : temp[4]);
				otpData.put("SendFlag",  temp[6] == null ? "" : temp[6]);
				
				otpList.add(otpData);
			}
           	
			otpListRespDTO.setHasNext("0");
			otpListRespDTO.setResponseData(otpList);
			otpListRespDTO.setStatus("S");
			otpListRespDTO.setMessage("Success");
		}
		else
		{
			otpListRespDTO.setErrorCode("4003");
			otpListRespDTO.setErrorMessage("No Records Found");
			otpListRespDTO.setStatus("F");
		}
		
		return otpListRespDTO;
	}
	
	

	public VerifyOtpResponseDTO verifyCaptchaToken(VerifyOtpRequestDTO requestDto) throws Throwable{
		
		VerifyOtpResponseDTO responseDTO = new VerifyOtpResponseDTO();
		 
		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("verificationToken", "verificationToken", requestDto.getVerificationToken());
		siteValidation.checkSpaceValueEntered("verificationToken", "verificationToken", requestDto.getVerificationToken());
		
		 
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Group.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),SQLRepository.getDBLanguage(requestDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
			 
		
		ArrayList<String> userData = new ArrayList<>();
		userData.add(requestDto.getGroupId());
		userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());
		userData.add(requestDto.getVerificationToken() == null ? "" : requestDto.getVerificationToken());
		
		String status = "failed", verifiedToken = "",loginId = "";
		
		ArrayList resultData = new ArrayList<>();
		try {
			com.api.remitGuru.web.controller.GroupController grpCntrl = new com.api.remitGuru.web.controller.GroupController();
			resultData = grpCntrl.verifyCaptchaToken(userData);
		} catch (Throwable t) {
			Logger.log("Error in verifyCaptchaToken ", "Group.java", "verifyCaptchaToken", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		if(null != resultData  && resultData.size() > 0)
		{
			status = (String) resultData.get(0);
		}

		if ("failed".equalsIgnoreCase(status)) {
			responseDTO.setErrorCode("9012");
			responseDTO.setErrorMessage("Error in verifying captcha Token");
			responseDTO.setStatus("F");
		} else {
			responseDTO.setVerifiedToken(verifiedToken);
			responseDTO.setMessage("Token verified Successfully"); 
			responseDTO.setStatus("S");
		}

		return responseDTO;
	}
	
	public UserDataListResponseDTO getTxnCount(TxnCountRequestDTO txnCountAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO txnCountListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.GroupController grpCntrl = new com.api.remitGuru.web.controller.GroupController();
		ArrayList<Map<String,String>> bannerList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(txnCountAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(txnCountAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(txnCountAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(txnCountAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("dateFrom", "label.common.dateFrom", txnCountAPIReqDto.getDateFrom());
		siteValidation.checkSpaceValueEntered("dateFrom", "label.common.dateFrom", txnCountAPIReqDto.getDateFrom());
		siteValidation.validateLength("dateFrom", "label.common.dateFrom", txnCountAPIReqDto.getDateFrom(), 8 ,10);	
		
		siteValidation.checkMandatoryTxtbox("dateTo", "label.common.dateTo", txnCountAPIReqDto.getDateTo());
		siteValidation.checkSpaceValueEntered("dateTo", "label.common.dateTo", txnCountAPIReqDto.getDateTo());
		siteValidation.validateLength("dateTo", "label.common.dateTo", txnCountAPIReqDto.getDateTo(), 8 ,10);	
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_User.java", "SiteValidation", null, Logger.WARNING, txnCountAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+txnCountAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(txnCountAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
				
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		txnCountListRespDTO.setRequestId(txnCountAPIReqDto.getRequestId());
		txnCountListRespDTO.setResponseType(txnCountAPIReqDto.getRequestType());
		txnCountListRespDTO.setGroupId(txnCountAPIReqDto.getGroupId());
		txnCountListRespDTO.setResponseId(txnCountAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntrl.getTxnCount(txnCountAPIReqDto.getGroupId(), txnCountAPIReqDto.getDateFrom(), txnCountAPIReqDto.getDateTo());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getTxnCount()  ", "API_Group.java","Group", t, Logger.CRITICAL, txnCountAPIReqDto.getGroupId());
		}

		Logger.log( "result : " + result.size(), "API_Group.java","Group", null, Logger.INFO , txnCountAPIReqDto.getGroupId());

		
		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> txnCount = new HashMap<String, String>();
				txnCount.put("Booking Month", temp[0]);
				txnCount.put("Transaction Description", temp[1]);
				txnCount.put("Total Count", temp[2] == null ? "" : temp[2]);
				txnCount.put("Total Amount", temp[3] == null ? "" : temp[3]);
				
				bannerList.add(txnCount);
			}
           	
			txnCountListRespDTO.setHasNext("0");
			txnCountListRespDTO.setResponseData(bannerList);
			txnCountListRespDTO.setStatus("S");
			txnCountListRespDTO.setMessage("Success");
		}
		else
		{
			txnCountListRespDTO.setErrorCode("4003");
			txnCountListRespDTO.setErrorMessage("No Records Found");
			txnCountListRespDTO.setStatus("F");
		}
		
		return txnCountListRespDTO;
	}
}

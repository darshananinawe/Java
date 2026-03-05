package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AccountController;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.webapi.entity.AccountTypeRequestDTO;
import com.api.remitGuru.webapi.entity.BankBranchRequestDTO;
import com.api.remitGuru.webapi.entity.BusinessRequestDTO;
import com.api.remitGuru.webapi.entity.CityRequestDTO;
import com.api.remitGuru.webapi.entity.CompanyDocumentUploadListRequestDTO;
import com.api.remitGuru.webapi.entity.IndustryListRequestDTO;
import com.api.remitGuru.webapi.entity.IndustrySubTypeListRequestDTO;
import com.api.remitGuru.webapi.entity.RecvCountryRequestDTO;
import com.api.remitGuru.webapi.entity.RecvCurrRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.StateRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class Country {
	
	static String ACTIVE_VIAMERICAS = EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS");
	
	public UserDataListResponseDTO getSendingCountryList(StateRequestDTO stateAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		countryListRespDTO.setRequestId(stateAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(stateAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(stateAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(stateAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(stateAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(stateAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(stateAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(stateAPIReqDto.getRemitRequestId());	
		
		if (null != stateAPIReqDto.getKeyword() && !("").equals(stateAPIReqDto.getKeyword()))
		{
			siteValidation.validateCityState("keyword", "keyword", stateAPIReqDto.getKeyword());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, stateAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+stateAPIReqDto.getGroupId(), SQLRepository.getDBLanguage(stateAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		ArrayList<String[]> resultLocation = new ArrayList<String[]>();
		try
		{
			//result  = cntCntrl.getSendingCountryList(remitAPIReqDto.getGroupId());
			
			
			if(stateAPIReqDto.getGroupId().equals("ALN"))
				result  = cntCntrl.getGroupCountryCurrency(stateAPIReqDto.getGroupId(),stateAPIReqDto.getKeyword());
			else
				result  = cntCntrl.getAllCountryList(stateAPIReqDto.getGroupId(),stateAPIReqDto.getKeyword());
				
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getSendingCountryList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
		   

			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
					
				Map<String, String> country = new HashMap<String, String>();
				country.put("sendCountry", temp[0]);					
				country.put("countryName", temp[1]);
				country.put("countryRefCode", temp[4]);
				if(!stateAPIReqDto.getGroupId().equals("ALN"))
				{
					country.put("displayOrder", ""+(i+1));
				}
				else
				{
					country.put("displayOrder", ""+temp[7]);
					country.put("currencyCode", ""+temp[5]);
					country.put("currency", ""+temp[6]);
				}
				if(stateAPIReqDto.getGroupId().equals("ALN"))
				{
					resultLocation= cntCntrl.getCountryLocationData(stateAPIReqDto.getGroupId(),temp[0]);
					if(resultLocation != null && resultLocation.size() > 0)
					{	
						 StringBuilder locationValues = new StringBuilder();

						for(int j=0;j<resultLocation.size();j++)
							{
								String [] tempLocation	= (String [])resultLocation.get(j);	

								locationValues.append(tempLocation[0]);
								 if (j < resultLocation.size() - 1) {
									 locationValues.append(", ");
			                        }
						
							}
						country.put("location", ""+locationValues);
					}
				}
				cntCurList.add(country);	
			}
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntCurList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		return countryListRespDTO;
	}
 
	public UserDataListResponseDTO getActiveGroupCountryCurrency(RemitAPIRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.GroupCountryCurrencyController grpCntCurCntrl = new com.api.remitGuru.web.controller.GroupCountryCurrencyController();
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		countryListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		if("HDFC".equals(remitAPIReqDto.getGroupId()))
		{
			Logger.log("In getActiveGroupCountryCurrency() before sitevalidation", "Country.java","Country", null, Logger.INFO, remitAPIReqDto.getGroupId());
		}
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());	
		
		if(remitAPIReqDto.getSendCountry()!=null && !"".equals(remitAPIReqDto.getSendCountry()))
		{
			siteValidation.checkMandatoryTxtbox("sendCountry", "label.common.sendCountry", remitAPIReqDto.getSendCountry());
			siteValidation.checkStringValue("sendCountry", "label.common.sendCountry", remitAPIReqDto.getSendCountry());
			siteValidation.validateLength("sendCountry", "label.common.sendCountry", remitAPIReqDto.getSendCountry(), 2 ,2);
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
					
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
						
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}		
		
		
		if("HDFC".equals(remitAPIReqDto.getGroupId()))
		{
			Logger.log("In getActiveGroupCountryCurrency() before calling actual method for sendcountry :"+remitAPIReqDto.getSendCountry(), "Country.java","Country", null, Logger.INFO, remitAPIReqDto.getGroupId());
		}
		try
		{
			if(remitAPIReqDto.getSendCountry()!=null && !"".equals(remitAPIReqDto.getSendCountry()))
				result  = grpCntCurCntrl.getActiveCountryWiseGroupCountryCurrency(remitAPIReqDto.getGroupId(),remitAPIReqDto.getSendCountry());
			else
				result  = grpCntCurCntrl.getActiveGroupCountryCurrency(remitAPIReqDto.getGroupId());
			
			if("HDFC".equals(remitAPIReqDto.getGroupId()))
			{
				Logger.log("In getActiveGroupCountryCurrency() result :"+result, "Country.java","Country", null, Logger.INFO, remitAPIReqDto.getGroupId());
			}
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getActiveGroupCountryCurrency()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);
				
				if(temp[6].equals("Y")) {
					
					Map<String, String> country = new HashMap<String, String>();
					country.put("sendCountry", temp[2]);
					country.put("sendCurrency", temp[4]);
					//country.put("recvCountry", "IN-INR");
					country.put("countryName", temp[3]);
					country.put("displayOrder", ""+(i+1));
					country.put("isoCountrycode", temp[8]);
					cntCurList.add(country);
				}
			}
			
			if("HDFC".equals(remitAPIReqDto.getGroupId()))
			{
				Logger.log("In getActiveGroupCountryCurrency() cntCurList :"+cntCurList, "Country.java","Country", null, Logger.INFO, remitAPIReqDto.getGroupId());
			}
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntCurList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		if("HDFC".equals(remitAPIReqDto.getGroupId()))
		{
			Logger.log("In getActiveGroupCountryCurrency() before return countryListRespDTO object:"+countryListRespDTO.toString(), "Country.java","Country", null, Logger.INFO, remitAPIReqDto.getGroupId());
		}
		
		return countryListRespDTO;
	}
	
	
	public UserDataListResponseDTO getState(StateRequestDTO stateAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO stateListRespDTO = new UserDataListResponseDTO();
		CountryController cntCntrl = new CountryController();
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		stateListRespDTO.setRequestId(stateAPIReqDto.getRequestId());
		stateListRespDTO.setResponseType(stateAPIReqDto.getRequestType());
		stateListRespDTO.setGroupId(stateAPIReqDto.getGroupId());
		stateListRespDTO.setResponseId(stateAPIReqDto.getRemitRequestId());
		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(stateAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(stateAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(stateAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(stateAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode(), 2 ,2);
		
		if (null != stateAPIReqDto.getKeyword() && !("").equals(stateAPIReqDto.getKeyword()))
		{
			siteValidation.checkSpaceValueEntered("keyword", "keyword", stateAPIReqDto.getKeyword());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, stateAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+stateAPIReqDto.getGroupId(), SQLRepository.getDBLanguage(stateAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		ArrayList stateData = new ArrayList();
		
		stateData.add(stateAPIReqDto.getGroupId() == null ? ""  : stateAPIReqDto.getGroupId());
		stateData.add(stateAPIReqDto.getCountryCode() == null ? ""  : stateAPIReqDto.getCountryCode());
		stateData.add(stateAPIReqDto.getKeyword() == null ? ""  : stateAPIReqDto.getKeyword());
		
		try
		{
			result  = cntCntrl.getStateDetails(stateData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getStateDetails()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> country = new HashMap<String, String>();
				country.put("state", temp[1] == null  ? "" : temp[1].trim().toUpperCase());
				country.put("stateCode", temp[2] == null  ? "" : temp[2].trim().toUpperCase());
				country.put("isActive", temp[3] == null  ? "" : temp[3].trim().toUpperCase());
				country.put("stateCode1", temp[4] == null  ? "" : temp[4].trim());
				country.put("stateCode2", temp[5] == null  ? "" : temp[5].trim());
				
				cntCurList.add(country);				
			}
           	
			stateListRespDTO.setHasNext("0");
			stateListRespDTO.setResponseData(cntCurList);
			stateListRespDTO.setStatus("S");
			stateListRespDTO.setMessage("Success");
		}
		else
		{
			stateListRespDTO.setErrorCode("4003");
			stateListRespDTO.setErrorMessage("No Records Found");
			stateListRespDTO.setStatus("F");
		}
		
		return stateListRespDTO;
	}
	
	public UserDataListResponseDTO getStateCity(CityRequestDTO cityAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO cityListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> cityList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		cityListRespDTO.setRequestId(cityAPIReqDto.getRequestId());
		cityListRespDTO.setResponseType(cityAPIReqDto.getRequestType());
		cityListRespDTO.setGroupId(cityAPIReqDto.getGroupId());
		cityListRespDTO.setResponseId(cityAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(cityAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(cityAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(cityAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(cityAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", cityAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", cityAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", cityAPIReqDto.getCountryCode(), 2 ,2);
		
		//siteValidation.checkMandatoryTxtbox("stateCode", "label.common.stateCode", cityAPIReqDto.getStateCode());
		siteValidation.validateCityState("stateCode", "label.common.stateCode", cityAPIReqDto.getStateCode());
		
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, cityAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+cityAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(cityAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		try
		{
			result  = cntCntrl.getActiveCityList(cityAPIReqDto.getCountryCode(), cityAPIReqDto.getStateCode() == null ? "" : cityAPIReqDto.getStateCode(), cityAPIReqDto.getGroupId(),cityAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getActiveCityList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, cityAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> city = new HashMap<String, String>();
				city.put("city", temp[0] == null  ? "" : temp[0].trim().toUpperCase());
				city.put("cityCode", temp[1] == null  ? "" : temp[1].trim().toUpperCase());
				city.put("cityCode2", temp[2] == null  ? "" : temp[2].trim().toUpperCase());
				cityList.add(city);				
			}
           	
			cityListRespDTO.setHasNext("0");
			cityListRespDTO.setResponseData(cityList);
			cityListRespDTO.setStatus("S");
			cityListRespDTO.setMessage("Success");
		}
		else
		{
			cityListRespDTO.setErrorCode("4003");
			cityListRespDTO.setErrorMessage("No Records Found");
			cityListRespDTO.setStatus("F");
		}
		
		return cityListRespDTO;
	}


	public UserDataListResponseDTO countryPhoneCode(UserDataListRequestDTO remitAPIReqDto) {

		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		ArrayList<Map<String,String>> cntPhoneList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		countryListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntCntrl.getCountryPhoneCode(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getCountryPhoneCode()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> countryPhoneList = new HashMap<String, String>();
				countryPhoneList.put("countryPhoneCode", temp[0]);
				countryPhoneList.put("countryName", temp[1]);
				countryPhoneList.put("countryCode", temp[2]);
				countryPhoneList.put("timeZone", temp[3]);
				countryPhoneList.put("displayOrder", temp[6]);
				countryPhoneList.put("isoCountryCode", temp[4]);
				countryPhoneList.put("showPhoneCode", temp[7]);
				countryPhoneList.put("minMobileNo", temp[8]);
				countryPhoneList.put("maxMobileNo", temp[9]);
				countryPhoneList.put("minSizePhoneNo", temp[10]);
				countryPhoneList.put("maxSizePhoneNo", temp[11]);
				countryPhoneList.put("minSizePostCode", temp[12]);
				countryPhoneList.put("maxSizePostCode", temp[13]);
				countryPhoneList.put("postCodeConditon", temp[14]);
				
				
				cntPhoneList.add(countryPhoneList);
				
			}
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntPhoneList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		return countryListRespDTO;
	}

	public UserDataListResponseDTO countryDetail(UserDataListRequestDTO remitAPIReqDto) throws Throwable {

		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		ArrayList<Map<String,String>> cntDetailList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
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
		
		if(remitAPIReqDto.getCountryCode() != null && !remitAPIReqDto.getCountryCode().equals(""))
		{
			siteValidation.checkStringValue("countryCode", "countryCode", remitAPIReqDto.getCountryCode());
			siteValidation.validateLength("countryCode", "countryCode", remitAPIReqDto.getCountryCode(),2,2);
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
				
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, countryListRespDTO.getGroupId());
				
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(countryListRespDTO.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		
		countryListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntCntrl.getCountryDetail(remitAPIReqDto.getGroupId(),remitAPIReqDto.getCountryCode() == null ? "" : remitAPIReqDto.getCountryCode());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getCountryPhoneCode()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> countryDetailList = new HashMap<String, String>();
				countryDetailList.put("countryPhoneCode", temp[0]);
				countryDetailList.put("countryName", temp[1]);
				countryDetailList.put("countryCode", temp[2]);
				countryDetailList.put("timeZone", temp[3]);
				countryDetailList.put("displayOrder", temp[6]);
				countryDetailList.put("isoCountryCode", temp[4]);
				countryDetailList.put("showPhoneCode", temp[7]);
				countryDetailList.put("minMobileNo", temp[8]);
				countryDetailList.put("maxMobileNo", temp[9]);
				countryDetailList.put("minSizePhoneNo", temp[10]);
				countryDetailList.put("maxSizePhoneNo", temp[11]);
				countryDetailList.put("minSizePostCode", temp[12]);
				countryDetailList.put("maxSizePostCode", temp[13]);
				countryDetailList.put("postCodeConditon", temp[14]);
				
				
				cntDetailList.add(countryDetailList);
				
			}
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntDetailList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		return countryListRespDTO;
	}
	
	public UserDataListResponseDTO getNationalityList(UserDataListRequestDTO remitAPIReqDto) throws Throwable {

		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		ArrayList<Map<String,String>> cntPhoneList = new ArrayList<>();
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
		
		//siteValidation.checkStringValue("requestType", "label.common.requestType",remitAPIReqDto.getRequestType());
		//siteValidation.checkStringValue("channelId", "label.common.channelId",remitAPIReqDto.getChannelId());
		//siteValidation.checkStringValue("clientId", "label.common.clientId",remitAPIReqDto.getClientId());
		//siteValidation.checkStringValue("groupId", "label.common.groupId",remitAPIReqDto.getGroupId());
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//****************** Verify Data in requestHandlerDataObject ******************
		
		countryListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntCntrl.getNationalityList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getNationalityList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> countryPhoneList = new HashMap<String, String>();
				countryPhoneList.put("nationality", temp[2]);
				countryPhoneList.put("country", temp[0]);
				countryPhoneList.put("countryCode", temp[1]);
				countryPhoneList.put("displayOrder",""+(i+1));
				
				if("SCB".equalsIgnoreCase(remitAPIReqDto.getGroupId()))
				{
					countryPhoneList.put("postCodeConditon", (temp[6] == null ? "" : temp[6]).trim());
					countryPhoneList.put("minSizePostCode", (temp[7] == null ? "" : temp[7]).trim());
					countryPhoneList.put("maxSizePostCode", (temp[8] == null ? "" : temp[8]).trim());
				}
				
				cntPhoneList.add(countryPhoneList);				
			}
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntPhoneList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		return countryListRespDTO;
	}
	public UserDataListResponseDTO getGroupCurrencyReceivingList(RecvCurrRequestDTO remitAPIReqDto) throws Throwable {

		UserDataListResponseDTO currencyListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.GroupCountryCurrencyController grpCntCurCntrl = new com.api.remitGuru.web.controller.GroupCountryCurrencyController();
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		currencyListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		currencyListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		currencyListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		currencyListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());	
		
		if("FAB".equalsIgnoreCase(remitAPIReqDto.getGroupId()))
		{
			siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry", remitAPIReqDto.getSendCountry());
			siteValidation.checkStringValue("sendCountry", "sendCountry", remitAPIReqDto.getSendCountry());
			siteValidation.validateLength("sendCountry", "sendCountry", remitAPIReqDto.getSendCountry(), 2 ,2);
			
			if(!"".equals(remitAPIReqDto.getSendCurrency()) && null != remitAPIReqDto.getSendCurrency())
			{
				siteValidation.validateLength("sendCurrency", "sendCurrency", remitAPIReqDto.getSendCurrency(), 3 ,3);
				siteValidation.checkStringValue("sendCurrency", "sendCurrency", remitAPIReqDto.getSendCurrency());
			}
			
			siteValidation.checkMandatoryTxtbox("gcifId", "gcifId", remitAPIReqDto.getgCifId());
			//siteValidation.checkNumberValue("gcifId", "gcifId", remitAPIReqDto.getgCifId());
			
			siteValidation.checkMandatoryTxtbox("cifId", "cifId", remitAPIReqDto.getCifId());
			//siteValidation.checkNumberValue("cifId", "cifId", remitAPIReqDto.getCifId());
			
			siteValidation.checkMandatoryTxtbox("recvCountry", "recvCountry", remitAPIReqDto.getRecvCountry());
			siteValidation.checkStringValue("recvCountry", "recvCountry", remitAPIReqDto.getRecvCountry());
			siteValidation.validateLength("recvCountry", "recvCountry", remitAPIReqDto.getRecvCountry(), 2 ,2);
			
			siteValidation.checkMandatoryTxtbox("recvModeCode", "recvModeCode", remitAPIReqDto.getRecvModeCode());
			siteValidation.checkStringValue("recvModeCode", "recvModeCode", remitAPIReqDto.getRecvModeCode());
			siteValidation.validateLength("recvModeCode", "recvModeCode", remitAPIReqDto.getRecvModeCode(), 2 ,2);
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, currencyListRespDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(currencyListRespDTO.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		try
		{
				result  = grpCntCurCntrl.getActiveGroupRecvCountryCurrency(remitAPIReqDto.getGroupId(), remitAPIReqDto.getSendCountry(),remitAPIReqDto.getgCifId(),remitAPIReqDto.getCifId(),remitAPIReqDto.getChannelId(),remitAPIReqDto.getRecvCountry());
				Logger.log("\n after recvCurrencyLists :-  "+remitAPIReqDto.getgCifId()+"\n remitAPIReqDto : "+remitAPIReqDto.getCifId()+"\n result : "+result.size(), "Country.java", "CurrencyFAB", null, Logger.INFO, remitAPIReqDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getActiveGroupRecvCountryCurrency()  ", "API_Country.java","CurrencyFAB", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);
				
				if(temp[6].equals("Y")) {
					
					
					Map<String, String> currency = new HashMap<String, String>();				
					if("FAB".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
						
						currency.put("recvCurrency", temp[4]);
						currency.put("recvCurrencyName", temp[5]);
						
						Logger.log("\n Inside Check Before Put recvCurrencyName :-  "+temp[4], "Country.java", "CurrencyFAB", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
					}
					cntCurList.add(currency);
								
				}				
			}
			
			currencyListRespDTO.setHasNext("0");
			currencyListRespDTO.setResponseData(cntCurList);
			currencyListRespDTO.setStatus("S");
			currencyListRespDTO.setMessage("Success");
		}
		else
		{
			currencyListRespDTO.setErrorCode("4003");
			currencyListRespDTO.setErrorMessage("No Records Found");
			currencyListRespDTO.setStatus("F");
		}
		
		return currencyListRespDTO;
	}
	public UserDataListResponseDTO getGroupCountryCurrencyReceivingList(RecvCountryRequestDTO remitAPIReqDto) throws Throwable {

		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.GroupCountryCurrencyController grpCntCurCntrl = new com.api.remitGuru.web.controller.GroupCountryCurrencyController();
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		countryListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry", remitAPIReqDto.getSendCountry());
		siteValidation.checkStringValue("sendCountry", "sendCountry", remitAPIReqDto.getSendCountry());
		siteValidation.validateLength("sendCountry", "sendCountry", remitAPIReqDto.getSendCountry(), 2 ,2);
		
		if("ALN".equalsIgnoreCase(remitAPIReqDto.getGroupId()))
		{
			siteValidation.checkMandatoryTxtbox("agencyId", "agencyId", remitAPIReqDto.getAgencyId());
			siteValidation.checkNumberValue("agencyId", "agencyId", remitAPIReqDto.getAgencyId());
			siteValidation.checkMandatoryTxtbox("branchId", "branchId", remitAPIReqDto.getBranchId());
			siteValidation.checkNumberValue("branchId", "branchId", remitAPIReqDto.getBranchId());
			
			siteValidation.checkMandatoryTxtbox("sendCurrency", "sendCurrency", remitAPIReqDto.getSendCurrency());
			siteValidation.validateLength("sendCurrency", "sendCurrency", remitAPIReqDto.getSendCurrency(), 3 ,3);
			siteValidation.checkStringValue("sendCurrency", "sendCurrency", remitAPIReqDto.getSendCurrency());
			siteValidation.checkMandatoryTxtbox("roleId", "roleId", remitAPIReqDto.getRoleId());	
		}
		if("FAB".equalsIgnoreCase(remitAPIReqDto.getGroupId()))
		{
			siteValidation.checkMandatoryTxtbox("gcifId", "gcifId", remitAPIReqDto.getgCifId());
			//siteValidation.checkNumberValue("gcifId", "gcifId", remitAPIReqDto.getgCifId());	
			siteValidation.checkMandatoryTxtbox("cifId", "cifId", remitAPIReqDto.getCifId());
			//siteValidation.checkNumberValue("cifId", "cifId", remitAPIReqDto.getCifId());	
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, countryListRespDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(countryListRespDTO.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		if("ALN".equalsIgnoreCase(remitAPIReqDto.getGroupId()))
		{
			// *** Start of Check for Active agency
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			try
			{			
				result  = txnQueryCntrl.getTLRAgencyForActiveCheck(remitAPIReqDto.getGroupId(),remitAPIReqDto.getUserId());	
				Logger.log("\n After recvCountryLists :- getUserId  "+remitAPIReqDto.getUserId(), "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 			
				
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getActiveGroupRecvCountryCurrency()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}
			
			String TLRUserAgencyId = "" , isAgencyActive = "" , isUserActive = "" , isAgencyLocked = "", isUserLocked = "", branchId = "";
			if (result != null && result.size() > 0)
			{
				String [] temp1 = (String [])result.get(0);
				TLRUserAgencyId = temp1[0] == null ? "" : temp1[0];	
				isAgencyActive  = temp1[1] == null ? "" : temp1[1];	
				isUserActive	= temp1[2] == null ? "" : temp1[2];	
				isUserLocked	= temp1[3] == null ? "" : temp1[3];	
				isAgencyLocked	= temp1[4] == null ? "" : temp1[4];	
				branchId		= temp1[5] == null ? "" : temp1[5];	
			}
			Logger.log("\n  getAgency() TLRUserAgencyId From DB  "+TLRUserAgencyId + " agencyIdCheckFromRequest : " + remitAPIReqDto.getAgencyId() + "\n isAgencyActive :"+isAgencyActive+"\n isUserActive :"+isUserActive
					+"\n isAgencyLocked"+isAgencyLocked+"\nisUserLocked:"+isUserLocked + "\n branchId :"+branchId, "Country.java", "CountryEP", null, Logger.INFO, countryListRespDTO.getGroupId());
			
			String errorCode = "";
			String errorMessage = "";
	
			if (!TLRUserAgencyId.equalsIgnoreCase(remitAPIReqDto.getAgencyId())) {
			    errorCode = "4454";
			    errorMessage = "Transaction Details not Found for this agency.";
			} else if ("N".equals(isAgencyActive)) {
			    errorCode = "4455";
			    errorMessage = "Agency is inactive. Refund not allowed.";
			} else if ("N".equals(isUserActive)) {
			    errorCode = "4456";
			    errorMessage = "User is inactive. Please contact Alfanow Support";
			} else if ("Y".equals(isAgencyLocked)) {
			    errorCode = "4457";
			    errorMessage = "Agency is Locked. Please contact Alfanow Support";
			} else if ("Y".equals(isUserLocked)) {
			    errorCode = "4458";
			    errorMessage = "User is Locked. Please contact Alfanow Support";
			}
		/*	if (!branchId.equalsIgnoreCase(remitAPIReqDto.getBranchId())) {
			    errorCode = "4459";
			    errorMessage = "Transaction Details not Found for this Branch.";  // asked by suraj
			} 	*/
				
			Logger.log("\n  getAgency() errorCode   "+errorCode , "Country.java", "CountryEP", null, Logger.INFO, countryListRespDTO.getGroupId());
			if (errorCode != null && !"".equals(errorCode)) {
			    countryListRespDTO.setErrorCode(errorCode);
			    countryListRespDTO.setErrorMessage(errorMessage);
			    countryListRespDTO.setStatus("F");
			    return countryListRespDTO;
			}
	
		}
		// *** END of Check for Active agency
		
		//take agencyIUd,UserId from agencyUser 
		
		try
		{
			if("ALN".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
				
				Logger.log("\n Before recvCountryLists :-  ", "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
				
				result  = grpCntCurCntrl.getActiveGroupRecvCountryCurrency(remitAPIReqDto.getGroupId(), remitAPIReqDto.getSendCountry(),remitAPIReqDto.getAgencyId(),remitAPIReqDto.getRoleId());
				
				Logger.log("\n After recvCountryLists :-  ", "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
			}
			else if("FAB".equalsIgnoreCase(remitAPIReqDto.getGroupId()))
			{
				Logger.log("\n Before recvCountryLists :-  "+remitAPIReqDto.getgCifId()+"\n remitAPIReqDto : "+remitAPIReqDto.getCifId(), "Country.java", "CountryFAB", null, Logger.INFO, remitAPIReqDto.getGroupId()); 

				result  = grpCntCurCntrl.getActiveGroupRecvCountryCurrency(remitAPIReqDto.getGroupId(), remitAPIReqDto.getSendCountry(),remitAPIReqDto.getgCifId(),remitAPIReqDto.getCifId(),remitAPIReqDto.getChannelId(),"");
				
				Logger.log("\n after recvCountryLists :-  "+remitAPIReqDto.getgCifId()+"\n remitAPIReqDto : "+remitAPIReqDto.getCifId()+"\n result : "+result.size(), "Country.java", "CountryFAB", null, Logger.INFO, remitAPIReqDto.getGroupId()); 

			}
			else
			{
				result  = grpCntCurCntrl.getActiveGroupRecvCountryCurrency(remitAPIReqDto.getGroupId(), remitAPIReqDto.getSendCountry());
			}
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getActiveGroupRecvCountryCurrency()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			if("ALN".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
				Logger.log("\n Before loop recvCountryLists :-  "+result.size(), "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
			}
			
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);
				
				if("ALN".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
					Logger.log("\n Inside loop recvCountryLists :-  ", "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
				}
				
				if(temp[6].equals("Y")) {
					
					if("ALN".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
						Logger.log("\n Inside Check Before Put recvCountryLists :-  ", "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
					}
					
					Map<String, String> country = new HashMap<String, String>();				
					if("FAB".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
						
						country.put("recvCountry", temp[2]);
						country.put("countryName", temp[3]);
						
						Logger.log("\n Inside Check Before Put recvCountryLists :-  ", "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
					}
					else
					{
						country.put("recvCountry", temp[2]);
						country.put("recvCurrency", temp[4]);
						country.put("countryName", temp[3]);
						
						country.put("displayOrder", temp[7]);
						country.put("countryPhoneCode", temp[8]);
						country.put("showPhoneCode", temp[9]);
						
						country.put("processingPartner", "");
					}
					cntCurList.add(country);
					
					if("ALN".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
						Logger.log("\n Inside Check After Put recvCountryLists :-  "+temp[2], "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
					}				
				}
				
				if("ALN".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
					Logger.log("\n Check Over recvCountryLists :-  ", "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
				}
				
			}
			
			if("ALN".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
				Logger.log("\n Loop Over recvCountryLists :-  " , "Country.java", "CountryEP", null, Logger.INFO, remitAPIReqDto.getGroupId()); 
			}
			
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntCurList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		return countryListRespDTO;
	}
	
	public UserDataListResponseDTO getSwiftCodeList(BankBranchRequestDTO bankBranchReqDto) throws Throwable {
		
		UserDataListResponseDTO swiftCodeListRespDTO = new UserDataListResponseDTO();
		ArrayList<Map<String,String>> swiftCodeList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		AccountController accCntrl = new AccountController();
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(bankBranchReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(bankBranchReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(bankBranchReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(bankBranchReqDto.getRemitRequestId());	
		
		if(!("".equals(bankBranchReqDto.getCountryCode())) && null != (bankBranchReqDto.getCountryCode()))
		{
			siteValidation.checkStringValue("countryCode", "label.common.countryCode",bankBranchReqDto.getCountryCode());
			siteValidation.validateLength("countryCode", "label.common.countryCode",bankBranchReqDto.getCountryCode(),2,2);
		}
		
		if(!("".equals(bankBranchReqDto.getKeyword())))
		{
			siteValidation.checkStringValue("keyword", "label.common.keyword",bankBranchReqDto.getKeyword());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, bankBranchReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+bankBranchReqDto.getGroupId(),SQLRepository.getDBLanguage(bankBranchReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//****************** Verify Data in requestHandlerDataObject ******************
		
		swiftCodeListRespDTO.setRequestId(bankBranchReqDto.getRequestId());
		swiftCodeListRespDTO.setResponseType(bankBranchReqDto.getRequestType());
		swiftCodeListRespDTO.setGroupId(bankBranchReqDto.getGroupId());
		swiftCodeListRespDTO.setResponseId(bankBranchReqDto.getRemitRequestId());
		
		ArrayList<String> reqData = new ArrayList<String>();
		
		reqData.add(bankBranchReqDto.getGroupId() == null ? "" : bankBranchReqDto.getGroupId());		
		reqData.add(bankBranchReqDto.getCountryCode() == null ? "" : bankBranchReqDto.getCountryCode());		
		reqData.add(bankBranchReqDto.getKeyword() == null ? "" : bankBranchReqDto.getKeyword());		
		
		try
		{
			result  = accCntrl.swiftCodeList(reqData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getSwiftCodeList", "getTxnRequestHandler.jsp","getTxnRequestHandler", t, Logger.CRITICAL, bankBranchReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);		
					
				Map<String, String> swiftCodeMap = new HashMap<String, String>();
				swiftCodeMap.put("swiftCode", temp[0]);
				swiftCodeMap.put("bankName", temp[1]);
				swiftCodeMap.put("countryCode", temp[2]);
				swiftCodeList.add(swiftCodeMap);
			}
           	
			swiftCodeListRespDTO.setHasNext("0");
			swiftCodeListRespDTO.setResponseData(swiftCodeList);
			swiftCodeListRespDTO.setStatus("S");
			swiftCodeListRespDTO.setMessage("Success");
		}
		else
		{
			swiftCodeListRespDTO.setErrorCode("4003");
			swiftCodeListRespDTO.setErrorMessage("No Records Found");
			swiftCodeListRespDTO.setStatus("F");
		}
		
		return swiftCodeListRespDTO;
	}


	public UserDataListResponseDTO getaccountTypeList(AccountTypeRequestDTO accTypeReqDto) throws Throwable {
		
		UserDataListResponseDTO accTypeListRespDTO = new UserDataListResponseDTO();
		ArrayList<Map<String,String>> accTypeList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		AccountController accCntrl = new AccountController();
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(accTypeReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(accTypeReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(accTypeReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(accTypeReqDto.getRemitRequestId());	
		
		if(null !=  accTypeReqDto.getCountryCode() && !("".equals(accTypeReqDto.getCountryCode())))
		{
			siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", accTypeReqDto.getCountryCode());
			siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", accTypeReqDto.getCountryCode());
			siteValidation.validateLength("countryCode", "label.common.countryCode", accTypeReqDto.getCountryCode(), 2 ,2);			
		}
		
		if(null !=  accTypeReqDto.getTransferType() && !("".equals(accTypeReqDto.getTransferType())))
		{
			siteValidation.checkMandatoryTxtbox("transferType", "label.common.transferType", accTypeReqDto.getTransferType());
			siteValidation.checkStringValue("transferType", "label.common.transferType",accTypeReqDto.getTransferType());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Country.java", "SiteValidation", null, Logger.WARNING, accTypeReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+accTypeReqDto.getGroupId(),SQLRepository.getDBLanguage(accTypeReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//****************** Verify Data in requestHandlerDataObject ******************
		
		accTypeListRespDTO.setRequestId(accTypeReqDto.getRequestId());
		accTypeListRespDTO.setResponseType(accTypeReqDto.getRequestType());
		accTypeListRespDTO.setGroupId(accTypeReqDto.getGroupId());
		accTypeListRespDTO.setResponseId(accTypeReqDto.getRemitRequestId());
		
		
		if("IUK".equals(accTypeReqDto.getGroupId()) || "ICA".equals(accTypeReqDto.getGroupId()))
		{
			try	
			{
				result  = accCntrl.getBeneAccountTypeList(accTypeReqDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getAccountTypeList", "Country.java","Country", t, Logger.CRITICAL, accTypeReqDto.getGroupId());
			}
		}
		else
		{
			try	
			{
				result  = accCntrl.getAccountTypeList(accTypeReqDto.getGroupId(), accTypeReqDto.getCountryCode(), accTypeReqDto.getTransferType());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getAccountTypeList", "Country.java","Country", t, Logger.CRITICAL, accTypeReqDto.getGroupId());
			}
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);		
					
				Map<String, String> swiftCodeMap = new HashMap<String, String>();
				swiftCodeMap.put("accountType", temp[0] == null ? "" : temp[0]);
				swiftCodeMap.put("accountTypeDesc", temp[1] == null ? "" : temp[1]);
				swiftCodeMap.put("accountTypeCode", temp[2] == null ? "" : temp[2].trim());
				accTypeList.add(swiftCodeMap);
			}
           	
			accTypeListRespDTO.setHasNext("0");
			accTypeListRespDTO.setResponseData(accTypeList);
			accTypeListRespDTO.setStatus("S");
			accTypeListRespDTO.setMessage("Success");
		}
		else
		{
			accTypeListRespDTO.setErrorCode("4003");
			accTypeListRespDTO.setErrorMessage("No Records Found");
			accTypeListRespDTO.setStatus("F");
		}
		
		return accTypeListRespDTO;
	}

	public UserDataListResponseDTO getCitizenshipList(UserDataListRequestDTO remitAPIReqDto)throws Throwable {

		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		ArrayList<Map<String,String>> cntPhoneList = new ArrayList<>();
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
		
		siteValidation.checkStringValue("keyword", "label.common.keyword",remitAPIReqDto.getKeyword());
		siteValidation.validateLength("keyword", "label.common.keyword", remitAPIReqDto.getKeyword(), 1 ,30);
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//****************** Verify Data in requestHandlerDataObject ******************
		
		countryListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntCntrl.getCitizenshipList(remitAPIReqDto.getGroupId(), remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getNationalityList()", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> countryPhoneList = new HashMap<String, String>();
				countryPhoneList.put("citizenship", temp[2]);
				countryPhoneList.put("country", temp[0]);
				countryPhoneList.put("countryCode", temp[1]);
				
				cntPhoneList.add(countryPhoneList);				
			}
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntPhoneList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		return countryListRespDTO;
	}
	
	public UserDataListResponseDTO getIndustryList(IndustryListRequestDTO remitAPIReqDto)throws Throwable {

		UserDataListResponseDTO indsListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		ArrayList<Map<String,String>> industryList = new ArrayList<>();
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
		
		//siteValidation.checkStringValue("requestType", "label.common.requestType",remitAPIReqDto.getRequestType());
		//siteValidation.checkStringValue("channelId", "label.common.channelId",remitAPIReqDto.getChannelId());
		//siteValidation.checkStringValue("clientId", "label.common.clientId",remitAPIReqDto.getClientId());
		//siteValidation.checkStringValue("groupId", "label.common.groupId",remitAPIReqDto.getGroupId());
		
		siteValidation.checkStringValue("keyword", "label.common.keyword",remitAPIReqDto.getKeyword());
		siteValidation.validateLength("keyword", "label.common.keyword", remitAPIReqDto.getKeyword(), 1 ,30);
		
		siteValidation.checkSpaceValueEntered("professionId", "professionId",remitAPIReqDto.getProfessionId());
		siteValidation.checkNumberValue("professionId", "professionId", remitAPIReqDto.getProfessionId());
		siteValidation.validateLength("professionId", "professionId", remitAPIReqDto.getProfessionId(),1,20);
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//****************** Verify Data in requestHandlerDataObject ******************
		
		indsListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		indsListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		indsListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		indsListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntCntrl.getIndustryList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword(),remitAPIReqDto.getProfessionId() == null ? "" : remitAPIReqDto.getProfessionId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getIndustryList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> List = new HashMap<String, String>();
				List.put("displayOrder", ""+(i+1));
				List.put("industryName", temp[0]);
				List.put("industryDesc", temp[1]);
				List.put("industryId", ""+temp[2]);
				
				if(null != remitAPIReqDto.getGroupId() && null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+remitAPIReqDto.getGroupId().toUpperCase()+",") > -1)
				{
					List.put("industryCode", ""+temp[3]);
					List.put("industryRefRecCode", ""+temp[4]);
				}
				
				industryList.add(List);				
			}
           	
			indsListRespDTO.setHasNext("0");
			indsListRespDTO.setResponseData(industryList);
			indsListRespDTO.setStatus("S");
			indsListRespDTO.setMessage("Success");
		}
		else
		{
			indsListRespDTO.setErrorCode("4003");
			indsListRespDTO.setErrorMessage("No Records Found");
			indsListRespDTO.setStatus("F");
		}
		
		return indsListRespDTO;
	}

	public UserDataListResponseDTO getProfessionList(UserDataListRequestDTO remitAPIReqDto)throws Throwable {

		UserDataListResponseDTO profListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		ArrayList<Map<String,String>> professionList = new ArrayList<>();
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
		
		//siteValidation.checkStringValue("requestType", "label.common.requestType",remitAPIReqDto.getRequestType());
		//siteValidation.checkStringValue("channelId", "label.common.channelId",remitAPIReqDto.getChannelId());
		//siteValidation.checkStringValue("clientId", "label.common.clientId",remitAPIReqDto.getClientId());
		//siteValidation.checkStringValue("groupId", "label.common.groupId",remitAPIReqDto.getGroupId());
		siteValidation.checkStringValue("keyword", "label.common.keyword",remitAPIReqDto.getKeyword());
		siteValidation.validateLength("keyword", "label.common.keyword", remitAPIReqDto.getKeyword(), 1 ,30);
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//****************** Verify Data in requestHandlerDataObject ******************
		
		profListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		profListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		profListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		profListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntCntrl.getProfessionList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getProfessionList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> profList = new HashMap<String, String>();
				profList.put("displayOrder", ""+(i+1));
				profList.put("professionName", temp[0]);
				profList.put("professionDesc", temp[1]);
				profList.put("professionId", ""+temp[2]);
				profList.put("extraInfoRequire",temp[3]);
				
				professionList.add(profList);				
			}
           	
			profListRespDTO.setHasNext("0");
			profListRespDTO.setResponseData(professionList);
			profListRespDTO.setStatus("S");
			profListRespDTO.setMessage("Success");
		}
		else
		{
			profListRespDTO.setErrorCode("4003");
			profListRespDTO.setErrorMessage("No Records Found");
			profListRespDTO.setStatus("F");
		}
		
		return profListRespDTO;
	}
	
	public UserDataListResponseDTO getPepList(RemitAPIRequestDTO remitAPIReqDto) throws SiteValidationException {
		UserDataListResponseDTO pepListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> pepList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());	
		
		//siteValidation.checkStringValue("requestType", "label.common.requestType",remitAPIReqDto.getRequestType());
		//siteValidation.checkStringValue("channelId", "label.common.channelId",remitAPIReqDto.getChannelId());
		//siteValidation.checkStringValue("clientId", "label.common.clientId",remitAPIReqDto.getClientId());
		//siteValidation.checkStringValue("groupId", "label.common.groupId",remitAPIReqDto.getGroupId());
		
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		pepListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		pepListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		pepListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		pepListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = cntCntrl.getPepList(remitAPIReqDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getProfessionList method ", "API_Profession.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
					
				Map<String, String> profession = new HashMap<String, String>();
				profession.put("pepName", temp[0]);					
				profession.put("pepDesc", temp[1]);
				profession.put("pepId", ""+temp[2]);
				profession.put("displayOrder", ""+(i+1));
				pepList.add(profession);	
			}
           	
			pepListRespDTO.setHasNext("0");
			pepListRespDTO.setResponseData(pepList);
			pepListRespDTO.setStatus("S");
			pepListRespDTO.setMessage("Success");
		}
		else
		{
			pepListRespDTO.setErrorCode("4003");
			pepListRespDTO.setErrorMessage("No Records Found");
			pepListRespDTO.setStatus("F");
		}
		
		return pepListRespDTO;
	}

	public UserDataListResponseDTO getBusinessList(BusinessRequestDTO businessAPIReqDto) throws SiteValidationException {
			
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(businessAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(businessAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(businessAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(businessAPIReqDto.getRemitRequestId());	
		
		//siteValidation.checkStringValue("requestType", "label.common.requestType",businessAPIReqDto.getRequestType());
		//siteValidation.checkStringValue("channelId", "label.common.channelId",businessAPIReqDto.getChannelId());
		//siteValidation.checkStringValue("clientId", "label.common.clientId",businessAPIReqDto.getClientId());
		//siteValidation.checkStringValue("groupId", "label.common.groupId",businessAPIReqDto.getGroupId());
		
		siteValidation.checkMandatoryTxtbox("industryId", "label.common.industryId",businessAPIReqDto.getIndustryId());
		siteValidation.checkSpaceValueEntered("industryId", "label.common.industryId",businessAPIReqDto.getIndustryId());
		siteValidation.checkNumberValue("industryId", "label.common.industryId",businessAPIReqDto.getIndustryId());
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, businessAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+businessAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(businessAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		countryListRespDTO.setRequestId(businessAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(businessAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(businessAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(businessAPIReqDto.getRemitRequestId());
		
		ArrayList businessData = new ArrayList();
		businessData.add(businessAPIReqDto.getGroupId());
		businessData.add(businessAPIReqDto.getIndustryId()); //Industry Id
		
		try
		{
			result  = cntCntrl.getBusinessList(businessData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getBusinessList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, businessAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
					
				Map<String, String> business = new HashMap<String, String>();
				business.put("busiName", temp[0]);					
				business.put("busiDesc", temp[1]);
				business.put("busId", ""+temp[2]);
				business.put("displayOrder", ""+(i+1));
				cntCurList.add(business);	
			}
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntCurList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		return countryListRespDTO;
	}
	
	public UserDataListResponseDTO getDesignation(UserDataListRequestDTO remitAPIReqDto) {
		UserDataListResponseDTO desgRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> desgList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		desgRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		desgRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		desgRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		desgRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = cntCntrl.getDesignation(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getProfessionList method ", "API_Profession.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
					
				Map<String, String> desg = new HashMap<String, String>();
				desg.put("desgId", temp[0]);					
				desg.put("desgName", temp[1]);					
				desg.put("desgDesc", temp[2]);
				desg.put("displayOrder", "1");
				desgList.add(desg);	
			}
           	
			desgRespDTO.setHasNext("0");
			desgRespDTO.setResponseData(desgList);
			desgRespDTO.setStatus("S");
			desgRespDTO.setMessage("Success");
		}
		else
		{
			desgRespDTO.setErrorCode("4003");
			desgRespDTO.setErrorMessage("No Records Found");
			desgRespDTO.setStatus("F");
		}
		
		return desgRespDTO;
	}

	public UserDataListResponseDTO getOccupationList(UserDataListRequestDTO remitAPIReqDto) throws SiteValidationException {
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());	
		
		//siteValidation.checkStringValue("requestType", "label.common.requestType",remitAPIReqDto.getRequestType());
		//siteValidation.checkStringValue("channelId", "label.common.channelId",remitAPIReqDto.getChannelId());
		///siteValidation.checkStringValue("clientId", "label.common.clientId",remitAPIReqDto.getClientId());
		//siteValidation.checkStringValue("groupId", "label.common.groupId",remitAPIReqDto.getGroupId());
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		countryListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
				
		try
		{
			result  = cntCntrl.getOccupationList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getOccupationList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
				
				Map<String, String> business = new HashMap<String, String>();
				business.put("occupationName", temp[0]);					
				business.put("occupationDesc", temp[1]);
				business.put("occupationId", ""+temp[2]);
				business.put("displayOrder", ""+(i+1));				
				
				if(null != remitAPIReqDto.getGroupId() && null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+remitAPIReqDto.getGroupId().toUpperCase()+",") > -1)
				{
					business.put("occupationCode", ""+temp[3]);
					business.put("industryId", ""+temp[4]);
				}
				else if("RRR".equals(remitAPIReqDto.getGroupId().toUpperCase()))
				{
					business.put("occupationCode", ""+temp[3]);
					business.put("industryId", ""+temp[4]);
				}
				
				cntCurList.add(business);	
			}
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntCurList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		return countryListRespDTO;
	}
	
	public UserDataListResponseDTO getIncomeList(RemitAPIRequestDTO remitAPIReqDto) throws SiteValidationException 
	{
		UserDataListResponseDTO incomeListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> List = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());	
		
		//siteValidation.checkStringValue("requestType", "label.common.requestType",remitAPIReqDto.getRequestType());
		//siteValidation.checkStringValue("channelId", "label.common.channelId",remitAPIReqDto.getChannelId());
		//siteValidation.checkStringValue("clientId", "label.common.clientId",remitAPIReqDto.getClientId());
		//siteValidation.checkStringValue("groupId", "label.common.groupId",remitAPIReqDto.getGroupId());
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		incomeListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		incomeListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		incomeListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		incomeListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
				
		try
		{
			result  = cntCntrl.getIncomeList(remitAPIReqDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getIncomeList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
				
				Map<String, String> income = new HashMap<String, String>();
				income.put("incomeName", temp[0]);//.replace("\\\\", "\\"));					
				income.put("incomeDesc", temp[1]);//.replace("\\\\", "\\"));
				income.put("incmId", ""+temp[2]);
				income.put("displayOrder", temp[3] == null ? ""+(i+1) : temp[3]);
				List.add(income);	
			}
           	
			incomeListRespDTO.setHasNext("0");
			incomeListRespDTO.setResponseData(List);
			incomeListRespDTO.setStatus("S");
			incomeListRespDTO.setMessage("Success");
		}
		else
		{
			incomeListRespDTO.setErrorCode("4003");
			incomeListRespDTO.setErrorMessage("No Records Found");
			incomeListRespDTO.setStatus("F");
		}
		
		return incomeListRespDTO;
	}
	
	public UserDataListResponseDTO getBirthPlaceList(UserDataListRequestDTO remitAPIReqDto)throws Throwable {

		UserDataListResponseDTO birthPlaceListRespDTO = new UserDataListResponseDTO();
		CountryController cntCntrl = new CountryController();
		ArrayList<Map<String,String>> cntList = new ArrayList<>();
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
		
		siteValidation.checkStringValue("keyword", "label.common.keyword",remitAPIReqDto.getKeyword());
		siteValidation.validateLength("keyword", "label.common.keyword", remitAPIReqDto.getKeyword(), 1 ,30);
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//****************** Verify Data in requestHandlerDataObject ******************
		
		birthPlaceListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		birthPlaceListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		birthPlaceListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		birthPlaceListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = cntCntrl.getCountriesList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getActiveCountriesList()", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> countryList = new HashMap<String, String>();
				
				countryList.put("country", temp[1]);
				countryList.put("countryCode", temp[0]);
				
				cntList.add(countryList);				
			}
           	
			birthPlaceListRespDTO.setHasNext("0");
			birthPlaceListRespDTO.setResponseData(cntList);
			birthPlaceListRespDTO.setStatus("S");
			birthPlaceListRespDTO.setMessage("Success");
		}
		else
		{
			birthPlaceListRespDTO.setErrorCode("4003");
			birthPlaceListRespDTO.setErrorMessage("No Records Found");
			birthPlaceListRespDTO.setStatus("F");
		}
		
		return birthPlaceListRespDTO;
	}
	
	public UserDataListResponseDTO getIpCountry(RemitAPIRequestDTO remitAPIReqDto)
	{		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		RGUserController usrCntrl = new RGUserController();
		
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		
		countryListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		countryListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		countryListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		countryListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		ArrayList ipData = new ArrayList();
		ArrayList ipResult = new ArrayList();
		
		ipData.add(remitAPIReqDto.getIpAddress());  //0
		ipData.add(remitAPIReqDto.getGroupId());	//1
		ipData.add(remitAPIReqDto.getUserId()); 	//2		
			
		try
		{
			ipResult  = usrCntrl.getIPCountryStateCityZipData(ipData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in updateSenderKycDetails  ", "API_User.java","User", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}
		
		if(ipResult != null && ipResult.size() > 0)
		{	
			for(int i=0;i<ipResult.size();i++)
			{
				String [] temp	= (String [])ipResult.get(i);	
					
				Map<String, String> country = new HashMap<String, String>();
				country.put("hostCountry", (temp[3] == null ? "" : temp[3]));					
				country.put("hostCountryCode", (temp[2] == null ? "" : temp[2]));
				country.put("region", (temp[4] == null ? "" : temp[4]));
				country.put("city", (temp[5] == null ? "" : temp[5]));
				country.put("zip", (temp[8] == null ? "" : temp[8]));
				country.put("timezone", (temp[9] == null ? "" : temp[9]));
				country.put("areacode", (temp[14] == null ? "" : temp[14]));
				cntCurList.add(country);	
			}
           	
			countryListRespDTO.setHasNext("0");
			countryListRespDTO.setResponseData(cntCurList);
			countryListRespDTO.setStatus("S");
			countryListRespDTO.setMessage("Success");
		}
		else
		{
			countryListRespDTO.setErrorCode("4003");
			countryListRespDTO.setErrorMessage("No Records Found");
			countryListRespDTO.setStatus("F");
		}
		
		return countryListRespDTO;
	}
	
	public UserDataListResponseDTO getIndustrySubTypeList(IndustrySubTypeListRequestDTO remitAPIReqDto)throws Throwable {

		UserDataListResponseDTO indsListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		ArrayList<Map<String,String>> industrySubTypeList = new ArrayList<>();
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
		
		siteValidation.checkStringValue("keyword", "label.common.keyword",remitAPIReqDto.getKeyword());
		siteValidation.validateLength("keyword", "label.common.keyword", remitAPIReqDto.getKeyword(), 1 ,30);
		
		siteValidation.checkSpaceValueEntered("industryTypeId", "industryTypeId",remitAPIReqDto.getIndustryTypeId());
		siteValidation.checkNumberValue("industryTypeId", "industryTypeId", remitAPIReqDto.getIndustryTypeId());
		siteValidation.validateLength("industryTypeId", "industryTypeId", remitAPIReqDto.getIndustryTypeId(),1,20);
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//****************** Verify Data in requestHandlerDataObject ******************
		
		indsListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		indsListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		indsListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		indsListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntCntrl.getIndustrySubTypeList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword(),remitAPIReqDto.getIndustryTypeId() == null ? "" : remitAPIReqDto.getIndustryTypeId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getIndustrySubTypeList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> List = new HashMap<String, String>();
				List.put("industrySubTypeId", ""+temp[0]);
				List.put("industrySubTypeName", temp[1]);
				
				industrySubTypeList.add(List);				
			}
           	
			indsListRespDTO.setHasNext("0");
			indsListRespDTO.setResponseData(industrySubTypeList);
			indsListRespDTO.setStatus("S");
			indsListRespDTO.setMessage("Success");
		}
		else
		{
			indsListRespDTO.setErrorCode("4003");
			indsListRespDTO.setErrorMessage("No Records Found");
			indsListRespDTO.setStatus("F");
		}
		
		return indsListRespDTO;
	}
	
	public UserDataListResponseDTO getCompanyDocumentUploadList(CompanyDocumentUploadListRequestDTO remitAPIReqDto)throws Throwable {

		UserDataListResponseDTO indsListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		ArrayList<Map<String,String>> companyDocUploadList = new ArrayList<>();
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
		
		siteValidation.checkStringValue("keyword", "label.common.keyword",remitAPIReqDto.getKeyword());
		siteValidation.validateLength("keyword", "label.common.keyword", remitAPIReqDto.getKeyword(), 1 ,30);
		
		siteValidation.checkSpaceValueEntered("companyTypeId", "companyTypeId",remitAPIReqDto.getCompanyTypeId());
		siteValidation.checkNumberValue("companyTypeId", "companyTypeId", remitAPIReqDto.getCompanyTypeId());
		siteValidation.validateLength("companyTypeId", "companyTypeId", remitAPIReqDto.getCompanyTypeId(),1,20);
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//****************** Verify Data in requestHandlerDataObject ******************
		
		indsListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		indsListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		indsListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		indsListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = grpCntCntrl.getCompanyDocumentUploadList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword(),remitAPIReqDto.getCompanyTypeId() == null ? "" : remitAPIReqDto.getCompanyTypeId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getCompanyDocumentUploadList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);				
					
				Map<String, String> List = new HashMap<String, String>();
				List.put("compDocId", ""+temp[0]);
				List.put("compDocName", temp[1]);
				
				companyDocUploadList.add(List);				
			}
           	
			indsListRespDTO.setHasNext("0");
			indsListRespDTO.setResponseData(companyDocUploadList);
			indsListRespDTO.setStatus("S");
			indsListRespDTO.setMessage("Success");
		}
		else
		{
			indsListRespDTO.setErrorCode("4003");
			indsListRespDTO.setErrorMessage("No Records Found");
			indsListRespDTO.setStatus("F");
		}
		
		return indsListRespDTO;
	}
	
	public UserDataListResponseDTO getAnnualTurnOverList(UserDataListRequestDTO userDataListReqDto) 
	{
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		//Need to create new
		//com.api.remitGuru.web.controller.SourceOfFundsController srcFundsCtrl = new com.api.remitGuru.web.controller.SourceOfFundsController();
		
		ArrayList<Map<String,String>> annualTurnOverList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		userDataListRespDTO.setRequestId(userDataListReqDto.getRequestId());
		userDataListRespDTO.setResponseType(userDataListReqDto.getRequestType());
		userDataListRespDTO.setGroupId(userDataListReqDto.getGroupId());
		userDataListRespDTO.setResponseId(userDataListReqDto.getRemitRequestId());
		
		try
		{
			//need to create theis method (would require add-modify-delete-view methods also if fetching from DB or direct if via prop file)
			result = grpCntCntrl.getGroupAnnualTurnOverList(userDataListReqDto.getGroupId(),userDataListReqDto.getKeyword() == null ? "" : userDataListReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getGroupAnnualTurnOverList", "getTxnRequestHandler.jsp","getTxnRequestHandler", t, Logger.CRITICAL, userDataListReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> annualTurnOverMap = new HashMap<String, String>();
				annualTurnOverMap.put("annualTurnId", temp[0]);
				annualTurnOverMap.put("annualTurnOver", temp[1]);
				
				annualTurnOverList.add(annualTurnOverMap);				
			}
			
			userDataListRespDTO.setHasNext("0");
			userDataListRespDTO.setResponseData(annualTurnOverList);
			userDataListRespDTO.setStatus("S");
			userDataListRespDTO.setMessage("Success");
		}
		else
		{
			userDataListRespDTO.setErrorCode("4003");
			userDataListRespDTO.setErrorMessage("No Records Found");
			userDataListRespDTO.setStatus("F");
		}
		
		return userDataListRespDTO;
	}
	
	public UserDataListResponseDTO getCompanyTypeList(UserDataListRequestDTO userDataListReqDto) 
	{
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		//Need to create new
		//com.api.remitGuru.web.controller.SourceOfFundsController srcFundsCtrl = new com.api.remitGuru.web.controller.SourceOfFundsController();
		
		ArrayList<Map<String,String>> companyTypeList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		userDataListRespDTO.setRequestId(userDataListReqDto.getRequestId());
		userDataListRespDTO.setResponseType(userDataListReqDto.getRequestType());
		userDataListRespDTO.setGroupId(userDataListReqDto.getGroupId());
		userDataListRespDTO.setResponseId(userDataListReqDto.getRemitRequestId());
		
		try
		{
			//need to create theis method (would require add-modify-delete-view methods also if fetching from DB or direct if via prop file)
			result = grpCntCntrl.getGroupCompanyTypeList(userDataListReqDto.getGroupId(),userDataListReqDto.getKeyword() == null ? "" : userDataListReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getCompanyTypeList", "getTxnRequestHandler.jsp","getTxnRequestHandler", t, Logger.CRITICAL, userDataListReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> companyTypeMap = new HashMap<String, String>();
				companyTypeMap.put("companyTypeId", temp[0]);
				companyTypeMap.put("companyType", temp[1]);
				
				companyTypeList.add(companyTypeMap);				
			}
			
			userDataListRespDTO.setHasNext("0");
			userDataListRespDTO.setResponseData(companyTypeList);
			userDataListRespDTO.setStatus("S");
			userDataListRespDTO.setMessage("Success");
		}
		else
		{
			userDataListRespDTO.setErrorCode("4003");
			userDataListRespDTO.setErrorMessage("No Records Found");
			userDataListRespDTO.setStatus("F");
		}
		
		return userDataListRespDTO;
	}
	
	public UserDataListResponseDTO getSourceOfWealthList(UserDataListRequestDTO userDataListReqDto) 
	{
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();
		CountryController grpCntCntrl = new CountryController();
		//Need to create new
		//com.api.remitGuru.web.controller.SourceOfFundsController srcFundsCtrl = new com.api.remitGuru.web.controller.SourceOfFundsController();
		
		ArrayList<Map<String,String>> sourceWealthList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		userDataListRespDTO.setRequestId(userDataListReqDto.getRequestId());
		userDataListRespDTO.setResponseType(userDataListReqDto.getRequestType());
		userDataListRespDTO.setGroupId(userDataListReqDto.getGroupId());
		userDataListRespDTO.setResponseId(userDataListReqDto.getRemitRequestId());
		
		try
		{
			//need to create theis method (would require add-modify-delete-view methods also if fetching from DB or direct if via prop file)
			result = grpCntCntrl.getGroupSourceOfWealthList(userDataListReqDto.getGroupId(),userDataListReqDto.getKeyword() == null ? "" : userDataListReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getGroupSourceOfWealthList", "getTxnRequestHandler.jsp","getTxnRequestHandler", t, Logger.CRITICAL, userDataListReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> sourceWealthMap = new HashMap<String, String>();
				sourceWealthMap.put("sourceWealthId", temp[0]);
				sourceWealthMap.put("sourceOfWealth", temp[1]);
				
				sourceWealthList.add(sourceWealthMap);				
			}
			
			userDataListRespDTO.setHasNext("0");
			userDataListRespDTO.setResponseData(sourceWealthList);
			userDataListRespDTO.setStatus("S");
			userDataListRespDTO.setMessage("Success");
		}
		else
		{
			userDataListRespDTO.setErrorCode("4003");
			userDataListRespDTO.setErrorMessage("No Records Found");
			userDataListRespDTO.setStatus("F");
		}
		
		return userDataListRespDTO;
	}	

	public UserDataListResponseDTO getGroupCountryBankMappingList(StateRequestDTO stateAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO stateListRespDTO = new UserDataListResponseDTO();
		CountryController cntCntrl = new CountryController();
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		stateListRespDTO.setRequestId(stateAPIReqDto.getRequestId());
		stateListRespDTO.setResponseType(stateAPIReqDto.getRequestType());
		stateListRespDTO.setGroupId(stateAPIReqDto.getGroupId());
		stateListRespDTO.setResponseId(stateAPIReqDto.getRemitRequestId());
		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(stateAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(stateAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(stateAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(stateAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode(), 2 ,2);
		
		if (null != stateAPIReqDto.getKeyword() && !("").equals(stateAPIReqDto.getKeyword()))
		{
			siteValidation.checkSpaceValueEntered("keyword", "keyword", stateAPIReqDto.getKeyword());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, stateAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+stateAPIReqDto.getGroupId(), SQLRepository.getDBLanguage(stateAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		ArrayList countryData = new ArrayList();
		
		countryData.add(stateAPIReqDto.getGroupId() == null ? ""  : stateAPIReqDto.getGroupId());
		countryData.add(stateAPIReqDto.getCountryCode() == null ? ""  : stateAPIReqDto.getCountryCode());
		countryData.add(stateAPIReqDto.getKeyword() == null ? ""  : stateAPIReqDto.getKeyword());
		
		try
		{
			result  = cntCntrl.getGroupCountryBankMappingList(countryData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getGroupCountryBankMappingList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> country = new HashMap<String, String>();
				
				country.put("label", temp[0] == null  ? "" : temp[0].trim());
				country.put("columnName", temp[1] == null  ? "" : temp[1].trim());
				country.put("isMandatory", temp[2] == null  ? "" : temp[2].trim());
				country.put("validation", temp[3] == null  ? "" : temp[3].trim());
				country.put("minLenth", temp[4] == null  ? "" : temp[4].trim());
				country.put("maxLenth", temp[5] == null  ? "" : temp[5].trim());
				country.put("defaultValue", temp[6] == null  ? "" : temp[6].trim());
				country.put("displayOrder", temp[7] == null  ? "" : temp[7].trim());
				country.put("apiName", temp[8] == null  ? "" : temp[8].trim());
				country.put("validationExp", temp[9] == null  ? "" : temp[9].trim());
				
				cntCurList.add(country);				
			}
           	
			stateListRespDTO.setHasNext("0");
			stateListRespDTO.setResponseData(cntCurList);
			stateListRespDTO.setStatus("S");
			stateListRespDTO.setMessage("Success");
		}
		else
		{
			Map<String, String> country = new HashMap<String, String>();

			country.put("label","Account Number");
			country.put("columnName","accountNo");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","50");
			country.put("defaultValue","");
			country.put("displayOrder","0");
			
			cntCurList.add(country);

			country = new HashMap<String, String>();
			
			country.put("label","Account Type");
			country.put("columnName","accountType");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","50");
			country.put("defaultValue","");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			
			country = new HashMap<String, String>();
			
			country.put("label","bankAddress");
			country.put("columnName","bankAddress");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","250");
			country.put("defaultValue","NA");
			country.put("displayOrder","0");
			
			cntCurList.add(country);

			country = new HashMap<String, String>();
			
			country.put("label","Branch name");
			country.put("columnName","bankBranch");
			country.put("isMandatory","N");
			country.put("validation","AN");
			country.put("minLenth","2");
			country.put("maxLenth","300");
			country.put("defaultValue","NA");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			
			country = new HashMap<String, String>();
			
			country.put("label","Bank City");
			country.put("columnName","bankCity");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","100");
			country.put("defaultValue","NA");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			
			country = new HashMap<String, String>();

			country.put("label","Bank Name");
			country.put("columnName","bankName");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","100");
			country.put("defaultValue","");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			country = new HashMap<String, String>();

			country.put("label","Bank State");
			country.put("columnName","bankState");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","100");
			country.put("defaultValue","NA");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			
			country = new HashMap<String, String>();

			country.put("label","Branch Code");
			country.put("columnName","branchCode");
			country.put("isMandatory","Y");
			country.put("validation","AN");
			country.put("minLenth","1");
			country.put("maxLenth","20");
			country.put("defaultValue","");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			
			stateListRespDTO.setErrorCode("4003");
			//stateListRespDTO.setErrorMessage("No Records Found");
			stateListRespDTO.setResponseData(cntCurList);
			stateListRespDTO.setStatus("F");
		}
		
		return stateListRespDTO;
	}
	
	public UserDataListResponseDTO getCityTownsList(CityRequestDTO cityAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO cityListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> townList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		cityListRespDTO.setRequestId(cityAPIReqDto.getRequestId());
		cityListRespDTO.setResponseType(cityAPIReqDto.getRequestType());
		cityListRespDTO.setGroupId(cityAPIReqDto.getGroupId());
		cityListRespDTO.setResponseId(cityAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(cityAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(cityAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(cityAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(cityAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", cityAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", cityAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", cityAPIReqDto.getCountryCode(), 2 ,2);
		
		//siteValidation.checkMandatoryTxtbox("stateCode", "label.common.stateCode", cityAPIReqDto.getStateCode());
		siteValidation.validateCityState("stateCode", "label.common.stateCode", cityAPIReqDto.getStateCode());
		
		siteValidation.checkMandatoryTxtbox("cityCode", "label.common.cityCode", cityAPIReqDto.getCityCode());
		siteValidation.checkStringValue("cityCode", "label.common.cityCode", cityAPIReqDto.getCityCode());
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, cityAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+cityAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(cityAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		try
		{
			result  = cntCntrl.getActiveTownsList(cityAPIReqDto.getCountryCode(), cityAPIReqDto.getStateCode() == null ? "" : cityAPIReqDto.getStateCode(), cityAPIReqDto.getGroupId(),cityAPIReqDto.getCityCode() == null ? "" : cityAPIReqDto.getCityCode(),cityAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getActiveTownsList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, cityAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> town = new HashMap<String, String>();
				town.put("town", temp[0] == null  ? "" : temp[0].trim().toUpperCase());
				town.put("townCode", temp[1] == null  ? "" : temp[1].trim().toUpperCase());
				
				townList.add(town);				
			}
           	
			cityListRespDTO.setHasNext("0");
			cityListRespDTO.setResponseData(townList);
			cityListRespDTO.setStatus("S");
			cityListRespDTO.setMessage("Success");
		}
		else
		{
			cityListRespDTO.setErrorCode("4003");
			cityListRespDTO.setErrorMessage("No Records Found");
			cityListRespDTO.setStatus("F");
		}
		
		return cityListRespDTO;
	}
	
	public UserDataListResponseDTO getRaceCodeList(UserDataListRequestDTO remitAPIReqDto) throws SiteValidationException {
		UserDataListResponseDTO raceCodeListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> raceList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		raceCodeListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		raceCodeListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		raceCodeListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		raceCodeListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
				
		try
		{
			result  = cntCntrl.getRaceCodeList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getRaceCodeList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
				
				Map<String, String> race = new HashMap<String, String>();
				race.put("raceCode", (temp[0] == null ? "":temp[0]));					
				race.put("raceId", (temp[2] == null ? "":temp[2]));
				race.put("raceCodeDesc",(temp[1] == null ? "":temp[1]));
				race.put("displayOrder",""+(i+1));				
				
				raceList.add(race);	
			}
           	
			raceCodeListRespDTO.setHasNext("0");
			raceCodeListRespDTO.setResponseData(raceList);
			raceCodeListRespDTO.setStatus("S");
			raceCodeListRespDTO.setMessage("Success");
		}
		else
		{
			raceCodeListRespDTO.setErrorCode("4003");
			raceCodeListRespDTO.setErrorMessage("No Records Found");
			raceCodeListRespDTO.setStatus("F");
		}
		
		return raceCodeListRespDTO;
	}
	
	public UserDataListResponseDTO getSourceOfFundDtlsList(UserDataListRequestDTO remitAPIReqDto) throws SiteValidationException {
		UserDataListResponseDTO sourceOfFundListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> sourceOfFundList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		sourceOfFundListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		sourceOfFundListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		sourceOfFundListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		sourceOfFundListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
				
		try
		{
			result  = cntCntrl.getSourceOfFundDtlsList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getSourceOfFundDtlsList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
				
				Map<String, String> source = new HashMap<String, String>();
				source.put("sourceOfFund", (temp[0] == null ? "":temp[0]));					
				source.put("sofDtlsId", (temp[1] == null ? "":temp[1]));
				source.put("sourceOfFundDesc",(temp[2] == null ? "":temp[2]));
				source.put("isActive",(temp[3] == null ? "":temp[3]));
				source.put("displayOrder",""+(i+1));				
				
				sourceOfFundList.add(source);	
			}
           	
			sourceOfFundListRespDTO.setHasNext("0");
			sourceOfFundListRespDTO.setResponseData(sourceOfFundList);
			sourceOfFundListRespDTO.setStatus("S");
			sourceOfFundListRespDTO.setMessage("Success");
		}
		else
		{
			sourceOfFundListRespDTO.setErrorCode("4003");
			sourceOfFundListRespDTO.setErrorMessage("No Records Found");
			sourceOfFundListRespDTO.setStatus("F");
		}
		
		return sourceOfFundListRespDTO;
	}
	
	public UserDataListResponseDTO getResidenceTypeList(UserDataListRequestDTO remitAPIReqDto) throws SiteValidationException {
		UserDataListResponseDTO residencyListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> residenceList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		residencyListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		residencyListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		residencyListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		residencyListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
				
		try
		{
			result  = cntCntrl.getResidenceTypeList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getResidenceTypeList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
				
				Map<String, String> residence = new HashMap<String, String>();
				residence.put("residenceCode", (temp[0] == null ? "":temp[0]));					
				residence.put("resTypeId", (temp[1] == null ? "":temp[1]));
				residence.put("residenceDesc",(temp[2] == null ? "":temp[2]));
				residence.put("displayOrder",""+(i+1));				
				
				residenceList.add(residence);	
			}
           	
			residencyListRespDTO.setHasNext("0");
			residencyListRespDTO.setResponseData(residenceList);
			residencyListRespDTO.setStatus("S");
			residencyListRespDTO.setMessage("Success");
		}
		else
		{
			residencyListRespDTO.setErrorCode("4003");
			residencyListRespDTO.setErrorMessage("No Records Found");
			residencyListRespDTO.setStatus("F");
		}
		
		return residencyListRespDTO;
	}
	
	public UserDataListResponseDTO getGenderList(UserDataListRequestDTO remitAPIReqDto) throws SiteValidationException {
		UserDataListResponseDTO genderListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> genderList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		genderListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		genderListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		genderListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		genderListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
				
		try
		{
			result  = cntCntrl.getGenderList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getGenderList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
				
				Map<String, String> gender = new HashMap<String, String>();
				gender.put("gender", (temp[0] == null ? "":temp[0]));					
				gender.put("genderCode", (temp[1] == null ? "":temp[1]));
				gender.put("genderDesc",(temp[2] == null ? "":temp[2]));
				gender.put("genderId",(temp[3] == null ? "":temp[3]));
				gender.put("displayOrder",""+(i+1));				
				
				genderList.add(gender);	
			}
           	
			genderListRespDTO.setHasNext("0");
			genderListRespDTO.setResponseData(genderList);
			genderListRespDTO.setStatus("S");
			genderListRespDTO.setMessage("Success");
		}
		else
		{
			genderListRespDTO.setErrorCode("4003");
			genderListRespDTO.setErrorMessage("No Records Found");
			genderListRespDTO.setStatus("F");
		}
		
		return genderListRespDTO;
	}
	
	public UserDataListResponseDTO getWorkExperienceList(UserDataListRequestDTO remitAPIReqDto) throws SiteValidationException {
		UserDataListResponseDTO workExpListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> workExperienceList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		workExpListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		workExpListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		workExpListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		workExpListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
				
		try
		{
			result  = cntCntrl.getWorkExperienceList(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword() == null ? "" : remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getWorkExperienceList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
				
				Map<String, String> workExperience = new HashMap<String, String>();
				workExperience.put("workExperience", (temp[0] == null ? "":temp[0]));					
				workExperience.put("workExperienceDesc", (temp[1] == null ? "":temp[1]));
				workExperience.put("workExpId",(temp[2] == null ? "":temp[2]));
				workExperience.put("displayOrder",""+(i+1));				
				
				workExperienceList.add(workExperience);	
			}
           	
			workExpListRespDTO.setHasNext("0");
			workExpListRespDTO.setResponseData(workExperienceList);
			workExpListRespDTO.setStatus("S");
			workExpListRespDTO.setMessage("Success");
		}
		else
		{
			workExpListRespDTO.setErrorCode("4003");
			workExpListRespDTO.setErrorMessage("No Records Found");
			workExpListRespDTO.setStatus("F");
		}
		
		return workExpListRespDTO;
	}
	
	public UserDataListResponseDTO getCorporate(UserDataListRequestDTO remitAPIReqDto) {
		UserDataListResponseDTO corpRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();
		ArrayList<Map<String,String>> corpList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		corpRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		corpRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		corpRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		corpRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = cntCntrl.getCorporate(remitAPIReqDto.getGroupId(),remitAPIReqDto.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getCorporate method ", "API_Profession.java","CountryEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);	
					
				Map<String, String> corpName = new HashMap<String, String>();
				corpName.put("ctId", temp[0]);					
				corpName.put("corpType", temp[1]);					
				corpName.put("corpName", temp[2]);
				corpName.put("displayOrder", temp[3]);
				corpList.add(corpName);	
			}
           	
			corpRespDTO.setHasNext("0");
			corpRespDTO.setResponseData(corpList);
			corpRespDTO.setStatus("S");
			corpRespDTO.setMessage("Success");
		}
		else
		{
			corpRespDTO.setErrorCode("4003");
			corpRespDTO.setErrorMessage("No Records Found");
			corpRespDTO.setStatus("F");
		}
		
		return corpRespDTO;
	}
	
	public UserDataListResponseDTO getReceiverFieldDetails(StateRequestDTO stateAPIReqDto) throws Throwable
	{	
		UserDataListResponseDTO stateListRespDTO = new UserDataListResponseDTO();
		CountryController cntCntrl = new CountryController();
		ArrayList<Map<String,String>> cntCurList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		stateListRespDTO.setRequestId(stateAPIReqDto.getRequestId());
		stateListRespDTO.setResponseType(stateAPIReqDto.getRequestType());
		stateListRespDTO.setGroupId(stateAPIReqDto.getGroupId());
		stateListRespDTO.setResponseId(stateAPIReqDto.getRemitRequestId());
		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(stateAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(stateAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(stateAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(stateAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", stateAPIReqDto.getCountryCode(), 2 ,2);
		
		if (null != stateAPIReqDto.getKeyword() && !("").equals(stateAPIReqDto.getKeyword()))
		{
			siteValidation.checkSpaceValueEntered("keyword", "keyword", stateAPIReqDto.getKeyword());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Country.java", "SiteValidation", null, Logger.WARNING, stateAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+stateAPIReqDto.getGroupId(), SQLRepository.getDBLanguage(stateAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		ArrayList countryData = new ArrayList();
		
		countryData.add(stateAPIReqDto.getGroupId() == null ? ""  : stateAPIReqDto.getGroupId());
		countryData.add(stateAPIReqDto.getCountryCode() == null ? ""  : stateAPIReqDto.getCountryCode());
		countryData.add(stateAPIReqDto.getKeyword() == null ? ""  : stateAPIReqDto.getKeyword());
		
		try
		{
			result  = cntCntrl.getGroupCountryBankMappingList(countryData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getGroupCountryBankMappingList()  ", "API_Country.java","CountryEP", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> country = new HashMap<String, String>();
				
				if("NI".equals(stateAPIReqDto.getGroupId()))
				{
					country.put("label", "Receiver "+temp[0] == null  ? "" : temp[0].trim());
					country.put("columnName", "recv"+temp[1] == null  ? "" : temp[1].trim());
				}
				else
				{
					country.put("label", temp[0] == null  ? "" : temp[0].trim());
					country.put("columnName", temp[1] == null  ? "" : temp[1].trim());
				}	
				
				country.put("isMandatory", temp[2] == null  ? "" : temp[2].trim());
				country.put("validation", temp[3] == null  ? "" : temp[3].trim());
				country.put("minLenth", temp[4] == null  ? "" : temp[4].trim());
				country.put("maxLenth", temp[5] == null  ? "" : temp[5].trim());
				country.put("defaultValue", temp[6] == null  ? "" : temp[6].trim());
				country.put("displayOrder", temp[7] == null  ? "" : temp[7].trim());
				country.put("apiName", temp[8] == null  ? "" : temp[8].trim());
				country.put("validationExp", temp[9] == null  ? "" : temp[9].trim());
				
				cntCurList.add(country);				
			}
           	
			stateListRespDTO.setHasNext("0");
			stateListRespDTO.setResponseData(cntCurList);
			stateListRespDTO.setStatus("S");
			stateListRespDTO.setMessage("Success");
		}
		else
		{
			Map<String, String> country = new HashMap<String, String>();

			country.put("label","Receiver Account Number");
			country.put("columnName","recvAccountNo");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","50");
			country.put("defaultValue","");
			country.put("displayOrder","0");
			
			cntCurList.add(country);

			country = new HashMap<String, String>();
			
			country.put("label","Receiver Account Type");
			country.put("columnName","recvAccountType");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","50");
			country.put("defaultValue","");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			
			country = new HashMap<String, String>();

			country.put("label","Receiver Bank Name");
			country.put("columnName","recvBankName");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","100");
			country.put("defaultValue","");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			country = new HashMap<String, String>();

			country.put("label","Receiver Branch Code");
			country.put("columnName","recvBankCode");
			country.put("isMandatory","Y");
			country.put("validation","AN");
			country.put("minLenth","1");
			country.put("maxLenth","20");
			country.put("defaultValue","");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			
			country = new HashMap<String, String>();
			
			country.put("label","Receiver bankAddress");
			country.put("columnName","recvBankAddress");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","250");
			country.put("defaultValue","NA");
			country.put("displayOrder","0");
			
			cntCurList.add(country);

			country = new HashMap<String, String>();
			
			country.put("label","Receiver Branch name");
			country.put("columnName","recvBankBranch");
			country.put("isMandatory","N");
			country.put("validation","AN");
			country.put("minLenth","2");
			country.put("maxLenth","300");
			country.put("defaultValue","NA");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			
			country = new HashMap<String, String>();
			
			country.put("label","Receiver Bank City");
			country.put("columnName","recvBankCity");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","100");
			country.put("defaultValue","NA");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			
			country = new HashMap<String, String>();

			country.put("label","Receiver Bank State");
			country.put("columnName","recvBankState");
			country.put("isMandatory","Y");
			country.put("validation","A");
			country.put("minLenth","2");
			country.put("maxLenth","100");
			country.put("defaultValue","NA");
			country.put("displayOrder","0");
			
			cntCurList.add(country);
			stateListRespDTO.setErrorCode("4003");
			//stateListRespDTO.setErrorMessage("No Records Found");
			stateListRespDTO.setResponseData(cntCurList);
			stateListRespDTO.setStatus("F");
		}
		
		return stateListRespDTO;
	}
}

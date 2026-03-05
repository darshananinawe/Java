package com.api.remitGuru.webapi.service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import com.api.remitGuru.webapi.entity.ErrorDataListRequestDto;
import com.api.remitGuru.webapi.entity.ErrorDataListResponseDto;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransFastIntegrations;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.ProcessPartnerRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;
import org.json.JSONArray;
import org.json.JSONObject;



public class ProcessingPartner {
	
public UserDataListResponseDTO getProcessingPartnerList(ProcessPartnerRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.ProcessingPartnerController grpCntCurCntrl = new com.api.remitGuru.web.controller.ProcessingPartnerController();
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
		
		if(remitAPIReqDto.getRecvCountryCode() !=null && !"".equals(remitAPIReqDto.getRecvCountryCode()))
		{
			siteValidation.checkMandatoryTxtbox("receiveCountry", "label.common.receiveCountry", remitAPIReqDto.getRecvCountryCode());
			siteValidation.checkStringValue("receiveCountry", "label.common.receiveCountry", remitAPIReqDto.getRecvCountryCode());
			siteValidation.validateLength("receiveCountry", "label.common.receiveCountry", remitAPIReqDto.getRecvCountryCode(), 2 ,2);
		}
		
		if(remitAPIReqDto.getRecvCurrencyCode() !=null && !"".equals(remitAPIReqDto.getRecvCurrencyCode()))
		{
			siteValidation.checkMandatoryTxtbox("receiveCurrency", "label.common.receiveCurrency", remitAPIReqDto.getRecvCurrencyCode());
			siteValidation.checkStringValue("receiveCurrency", "label.common.receiveCurrency", remitAPIReqDto.getRecvCurrencyCode());
			//siteValidation.validateLength("receiveCurrency", "label.common.receiveCurrency", remitAPIReqDto.getRecvCurrencyCode(), 2 ,2);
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
					
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "ProcessingPartner.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
						
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}		
		
		
		try
		{
			ArrayList alReq = new ArrayList();
			
			alReq.add(remitAPIReqDto.getGroupId());		//0
			alReq.add(remitAPIReqDto.getRecvCountryCode());//1
			alReq.add(remitAPIReqDto.getRecvCurrencyCode());//2
			alReq.add(remitAPIReqDto.getRecvMode());	//3
			alReq.add(remitAPIReqDto.getIsActive());	//4
			alReq.add("");								//Processing Partner //5
			
			result  = grpCntCurCntrl.getCntCurProcessingPartnerDtls(alReq);
			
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
				
				Map<String, String> country = new HashMap<String, String>();
				country.put("procPartner", temp[4]);
				country.put("isActive", temp[5]);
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

public HashMap<String, String> getMapErrorCodeFromProcPartnerError(ArrayList <String> exData) throws ParseException 
	{
	
		HashMap<String, String> procPartnerErrorResponse = new HashMap<String, String>();
		com.api.remitGuru.web.controller.ProcessingPartnerController grpCntCurCntrl = new com.api.remitGuru.web.controller.ProcessingPartnerController();
		
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String procPartner			= exData.get(1) == null ? "" : exData.get(1);
		String procErrorCode  		= exData.get(2) == null ? "" : exData.get(2);
		
		Logger.log("getMapErrorCodeFromProcPartnerError for the groupId:" + groupId + ",procPartner:" + procPartner+ ",procErrorCode:" + procErrorCode,"API_Transactions.java", "ProcPartnerErrorMap", null, Logger.INFO, groupId.toUpperCase());
	
		String drErrorCode  = "",drErrorMsg  = "";
		
		ArrayList accStatusReq = new ArrayList();
		ArrayList resMap = new ArrayList();
		
		accStatusReq.add(groupId);
		accStatusReq.add(procPartner);
		accStatusReq.add(procErrorCode);

		try 
		{
			resMap = grpCntCurCntrl.getMapErrorCodeFromProcPartnerError(accStatusReq);
		} 
		catch (Throwable t) 
		{
			Logger.log("ERROR  in calling  getMapErrorCodeFromProcPartnerError API for procPartner : " + procPartner,"ProcPartnerErrorMap.java", "ProcPartnerErrorMap", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("Response: getMapErrorCodeFromProcPartnerError for the groupId:" + groupId + " Res:" + resMap.size() ,"API_Transactions.java", "ProcPartnerErrorMap", null, Logger.INFO, groupId.toUpperCase());

		if (null != resMap && resMap.size() > 0) 	
		{
			String [] temp		= (String [])resMap.get(0);
			try
			{
				drErrorCode				= temp[0] == null ? "" : temp[0];
				drErrorMsg				= temp[1] == null ? "" : temp[1];
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: error in reading getMapErrorCodeFromProcPartnerError Records: ", "ProcPartnerErrorMap.java", "ProcPartnerErrorMap", t, Logger.CRITICAL);
			}
		}
		
		Logger.log("getMapErrorCodeFromProcPartnerError Parsed API Response DRerrorCode:" + drErrorCode + ",DRerrorMsg :" + drErrorMsg ,"ProcPartnerErrorMap.java", "ProcPartnerErrorMap", null, Logger.INFO, groupId);
		
		procPartnerErrorResponse.put("DRErrorCode", drErrorCode);
		procPartnerErrorResponse.put("DRErrorMsg", drErrorMsg);

		return procPartnerErrorResponse;	
	}

	public ErrorDataListResponseDto getErrorCodeMapList(ErrorDataListRequestDto errorDataListRequestDto)throws Throwable 
	{
		ErrorDataListResponseDto errorDataListResponseDto = new ErrorDataListResponseDto();
		com.api.remitGuru.web.controller.ProcessingPartnerController grpCntCurCntrl = new com.api.remitGuru.web.controller.ProcessingPartnerController();
		ArrayList<Map<String, String>> errorMapList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
	
		errorDataListResponseDto.setRequestId(errorDataListRequestDto.getRequestId());
		errorDataListResponseDto.setResponseType(errorDataListRequestDto.getRequestType());
		errorDataListResponseDto.setGroupId(errorDataListRequestDto.getGroupId());
		errorDataListResponseDto.setResponseId(errorDataListRequestDto.getRemitRequestId());
	
		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(errorDataListRequestDto.getRequestId());
		siteValidationRespDTO.setResponseType(errorDataListRequestDto.getRequestType());
		siteValidationRespDTO.setGroupId(errorDataListRequestDto.getGroupId());
		siteValidationRespDTO.setResponseId(errorDataListRequestDto.getRemitRequestId());
	
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
	
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) 
		{
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) 
			{
	
				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";
	
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());
	
				errorList.add(errorData);
			}
	
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_ErrorDetails.java","SiteValidation", null, Logger.WARNING, errorDataListResponseDto.getGroupId());
	
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
			EnvProperties.getMessage("message.sitevalidation.fail_" + errorDataListRequestDto.getGroupId(),SQLRepository.getDBLanguage(errorDataListResponseDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
	  }
		// SiteValidation
	
		try
		{	
			result = grpCntCurCntrl.getErrorCodeMapDetails(errorDataListRequestDto.getGroupId(),errorDataListRequestDto.getProcPartner(),errorDataListRequestDto.getErrorCode(),errorDataListRequestDto.getErrorDesc());		
			Logger.log("2083 Error in getting ErrorCodeMapDetails : " + errorDataListRequestDto,"ErrorDetails.java", "ErrorCodeMap", null, Logger.ERROR,errorDataListRequestDto.getGroupId().toUpperCase());
			
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in getErrorCodeMapDetails()  ", "API_ErrorDetails.java", "ErrorCodeMap", t,Logger.CRITICAL, errorDataListRequestDto.getGroupId());
		}
	
		if (result != null && result.size() > 0)
		{
			for (int i = 0; i < result.size(); i++)
			{
				String[] temp = (String[]) result.get(i);
	
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("DRErrorCode", temp[0]);
				errorData.put("DRErrorDesc", temp[1]);
				errorData.put("ProcPartnerErrorCode", temp[2]);
				errorData.put("ProcPartnerErrorDesc", temp[3]);
				errorData.put("ProcessingPartner", temp[4]);
				errorData.put("isActive", temp[5]);
	
				errorList.add(errorData);
			}
	
			errorDataListResponseDto.setHasNext("0");
			errorDataListResponseDto.setResponseData(errorList);
			errorDataListResponseDto.setStatus("S");
			errorDataListResponseDto.setMessage("Success");
		}
		else
		{
			errorDataListResponseDto.setErrorCode("4003");
			errorDataListResponseDto.setErrorMessage("No Records Found");
			errorDataListResponseDto.setStatus("F");
		}
	
		return errorDataListResponseDto;
	}

	public HashMap<String, String> getAllProcessingPartnerRate(ArrayList <String> exData)
	{
	
		HashMap<String, String> procPartnerErrorResponse = new HashMap<String, String>();
		com.api.remitGuru.web.controller.ProcessingPartnerController grpCntCurCntrl = new com.api.remitGuru.web.controller.ProcessingPartnerController();
		
		String groupId				    = exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode			= exData.get(1) == null ? "" : exData.get(1);
		String sendCurrencyCode			= exData.get(2) == null ? "" : exData.get(2);
		String recvCountryCode  		= exData.get(3) == null ? "" : exData.get(3);
		String recvCurrencyCode			= exData.get(4) == null ? "" : exData.get(4);
		String recvMode			        = exData.get(5) == null ? "" : exData.get(5);
		
		Logger.log("Input received  for the groupId:" + groupId + ",sendCountryCode:" + sendCountryCode+ ",recvCountryCode:" + recvCountryCode+",recvCurrencyCode:" + recvCurrencyCode+",recvMode:" +recvMode,"ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO, groupId.toUpperCase());
	
		
		ArrayList activeProcPartReq = new ArrayList();
		ArrayList activeProcPartRes = new ArrayList();
		
		activeProcPartReq.add(groupId);
		activeProcPartReq.add(recvCountryCode);
		activeProcPartReq.add(recvCurrencyCode);
		activeProcPartReq.add(recvMode);
		
		try 
		{
			activeProcPartRes = grpCntCurCntrl.getAllProcessingPartnerRate(activeProcPartReq);
		} 
		catch (Throwable t) 
		{
			Logger.log("ERROR  in calling  getMapErrorCodeFromProcPartnerError API for procPartner : " + sendCountryCode,"ProcessingPartner.java", "ProcessingPartner", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("Active Corridor for "+recvCountryCode+"-"+recvCurrencyCode+"-"+recvMode+"-size:"+activeProcPartRes.size(), "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);

		String procPartner="",terrapayExRate="",moneygramExRate="",hellopaisaExRate="",transfastExRate="",ezremitExRate="";
		
		if (activeProcPartRes != null && activeProcPartRes.size() > 0)
		{
			for(int i = 0; i < activeProcPartRes.size(); i++)
			{
				String[] temp = (String[]) activeProcPartRes.get(i);

				procPartner = temp[0] == null ? "" : temp[0];
				 
				Logger.log("Active Corridor for "+i+"-procPartner:"+procPartner, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
				 
				 if (procPartner.equalsIgnoreCase("TERRAPAY")) 
				 {        
					com.api.remitGuru.component.util.TerrapayIntegration tpObj = new com.api.remitGuru.component.util.TerrapayIntegration();
					 
	                ArrayList<String> terrapayRateData = new ArrayList<String>();
					HashMap<String, String> rateResponse = new HashMap<>();
						
					terrapayRateData.add(groupId);
					terrapayRateData.add(sendCurrencyCode);
						
					try
					{
						rateResponse = tpObj.terrapayFetchRate(terrapayRateData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling terrapayFetchRate " , "ProcessingPartner.java", "ProcessingPartner", t, Logger.CRITICAL,groupId);
					}
						
					Logger.log("terrapayRate Integration rateResponse : "+rateResponse, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
						
					if(null != rateResponse && rateResponse.size() > 0)
					{	
						terrapayExRate = rateResponse.get(recvCountryCode+"-"+recvCurrencyCode) == null ? "" : rateResponse.get(recvCountryCode+"-"+recvCurrencyCode);
							
						Logger.log("TerrapayExRate : "+recvCountryCode+"-"+recvCurrencyCode+":"+terrapayExRate, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
					}
					procPartnerErrorResponse.put(procPartner, terrapayExRate);
				 }
				 else if(procPartner.equalsIgnoreCase("MONEYGRAM")) 
				 {        
					com.api.remitGuru.component.util.MoneygramIntegration mgObj = new com.api.remitGuru.component.util.MoneygramIntegration();
						 
			        ArrayList<String> moneygramRateData = new ArrayList<String>();
			        HashMap<String, String> rateResponse = new HashMap<>();
								
					moneygramRateData.add(groupId);
					moneygramRateData.add("1234567890");//userId_onlyfor daemon
					moneygramRateData.add("Daemon");//nickName
					moneygramRateData.add("1");
					moneygramRateData.add(recvCountryCode);
					moneygramRateData.add(recvCurrencyCode);
					moneygramRateData.add(recvMode);//DC,MW,CP
					moneygramRateData.add("false");
					moneygramRateData.add("");//timestamp
					moneygramRateData.add(sendCurrencyCode);//enteredAmtCurrency
					moneygramRateData.add(sendCurrencyCode);//sendCountryCurrency both same for daemon
								
					try
					{
						rateResponse = mgObj.moneygramFeeLookup(moneygramRateData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling moneygramFeeLookup " , "ProcessingPartner.java", "ProcessingPartner", t, Logger.CRITICAL,groupId);
					}
								
					Logger.log("moneygramRate Integration rateResponse : "+rateResponse, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
								
					if(null != rateResponse && rateResponse.size() > 0)
					{	
						moneygramExRate 	= rateResponse.get("exRate") == null ? ""  : rateResponse.get("exRate");
						Logger.log("moneygramExRate : "+recvCountryCode+"-"+recvCurrencyCode+":"+moneygramExRate, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
					}
					procPartnerErrorResponse.put(procPartner, moneygramExRate);
				 } 
				 else if(procPartner.equalsIgnoreCase("HELLOPAISA")) 
				 {        
					com.api.remitGuru.component.util.HelloPaisaIntegration hpObj = new com.api.remitGuru.component.util.HelloPaisaIntegration();
					String recvCurrecyRateBase=""; 
					ArrayList<String> hellopaisaRateData = new ArrayList<String>();
					HashMap<String, String> rateResponse = new HashMap<>();
					
					//get conversion factor 
					String conversionFactor = EnvProperties.getPropertyValue(sendCurrencyCode+"_TO_USD") == null ? "" : EnvProperties.getPropertyValue(sendCurrencyCode+"_TO_USD");
		 			BigDecimal bdConversionFactor= new BigDecimal("0.0");
		 			
		 			if (null != conversionFactor && !"".equalsIgnoreCase(conversionFactor))
		 			{
		 				bdConversionFactor = new BigDecimal(conversionFactor).setScale(6);
		 			}
		 			
		 			Logger.log("HelloPaisa Conversion Factor-"+conversionFactor+":"+bdConversionFactor, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
		 			
		 			if (null != bdConversionFactor && !"".equals(""+bdConversionFactor))
		 			{
		 				//call integration
		 				
		 				hellopaisaRateData.add(groupId);
			            hellopaisaRateData.add("-7");
								
			            try
			            {
			            	rateResponse = hpObj.helloPaisaGetRate(hellopaisaRateData);
			            }
			            catch(Throwable t)
			            {	
			            	Logger.log("ERROR  in calling helloPaisaGetRate " , "ProcessingPartner.java", "ProcessingPartner", t, Logger.CRITICAL,groupId);
			            }
			            
			            Logger.log("HelloPaisaGetRate Integration rateResponse : "+rateResponse, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
								
			            if(null != rateResponse && rateResponse.size() > 0)
			            {	
							recvCurrecyRateBase = rateResponse.get(recvCurrencyCode) == null ? "" : rateResponse.get(recvCurrencyCode);
			            }
			            
						Logger.log("Hellopaisa Base Rate-"+recvCountryCode+"-"+recvCurrencyCode+":"+recvCurrecyRateBase, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);

			            //calculation 
			        	BigDecimal recvRate = new BigDecimal(recvCurrecyRateBase).setScale(6, 1);
						BigDecimal finalRecvRate = bdConversionFactor.multiply(recvRate).setScale(6, 1);
						Logger.log("Hellopaisa Final Rate  :"+recvCountryCode+"-"+recvCurrencyCode+":"+finalRecvRate, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
						hellopaisaExRate=""+finalRecvRate;
						
		 			}
					procPartnerErrorResponse.put(procPartner, hellopaisaExRate);
				 }
				 else if(procPartner.equalsIgnoreCase("USIMONEY")) 
				 {        
					com.api.remitGuru.component.util.UsiMoneyIntegration usiObj = new com.api.remitGuru.component.util.UsiMoneyIntegration();
					String apiStatus="",rate="", usiMoneySourceCurrency="",finalExRate="";	
					usiMoneySourceCurrency = EnvProperties.getPropertyValue("USIMONEY_SEND_CURRENCY") == null ? "" : EnvProperties.getPropertyValue("USIMONEY_SEND_CURRENCY");
					String bhdToUsd = EnvProperties.getPropertyValue("USIMONEY_USD_TO_BHD") == null ? "2.65" : EnvProperties.getPropertyValue("USIMONEY_USD_TO_BHD");
					BigDecimal conversionRate = new BigDecimal(bhdToUsd).setScale(4, 1);
					
		            HashMap<String, String> rateResponse = new HashMap<>();
		            ArrayList<String> usimoneyRateData = new ArrayList<String>();
		            
					usimoneyRateData.add(groupId);
					usimoneyRateData.add("-7");
					usimoneyRateData.add(sendCountryCode);
					usimoneyRateData.add(usiMoneySourceCurrency); //usimoney set source currency
					usimoneyRateData.add(recvCountryCode);
					usimoneyRateData.add(recvCurrencyCode);
									
					try
					{
						rateResponse = usiObj.usiMoneyGetRate(usimoneyRateData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling usiMoneyGetRate " , "ProcessingPartner.java", "ProcessingPartner", t, Logger.CRITICAL,groupId);
					}
									
					Logger.log("usiMoneyGetRate Integration rateResponse : "+rateResponse, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
									
					if(null != rateResponse && rateResponse.size() > 0)
					{
						apiStatus 	= rateResponse.get("apiStatus") == null ? ""  : rateResponse.get("apiStatus");
						
						Logger.log("usiMoneyGetRate Integration ApiStatus : "+apiStatus, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);

						if ("SUCCESS".equalsIgnoreCase(apiStatus))
						{
							if("DC".equalsIgnoreCase(recvMode))
							{
								rate 	= rateResponse.get("account") == null ? ""  : rateResponse.get("account");
							}
							else if("MW".equalsIgnoreCase(recvMode))
							{
								rate 	= rateResponse.get("mobile_transfer") == null ? ""  : rateResponse.get("mobile_transfer");
							}
							else if("CP".equalsIgnoreCase(recvMode))
							{
								rate 	= rateResponse.get("cash_collection") == null ? ""  : rateResponse.get("cash_collection");
							}
							
							BigDecimal resRate = new BigDecimal(rate).setScale(6, 1);
							
							BigDecimal dbFxRate = conversionRate.multiply(resRate).setScale(6, 1);

							finalExRate = ""+dbFxRate;
							
							Logger.log("USIMONEY RATE : "+finalExRate, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
						}
					}	
					procPartnerErrorResponse.put(procPartner, finalExRate);
			     }
				 else if ("BATELCO".equalsIgnoreCase(procPartner))
				 {
					TransFastIntegrations tfIntegrations = new TransFastIntegrations();
					ArrayList<String> transfastRateData = new ArrayList<String>();
					HashMap<String, String> resMap = new HashMap<String, String>();

					String rateResponse = "",paymentModeId="";

					transfastRateData.add(groupId);
					transfastRateData.add("");
					transfastRateData.add(sendCountryCode);
					transfastRateData.add(sendCurrencyCode);
					transfastRateData.add(recvCountryCode);
					transfastRateData.add(recvCurrencyCode);
						
					try
					{
						rateResponse = tfIntegrations.transFastCountryRateIntegration(transfastRateData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling transFastCountryRateIntegration: " , "ProcessingPartner.java", "ProcessingPartner", t, Logger.CRITICAL,groupId);
					}
						
					Logger.log("TransFast Rate Integration rateResponse : "+rateResponse, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);

					if(null != rateResponse && !"".equals(rateResponse))
					{
						try
						{
								resMap = parseTransfastRateResponse(rateResponse,recvCountryCode,recvCurrencyCode);
						}
						catch(Throwable t)
						{	
								Logger.log("ERROR  in parseTransfastRateResponse" , "ProcessingPartner.java", "ProcessingPartner", t, Logger.CRITICAL,groupId);
						}
					}
					
					Logger.log("TransFast Rate Integration Parse Response : "+resMap, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
							
					if(!"".equals(recvMode))
					{
						if("DC".equals(recvMode))
						{
							paymentModeId ="C";
						}
						else if("CP".equals(recvMode))
						{
							paymentModeId ="2";
						}
						else if("MW".equals(recvMode))
						{
							paymentModeId ="G";
						}
					}
						
					if(null != resMap && resMap.size() > 0)
					{	
						transfastExRate = resMap.get("StartRate_"+paymentModeId) == null ? "" : resMap.get("StartRate_"+paymentModeId);
					}
					
					Logger.log("TRANSFAST RATE : "+transfastExRate, "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO,groupId);
					
					procPartnerErrorResponse.put(procPartner, transfastExRate);
				 }
			}
		}
		return procPartnerErrorResponse;	
	}
	
	public  HashMap<String, String> parseTransfastRateResponse(String res,String recvCountryCode,String recvCurrencyCode)
	{
		HashMap<String, String> requestDataHm	= new HashMap<String, String>();
		
		try
		{
			if(null != res && !"".equals(res))
			{
				JSONObject jsonobject1 =  new JSONObject(res);
				
				JSONArray ary = jsonobject1.getJSONArray("Rates");
				
				for (int i = 0; i < ary.length(); i++) 
				{
					JSONObject jsonobject = ary.getJSONObject(i);
				   
					if(recvCountryCode.equals(jsonobject.getString("ReceiveCountryIsoCode")) && recvCurrencyCode.equals(jsonobject.getString("ReceiveCurrencyIsoCode")))
					{
						requestDataHm.put("ModeOfPaymentId", jsonobject.getString("ModeOfPaymentId"));
						requestDataHm.put("StartRate_"+jsonobject.getString("ModeOfPaymentId"), ""+jsonobject.getDouble("StartRate"));
						requestDataHm.put("EndRate_"+jsonobject.getString("ModeOfPaymentId"), ""+jsonobject.getDouble("EndRate"));
					}
				}
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in parseTransfastRateResponse response  :" + res, "ProcessingPartner.java", "ProcessingPartner", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
}

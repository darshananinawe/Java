package com.api.remitGuru.webapi.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.AlfaNowIntegrations;
import com.api.remitGuru.component.util.Base64Coder;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Integrations;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.NameMatch;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.ViAmericaIntegrations;
import com.api.remitGuru.component.util.WiseIntegrations;
import com.api.remitGuru.component.util.XmlParser;
import com.api.remitGuru.component.util.YesBankIntegrations;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.GroupCustomerRiskLimitController;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.ViAmericaIntegrationController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.ApiDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.CanadaPostRequestDTO;
import com.api.remitGuru.webapi.entity.DocUploadFileResDTO;
import com.api.remitGuru.webapi.entity.ExperianRequestDTO;
import com.api.remitGuru.webapi.entity.ExperianVerificationResponseDTO;
import com.api.remitGuru.webapi.entity.NetVerifyInitiateRequestDTO;
import com.api.remitGuru.webapi.entity.NetVerifyInitiateResponseDTO;
import com.api.remitGuru.webapi.entity.NetVerifyRequestDTO;
import com.api.remitGuru.webapi.entity.NetVerifyResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RoyalMailRequestDTO;
import com.api.remitGuru.webapi.entity.ShiuftiProOnSiteRequestDTO;
import com.api.remitGuru.webapi.entity.ShuftiProOffSiteRequestDTO;
import com.api.remitGuru.webapi.entity.ShuftiProRequestDTO;
import com.api.remitGuru.webapi.entity.ShuftiProResponseDTO;
import com.api.remitGuru.webapi.entity.SofotDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.TUVerificationResponseDTO;
import com.api.remitGuru.webapi.entity.TouchIdRequestDTO;
import com.api.remitGuru.webapi.entity.TouchIdResponseDTO;
import com.api.remitGuru.webapi.entity.TransUnionRequestDTO;
import com.api.remitGuru.webapi.entity.TransUnionResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataListRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.UserDocDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.UserDocDetailsResponseDTO;
import com.api.remitGuru.webapi.entity.UserDocUploadDTO;
import com.api.remitGuru.webapi.entity.UserDocUploadResponseDTO;
import com.api.remitGuru.webapi.entity.UserDocUploadTxnRequestDTO;
import com.api.remitGuru.webapi.entity.UserRiskAnswer;
import com.api.remitGuru.webapi.entity.UserRiskCalcResponseDTO;
import com.api.remitGuru.webapi.entity.UserRiskQuestainaireRequestDTO;
import com.api.remitGuru.webapi.entity.UserRiskQuestions;
import com.api.remitGuru.webapi.entity.ViAmericaRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaUploadDocRequestDTO;
import com.api.remitGuru.webapi.entity.WiseIntegrationRequestDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionJavaScript;



public class Verifications {
	
	public NetVerifyInitiateResponseDTO netverifyInitiate(NetVerifyInitiateRequestDTO netVerifyReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		NetVerifyInitiateResponseDTO remitAPIRespDTO = new NetVerifyInitiateResponseDTO();
	
		remitAPIRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("succuessUrl", "succuessUrl", netVerifyReqDto.getSuccessUrl());
		siteValidation.validateUrl("succuessUrl", "succuessUrl", netVerifyReqDto.getSuccessUrl());
		siteValidation.checkMandatoryTxtbox("errorUrl", "errorUrl", netVerifyReqDto.getErrorUrl());
		siteValidation.validateUrl("errorUrl", "errorUrl", netVerifyReqDto.getErrorUrl());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", netVerifyReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", netVerifyReqDto.getUserId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(netVerifyReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verifications.java", "SiteValidation", null, Logger.WARNING,netVerifyReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+netVerifyReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		ArrayList<String>  respResult = new ArrayList<String>();
		Integrations integrations = new Integrations();
		respResult = integrations.netVerifyIntegration(netVerifyReqDto);			
		
		String timeStamp = "", redirectUrl = "", transactionReference = "", jumioInsertId = "", errorCode ="", errorMessage = "";
		
		if(respResult != null && respResult.size() > 0)
		{
			//authorizationToken		= (String)responseHm.get("authorizationToken");
			timeStamp				= (String)respResult.get(1);
			redirectUrl				= (String)respResult.get(2);
			transactionReference	= (String)respResult.get(3);
			jumioInsertId			= (String)respResult.get(4);
			errorCode				= (String)respResult.get(5);
			errorMessage			= (String)respResult.get(6);
			
			if("".equals(errorCode) && !redirectUrl.equals(""))
			{
				remitAPIRespDTO.setTransactionReference(transactionReference);
				remitAPIRespDTO.setRedirectUrl(redirectUrl);
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setNoofAttempts("" + jumioInsertId);
			}
			else
			{
				remitAPIRespDTO.setTransactionReference("");
				remitAPIRespDTO.setRedirectUrl("");
				remitAPIRespDTO.setErrorCode(errorCode);
				remitAPIRespDTO.setErrorMessage(errorMessage);
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setNoofAttempts("" + jumioInsertId);
			}
			
			Logger.log("jumio initiate timeStamp: "+timeStamp +" redirectUrl: "+redirectUrl+" transactionReference: "+transactionReference, "API_Verifications.java", "Verifications",null, Logger.INFO,netVerifyReqDto.getGroupId());
		}			
		else
		{
			remitAPIRespDTO.setErrorCode("9013");
			remitAPIRespDTO.setErrorMessage("Error in Jumio verifiaction");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}

	public RemitAPIResponseDTO updateNetVerifyAuthResponse(NetVerifyRequestDTO netVerifyReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		NetVerifyResponseDTO remitAPIRespDTO = new NetVerifyResponseDTO();
	
		remitAPIRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("netVerifyResponse", "netVerifyResponse", netVerifyReqDto.getNetverifyResponse());
		siteValidation.validateBase64Format("netVerifyResponse", "netVerifyResponse", netVerifyReqDto.getNetverifyResponse());
				
		siteValidation.checkMandatoryTxtbox("userId", "userId", netVerifyReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", netVerifyReqDto.getUserId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(netVerifyReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,netVerifyReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+netVerifyReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		netVerifyReqDto.setNetverifyResponse(base64.decodeString(netVerifyReqDto.getNetverifyResponse()));
		
		ArrayList<String> regData =new ArrayList<String>();
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		JSONObject jsonObject = new JSONObject(netVerifyReqDto.getNetverifyResponse());

		Logger.log("jumio auth Response: "+netVerifyReqDto.getNetverifyResponse()+"\n jsonObject : "+jsonObject.toString(), "API_Verifications.java", "Verifications",null, Logger.INFO,netVerifyReqDto.getGroupId());	

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(netVerifyReqDto.getNetverifyResponse());
		Map<String,String> responseHm = trjsonp.readJSONRequestData(reqData);	
		
		String timeStamp = "", redirectUrl = "", transactionReference = "";
		
		//authorizationToken		= (String)responseHm.get("authorizationToken");
		timeStamp				= (String)responseHm.get("timestamp");
		redirectUrl				= (String)responseHm.get("redirectUrl");
		transactionReference	= (String)responseHm.get("transactionReference");
		
		Logger.log("timeStamp: "+timeStamp +" redirectUrl: "+redirectUrl+" transactionReference: "+transactionReference, "API_Verifications.java", "Verifications",null, Logger.INFO,netVerifyReqDto.getGroupId());

		if(transactionReference != null && !transactionReference.equals(""))
		{
			ArrayList<String> jumioDataList = new ArrayList<String>();

			jumioDataList.add(netVerifyReqDto.getGroupId());//0 strGroupId
			jumioDataList.add(netVerifyReqDto.getUserId());//1 userId
			jumioDataList.add(netVerifyReqDto.getUserId());//2 loginId 				
			jumioDataList.add("");//3 authorizationToken
			jumioDataList.add(timeStamp);//4 requestTimeStamp
			jumioDataList.add(redirectUrl);//5 clientRedirectUrl
			jumioDataList.add(transactionReference);//6 merchantIdScanReference
			jumioDataList.add("");//7 idScanStatus
			jumioDataList.add("");//8 verificationStatus
			jumioDataList.add("");//9 idScanSource
			jumioDataList.add("");//10 idCountry
			jumioDataList.add("");//11 idType
			jumioDataList.add(netVerifyReqDto.getNetverifyResponse());//12	response
			jumioDataList.add("");//13 callbackResponse
			jumioDataList.add("");//14 idScanImage
			jumioDataList.add("");//15 idScanImageBackside
			jumioDataList.add("");//16 idScanImageFace

			int jumioInsertId	= -1;

			try
			{
				jumioInsertId = grpCustRiskLimitCtrl.insertNetverifyAuthData(jumioDataList);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertJumioNetverifyData()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,netVerifyReqDto.getGroupId());
			}
			
			Logger.log("jumioInsertId: "+jumioInsertId, "API_Verifications.java", "Verifications", null, Logger.INFO,netVerifyReqDto.getGroupId());
			
			if(jumioInsertId != -1)
			{
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setNoofAttempts("" + jumioInsertId);
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("Error in storing NetVerify Data");
				remitAPIRespDTO.setStatus("F");
			}
		}			
		else
		{
			remitAPIRespDTO.setErrorCode("9013");
			remitAPIRespDTO.setErrorMessage("Missing parameter in NetVerify response data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}
	
	public RemitAPIResponseDTO updateNetVerifyResponse(NetVerifyRequestDTO netVerifyReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
	
		remitAPIRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("netVerifyResponse", "netVerifyResponse", netVerifyReqDto.getNetverifyResponse());
		siteValidation.validateBase64Format("netVerifyResponse", "netVerifyResponse", netVerifyReqDto.getNetverifyResponse());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(netVerifyReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,netVerifyReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+netVerifyReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		netVerifyReqDto.setNetverifyResponse(base64.decodeString(netVerifyReqDto.getNetverifyResponse()));
		
		ArrayList<String> regData =new ArrayList<String>();
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		JSONObject jsonObject = new JSONObject(netVerifyReqDto.getNetverifyResponse());

		Logger.log("jumio basic Response : "+netVerifyReqDto.getNetverifyResponse()+"\n jsonObject : "+jsonObject.toString(), "API_Verifications.java", "Verifications",null, Logger.INFO,netVerifyReqDto.getGroupId());	

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(netVerifyReqDto.getNetverifyResponse());
		Map<String,String> responseHm = trjsonp.readJSONRequestData(reqData);	
		
		String transactionStatus = "" , errorCode = "", transactionReference = "", errorDesc = "";
	
		transactionStatus		= (String)responseHm.get("transactionStatus");
		errorCode				= (String)responseHm.get("errorCode");
		transactionReference	= (String)responseHm.get("transactionReference");
		
		if(errorCode == null)
			errorCode = "";
		
		Logger.log("userId : " + netVerifyReqDto.getUserId() + "transactionStatus: " + transactionStatus + " transactionReference: "+transactionReference, "API_Verifications.java", "Verifications", null , Logger.INFO,netVerifyReqDto.getGroupId());

		if(transactionReference != null && !transactionReference.equals(""))
		{
			ArrayList<String> jumioDataList = new ArrayList<String>();
			
			if(errorCode.equals("9100"))
				 errorDesc = "Error occurred on our server.";
			else if(errorCode.equals("9200"))
				 errorDesc = "Authorization token missing, invalid, or expired.";
			else if(errorCode.equals("9210"))
				 errorDesc = "Session expired after the user journey started.";
			else if(errorCode.equals("9300"))
				 errorDesc = "Error occurred transmitting image to our server.";
			else if(errorCode.equals("9400"))
				 errorDesc = "Error occurred during verification step.";
			else if(errorCode.equals("9800"))
				 errorDesc = "User has no network connection.";
			else if(errorCode.equals("9801"))
				 errorDesc = "Unexpected error occurred in the client.";
			else if(errorCode.equals("9810"))
				 errorDesc = "Problem while communicating with our server.";
			else if(errorCode.equals("9820"))
				 errorDesc = "Camera unavailable.";
			else if(errorCode.equals("9821"))
				 errorDesc = "The Authentication capture process failed after 3 attempts.";
			else if(errorCode.equals("9836"))
				 errorDesc = "No acceptable submission in 3 attempts.";
			else 
				 errorDesc = "";
			
			jumioDataList.add(netVerifyReqDto.getGroupId());//0 strGroupId
			jumioDataList.add(transactionReference);
			jumioDataList.add(transactionStatus);
			jumioDataList.add(errorCode);		
			jumioDataList.add(errorDesc);

			int updateResult = -1;

			try
			{
				updateResult = grpCustRiskLimitCtrl.updateNetVerifyResponse(jumioDataList);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertJumioNetverifyData()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,netVerifyReqDto.getGroupId());
			}
			
			Logger.log("jumio basic updateResult: "+updateResult, "API_Verifications.java", "Verifications", null, Logger.INFO,netVerifyReqDto.getGroupId());
			
			if(updateResult != -1 )
			{
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("Error in updating NetVerify Data");
				remitAPIRespDTO.setStatus("F");
			}
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9013");
			remitAPIRespDTO.setErrorMessage("Missing parameter in NetVerify response data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}
	
	public RemitAPIResponseDTO updateNetVerifyCallBackResponse(NetVerifyRequestDTO netVerifyReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		RGUserController userCntrl = new RGUserController();
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
	
		remitAPIRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("netVerifyResponse", "netVerifyResponse", netVerifyReqDto.getNetverifyResponse());
		siteValidation.validateBase64Format("netVerifyResponse", "netVerifyResponse", netVerifyReqDto.getNetverifyResponse());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(netVerifyReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,netVerifyReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+netVerifyReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		netVerifyReqDto.setNetverifyResponse(base64.decodeString(netVerifyReqDto.getNetverifyResponse()));
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		JSONObject jsonObject = new JSONObject(netVerifyReqDto.getNetverifyResponse());

		Logger.log("jumio callBack Response: "+netVerifyReqDto.getNetverifyResponse()+"\n jsonObject : "+jsonObject.toString(), "API_Verifications.java", "Verifications",null, Logger.INFO,netVerifyReqDto.getGroupId());	

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(netVerifyReqDto.getNetverifyResponse());
		Map<String,String> responseHm = trjsonp.readJSONRequestData(reqData);	
		
		String idScanStatus = "" , jumioIdScanReference = "", rejectReasonCode = "", verificationStatus = "", idScanSource = "", idCountry = "", idType = "", 
				idExpiry = "",idDob = "" , idCheckSignature = "", idCheckDataPositions = "", idCheckHologram = "",idCheckMicroprint = "", idCheckDocumentValidation = "", 
				idFirstName = "", idScanImage ="", idNumber = "", idScanImageBackside = "", callbackDate= "", transactionDate = "",  idCheckSecurityFeatures = "", 
				idCheckMRZcode = "", firstAttemptDate = "", clientIp = "", callBackType = "", idLastName = "", idScanImageFace = "", similarity = "",
				rejectReasonDescription = "",rejectReason = "", rejectReasonDetailsCode = "", rejectReasonDetailsDescription = "", jumioStatus = "", identityVerification = "",
				userId = "", firstName = "",lastName = "", failReason = "", dob = "";
		idScanStatus			= responseHm.get("idScanStatus") == null ? "" : (String)responseHm.get("idScanStatus");
		jumioIdScanReference	= responseHm.get("jumioIdScanReference") == null ? "" : (String)responseHm.get("jumioIdScanReference");
		
		rejectReason		= responseHm.get("rejectReason") == null ? "" : (String)responseHm.get("rejectReason");
		
		if(null != rejectReason  && !"".equals(rejectReason))
		{
			reqData = new ArrayList<String>();
			reqData.add(rejectReason);
			
			Map<String,String> extraParamHm = trjsonp.readJSONRequestData(reqData);
			
			if(null != extraParamHm && extraParamHm.size() > 0)
				responseHm.putAll(extraParamHm);
		}
		
		rejectReasonCode		= responseHm.get("rejectReasonCode") == null ? "" : (String)responseHm.get("rejectReasonCode");
		rejectReasonDescription	= responseHm.get("rejectReasonDescription") == null ? "" : (String)responseHm.get("rejectReasonDescription");
		rejectReasonDetailsCode	= responseHm.get("rejectReasonDetailsCode") == null ? "" : (String)responseHm.get("rejectReasonDetailsCode");
		rejectReasonDetailsDescription = responseHm.get("rejectReasonDetailsDescription") == null ? "" : (String)responseHm.get("rejectReasonDetailsDescription");
		
		verificationStatus		= responseHm.get("verificationStatus") == null ? "" : (String)responseHm.get("verificationStatus");
		idScanSource			= responseHm.get("idScanSource") == null ? "" : (String)responseHm.get("idScanSource");
		idCountry				= responseHm.get("idCountry") == null ? "" : (String)responseHm.get("idCountry");
		idType					= responseHm.get("idType") == null ? "" : (String)responseHm.get("idType");
		idExpiry				= responseHm.get("idExpiry") == null ? "" : (String)responseHm.get("idExpiry");
		idDob					= responseHm.get("idDob") == null ? "" : (String)responseHm.get("idDob");
		idCheckSignature		= responseHm.get("idCheckSignature") == null ? "" : (String)responseHm.get("idCheckSignature");
		idCheckDataPositions	= responseHm.get("idCheckDataPositions") == null ? "" : (String)responseHm.get("idCheckDataPositions");
		idCheckHologram			= responseHm.get("idCheckHologram") == null ? "" : (String)responseHm.get("idCheckHologram");
		idCheckMicroprint		= responseHm.get("idCheckMicroprint") == null ? "" : (String)responseHm.get("idCheckMicroprint");
		idCheckDocumentValidation= responseHm.get("idCheckDocumentValidation") == null ? "" : (String)responseHm.get("idCheckDocumentValidation");
		idFirstName				= responseHm.get("idFirstName") == null ? "" : (String)responseHm.get("idFirstName");
		idScanImage				= responseHm.get("idScanImage") == null ? "" : (String)responseHm.get("idScanImage");
		idNumber				= responseHm.get("idNumber") == null ? "" : (String)responseHm.get("idNumber");		
		idScanImageBackside		= responseHm.get("idScanImageBackside") == null ? "" : (String)responseHm.get("idScanImageBackside");
		callbackDate			= responseHm.get("callbackDate") == null ? "" : (String)responseHm.get("callbackDate");
		transactionDate			= responseHm.get("transactionDate") == null ? "" : (String)responseHm.get("transactionDate");
		idCheckSecurityFeatures	= responseHm.get("idCheckSecurityFeatures") == null ? "" : (String)responseHm.get("idCheckSecurityFeatures");
		idCheckMRZcode			= responseHm.get("idCheckMRZcode") == null ? "" : (String)responseHm.get("idCheckMRZcode");
		firstAttemptDate		= responseHm.get("firstAttemptDate") == null ? "" : (String)responseHm.get("firstAttemptDate");
		clientIp				= responseHm.get("clientIp") == null ? "" : (String)responseHm.get("clientIp");
		callBackType			= responseHm.get("callBackType") == null ? "" : (String)responseHm.get("callBackType");
		idLastName				= responseHm.get("idLastName") == null ? "" : (String)responseHm.get("idLastName");
		idScanImageFace			= responseHm.get("idScanImageFace") == null ? "" : (String)responseHm.get("idScanImageFace");
		
		identityVerification	= responseHm.get("identityVerification") == null ? "" : (String)responseHm.get("identityVerification");
		
		if(null != identityVerification && !"".equals(identityVerification))
		{
			reqData = new ArrayList<String>();
			reqData.add(identityVerification);
			
			Map<String,String> extraParamHm = trjsonp.readJSONRequestData(reqData);
			
			if(null != extraParamHm && extraParamHm.size() > 0)
				responseHm.putAll(extraParamHm);
			
			similarity				= responseHm.get("similarity") == null ? "" : (String)responseHm.get("similarity");
			/*if(identityVerification.indexOf("match") > -1 && identityVerification.indexOf("similarity") > -1)
			{
				similarity = "match";
			}*/
		}
		
		if(similarity == null)
			similarity = "";
		
		String expiryDateParts = "", day = "", month = "", year = "";
		
		expiryDateParts	= responseHm.get("expiryDateParts") == null ? "" : (String)responseHm.get("expiryDateParts");
		
		String expiryDate = "";
		if(null != expiryDateParts && !"".equals(expiryDateParts))
		{
			reqData = new ArrayList<String>();
			reqData.add(expiryDateParts);
			
			Map<String,String> extraParamHm = trjsonp.readJSONRequestData(reqData);
			
			if(null != extraParamHm && extraParamHm.size() > 0)
				responseHm.putAll(extraParamHm);
			
			day		= responseHm.get("day") == null ? "" : (String)responseHm.get("day");
			month	= responseHm.get("month") == null ? "" : (String)responseHm.get("month");
			year	= responseHm.get("year") == null ? "" : (String)responseHm.get("year");
			
			expiryDate = day+"-"+month+"-"+year;
		}//dd-MM-yyyy
		else
		{
			expiryDate = RGUtil.getStringDateFormatterFromTo(idExpiry, "YYYY-MM-dd",  "dd-MM-YYYY");
		}
		
		ArrayList userData = new ArrayList();
		ArrayList senderData   = new ArrayList();
		
		try
		{
			userData  = grpCustRiskLimitCtrl.getNetVerifyUserId(netVerifyReqDto.getGroupId(),jumioIdScanReference);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getNetVerifyUserId()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, netVerifyReqDto.getGroupId());
		}

		if(userData != null && userData.size() > 0)
		{	
			String [] temp	= (String [])userData.get(0);	
			
			userId = temp[0] == null ? "" : temp[0];
		}
	
		try
		{
			senderData   = userCntrl.getSenderDetails(netVerifyReqDto.getGroupId(),"",userId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getSenderDetails()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL,netVerifyReqDto.getGroupId());
		}
		
		if(senderData != null && senderData.size() > 0)
		{	
			String [] temp= (String [])senderData.get(0);
			
			firstName = temp[0] == null ? "" : temp[0];
			lastName  = temp[2] == null ? "" : temp[2];
			dob		  = temp[4] == null ? "" : temp[4];
		}
		
		Logger.log("firstName : " + firstName+" lastName : "+lastName + " dob : " + dob, "API_Verifications.java", "Verifications", null , Logger.INFO, netVerifyReqDto.getGroupId());
		
		Logger.log("idFirstName : " + idFirstName+" idLastName : "+idLastName + " dob : " + dob + " idDob : " + idDob +" idExpiry : " + idExpiry+" expiryDate :"+expiryDate, "API_Verifications.java", "Verifications", null , Logger.INFO, netVerifyReqDto.getGroupId());
		
		Logger.log("userId : " + userId + "idScanStatus: " + idScanStatus+" verificationStatus: "+verificationStatus+" idScanSource: "+idScanSource+" idCountry: "+idCountry+" idType: "+idType+" jumioIdScanReference: "+jumioIdScanReference+" identityVerification: "+identityVerification, "API_Verifications.java", "Verifications", null , Logger.INFO, netVerifyReqDto.getGroupId());
		
		//To check if string contains special character and replace it with space
		String splChr = "[^a-zA-Z0-9\\\\s]";
		
		Pattern pattern = Pattern.compile("[^a-zA-Z0-9]");
        Matcher matcherFName = pattern.matcher(idFirstName);
        Matcher matcherLName = pattern.matcher(idLastName);
        boolean isFNameContainsSpecialCharacter = matcherFName.find();
        boolean isLNameContainsSpecialCharacter = matcherLName.find();
        
        if(isFNameContainsSpecialCharacter)
        {
        	idFirstName = idFirstName.replaceAll(splChr, " ");
        }
        
        if(isLNameContainsSpecialCharacter)
        {
        	idLastName = idLastName.replaceAll(splChr, " ");
        }
		
		Logger.log("2 idFirstName : " + idFirstName+" idLastName : "+idLastName , "API_Verifications.java", "Verifications", null , Logger.INFO, netVerifyReqDto.getGroupId());
		
		if(jumioIdScanReference != null && !jumioIdScanReference.equals(""))
		{
			String branchKYCApplicable = "N";
			
			String verifyStatus = "PENDING";
			boolean callFerco = false;
			
			if(verificationStatus.equalsIgnoreCase("APPROVED_VERIFIED") && idScanStatus.equalsIgnoreCase("SUCCESS"))
			{
				if(similarity.equalsIgnoreCase("MATCH"))
				{
					jumioStatus = "SUCCESS";
					
					if(!(idFirstName.equalsIgnoreCase(firstName) || idFirstName.equalsIgnoreCase(lastName)) || !(idLastName.equalsIgnoreCase(firstName) || idLastName.equalsIgnoreCase(lastName)))
					{
						failReason = "Document name is not matching";
						
						GroupController grpCntrl 	= new GroupController();
						double curMatchPercent  = 0.0;
						
						double matchPercentage = grpCntrl.getNameMatchPercentage(netVerifyReqDto.getGroupId());
						
						curMatchPercent = NameMatch.getMaxPercentMatch((firstName + " " + lastName), (idFirstName + " " + idLastName).trim().replaceAll("//+", " "));
						
						if(curMatchPercent > matchPercentage)
						{						
							failReason = "Document name matching percentage is " + curMatchPercent;
							
							//name matched  check for DOB and id expiry date
							//RGUtil rgUtil = new RGUtil();
							//int calDiffValue = rgUtil.calculateDaysDifference(expiryDate, ""+ new java.util.Date(),"dd MMM yyyy",netVerifyReqDto.getGroupId());
							
							SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-YYYY");
							String today = sdf.format(new Date());
							
							RGUtil rgUtil = new RGUtil();
							int calDiffValue = rgUtil.calculateDaysDifference(today,expiryDate,"dd-MM-YYYY",netVerifyReqDto.getGroupId());
							
							jumioStatus = "PARTIAL";
							failReason = "Name match ";							
							
							if(calDiffValue <= 0)
							{
								failReason = "and Document Expired";
								jumioStatus = "FAIL";
								//branchKYCApplicable = "Y";
							}
							
							if(!dob.equals(idDob))
							{
								failReason = "and DOB mismatch";
								jumioStatus = "FAIL";
								//branchKYCApplicable = "Y";
							}
							
							Logger.log("userId : " + userId + "calDiffValue: " + calDiffValue + " failReason : " + failReason, "API_Verifications.java", "Verifications", null , Logger.INFO, netVerifyReqDto.getGroupId());
						}
						else
						{
							failReason = "Document name matching is less than threshold ie " + curMatchPercent;
							jumioStatus = "FAIL";
							//branchKYCApplicable = "Y";
						}
					}
					else
					{
						//name matched  check for DOB and id expiry date

						SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-YYYY");
						String today = sdf.format(new Date());
						
						RGUtil rgUtil = new RGUtil();
						int calDiffValue = rgUtil.calculateDaysDifference(today,expiryDate,"dd-MM-YYYY",netVerifyReqDto.getGroupId());
						
						failReason = "Name match ";						
						
						if(calDiffValue <= 0)
						{
							failReason = "and Document Expired";
							jumioStatus = "FAIL";
							//branchKYCApplicable = "Y";
						}
						
						if(!dob.equals(idDob))
						{
							failReason = "and DOB mismatch";
							jumioStatus = "FAIL";
							//branchKYCApplicable = "Y";
						}
						
						Logger.log("else userId : " + userId + "calDiffValue: " + calDiffValue + " failReason : " + failReason, "API_Verifications.java", "Verifications", null , Logger.INFO, netVerifyReqDto.getGroupId());
						
					}
				}
				else
				{
					jumioStatus = "FAIL";
					//branchKYCApplicable = "Y";
				}
			}
			else if(",DENIED_UNSUPPORTED_ID_TYPE,ERROR,NO_ID_UPLOADED,N/A,NO_DOCUMENT_PRESENT,ERROR_NOT_READABLE_ID,".indexOf("," + verificationStatus.toUpperCase() + ",") > -1)
			{
				jumioStatus = "FAIL";
			}
			else if(",DENIED_FRAUD,DENIED_NAME_MISMATCH,DENIED_UNSUPPORTED_ID_COUNTRY,".indexOf("," + verificationStatus.toUpperCase() + ",") > -1)
			{
				jumioStatus = "FAIL";
				//branchKYCApplicable = "Y";
			}
			else
			{
				jumioStatus = "FAIL";
			}
			
			String isJumioDone = "N";
			
			if("SUCCESS".equals(jumioStatus))
				isJumioDone = "Y";

			ArrayList<String> jumioDataList = new ArrayList<String>();		
		
			jumioDataList.add(netVerifyReqDto.getGroupId());//0 strGroupId	
			jumioDataList.add(jumioIdScanReference);
			jumioDataList.add(idScanStatus);

			jumioDataList.add(rejectReasonCode);		
			jumioDataList.add(rejectReasonDescription);
			jumioDataList.add(rejectReasonDetailsCode);
			jumioDataList.add(rejectReasonDetailsDescription);
			
			jumioDataList.add(verificationStatus); //7
			jumioDataList.add(idScanSource);
			jumioDataList.add(idCountry);
			jumioDataList.add(idType);
			jumioDataList.add(netVerifyReqDto.getNetverifyResponse());
			jumioDataList.add(idScanImage);//idScanImage
			jumioDataList.add(idScanImageBackside);//idScanImageBackside
			jumioDataList.add(idScanImageFace);//idScanImageFace	
			jumioDataList.add(jumioStatus);  //jumioStatus
			jumioDataList.add(branchKYCApplicable); //branchKYCApplicable
			jumioDataList.add(failReason); //failReason
			jumioDataList.add(idFirstName); //firstName
			jumioDataList.add(idLastName); //lastName
			jumioDataList.add(isJumioDone); //isJumioDone

			int updateResult = -1;

			try
			{
				updateResult = grpCustRiskLimitCtrl.updateNetVerifyCallBackResponse(jumioDataList);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertJumioNetverifyData()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,netVerifyReqDto.getGroupId());
			}
			
			Logger.log("jumio callBack updateResult: "+updateResult, "API_Verifications.java", "Verifications", null, Logger.INFO,netVerifyReqDto.getGroupId());
			
			// call fircotrustIntegration
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			int count = 0;
			
			try
			{
				count = intgCntrl.getJumioUserCount(netVerifyReqDto.getGroupId(), userId);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in getJumioUserCount", "API_USER.java","USER", t, Logger.CRITICAL, netVerifyReqDto.getGroupId());
			}
			
			if(count < 3)
			{
				verifyStatus = "PENDING";
			}
			else
			{
				verifyStatus = jumioStatus;
			}
			
			if("FAIL".equals(jumioStatus) && count == 1)
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId(netVerifyReqDto.getGroupId());
				eh.setUserId(userId);
				eh.setEventName("JUMIO_KYC_REJECT1_SMS");					
				eh.raiseEvent();		

				eh.setEventName("JUMIO_KYC_REJECT1_MAIL");
				eh.raiseEvent();
			}
			
			if("FAIL".equals(jumioStatus) && count == 2)
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId(netVerifyReqDto.getGroupId());
				eh.setUserId(userId);
				eh.setEventName("JUMIO_KYC_REJECT2_SMS");					
				eh.raiseEvent();		

				eh.setEventName("JUMIO_KYC_REJECT2_MAIL");
				eh.raiseEvent();
			}
			
			if("SUCCESS".equals(jumioStatus))
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId(netVerifyReqDto.getGroupId());
				eh.setUserId(userId);
				eh.setEventName("JUMIO_KYC_SUCCESS_SMS");					
				eh.raiseEvent();		
	
				eh.setEventName("JUMIO_KYC_SUCCESS_MAIL");
				eh.raiseEvent();
			}
			
			String OPSQueueFlag = "",jumioOpsStatus ="";
			if("SUCCESS".equals(jumioStatus))
				callFerco=true;	
			
			if("PARTIAL".equals(jumioStatus))
			{	
				OPSQueueFlag = "JPM";//jumio partial match
				jumioOpsStatus = "F";//jumio partial match
			}
				
			if(callFerco)
			{	
				User user = new User();
				
				String fercoStatus = "";
				try
				{
					fercoStatus = user.callFircoTrustIntegration(netVerifyReqDto.getGroupId(), userId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling updateExperianResponse()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,netVerifyReqDto.getGroupId());
				}
				
				Logger.log("fercoStatus: "+fercoStatus, "API_Verifications.java", "Verifications", null, Logger.INFO, netVerifyReqDto.getGroupId());

				if("N".equals(fercoStatus) || "U".equals(fercoStatus) ||  "H".equals(fercoStatus))
				{	
					verifyStatus = "PENDING";
				}
				else if("R".equals(fercoStatus))
				{
					verifyStatus = "FAIL";
				}
				else if("Y".equals(fercoStatus))
				{
					verifyStatus = "SUCCESS";
				}
			}
			
			int verifyUpdateResult= -1;
			
			ArrayList verifyDate = new ArrayList<>();
			
			verifyDate.add(netVerifyReqDto.getGroupId());
			verifyDate.add(userId);
			verifyDate.add(verifyStatus);
			verifyDate.add(OPSQueueFlag);
			verifyDate.add(jumioOpsStatus);
			
			try
			{
				verifyUpdateResult = grpCustRiskLimitCtrl.updateVerificationStatus(verifyDate);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling updateVerificationStatus()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,netVerifyReqDto.getGroupId());
			}
			
			Logger.log("verifyUpdateResult: "+verifyUpdateResult, "API_Verifications.java", "Verifications", null, Logger.INFO, netVerifyReqDto.getGroupId());
			
			if(updateResult != -1)
			{
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("Error in updating NetVerify CallBack Data");
				remitAPIRespDTO.setStatus("F");
			}
			
			//For verified status file upload
			if(verificationStatus.equalsIgnoreCase("APPROVED_VERIFIED") && idScanStatus.equalsIgnoreCase("SUCCESS"))
			{
				if(similarity.equalsIgnoreCase("MATCH"))
				{
					Iterator iter = responseHm.entrySet().iterator();
					String headerVal = "", docType   = "";

					while (iter.hasNext()) {
						Map.Entry mEntry = (Map.Entry) iter.next();
						
						if(mEntry.getKey().equals("idType"))
						{
							headerVal = (String)mEntry.getValue();

							if(headerVal.equals("passport"))
							{
								docType = "PP";
							}
							else if(headerVal.equals("driving_license"))
							{
								docType = "DL";
							}
							else
							{
								docType = "OT";
							}
						}	
					}

					Logger.log("docType : " + docType, "API_Verifications.java", "Verifications", null , Logger.INFO,netVerifyReqDto.getGroupId());
					
					if(!"".equals(userId))
					{
						Iterator iter1 = responseHm.entrySet().iterator();
						ArrayList fileData = new ArrayList();
	
						fileData.add(netVerifyReqDto.getGroupId());
						fileData.add(userId);
						fileData.add(docType);
						fileData.add("D");
	
						while (iter1.hasNext()) 
						{
							Map.Entry<String, String> mEntry = (Map.Entry<String, String>) iter1.next();
							String path = "";
	
							if("idScanImageBackside".equals(mEntry.getKey()) || "idScanImage".equals(mEntry.getKey())|| "idScanImageFace".equals(mEntry.getKey())) 
							{
								path = mEntry.getValue() == null ? "" : mEntry.getValue(); 
	
								Logger.log("Path : "+path , "API_Verifications.java", "Verifications", null, Logger.INFO,netVerifyReqDto.getGroupId());
								
								String strImageName = "" , strJumioScanId = "";
	
								if(null!= path && !"".equals(path))
								{
									String[] temp = path.split("/");
									strJumioScanId = temp[6] == null ? "" : temp[6]+"/"+temp[7];
									strImageName = temp[6] + "-" + temp[7]+".png";
									
									Logger.log("path : "+path +" strImageName :"+strImageName , "API_Verifications.java", "Verifications", null, Logger.INFO, netVerifyReqDto.getGroupId());
									
									fileData.add(path == null ? "" : path);
									fileData.add(strJumioScanId == null ? "" : strJumioScanId);
									fileData.add(strImageName == null ? "" : strImageName);
								}
							}
						}
						
						int result = -1;
						
						if(fileData.size() > 4)
						{
							try
							{
								result = grpCustRiskLimitCtrl.addNetVerifyCallBackFileData(fileData);
							}
							catch(Throwable t)
							{
								Logger.log("Error in calling addNetVerifyCallBackFileData()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, netVerifyReqDto.getGroupId());
							}
						}
						Logger.log("addNetVerifyCallBackFileDataresult: "+result, "API_Verifications.java", "Verifications", null, Logger.INFO, netVerifyReqDto.getGroupId());
						
						if(result > 0)
						{
							Logger.log("user file uploaded successfully : "+ result, "API_Verifications.java", "Verifications", null, Logger.INFO, netVerifyReqDto.getGroupId());
						}
						else
						{
							Logger.log("fail upload user file : "+ result, "API_Verifications.java", "Verifications", null, Logger.INFO, netVerifyReqDto.getGroupId());
						}
					}
				}
			}

			Integrations intg = new Integrations();
		
			String deleteString = "";
			try
			{
				deleteString = intg.netVerifydeleteIntegration(netVerifyReqDto.getGroupId(), jumioIdScanReference, userId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling netVerifydeleteIntegration()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, netVerifyReqDto.getGroupId());
			}
			
			Logger.log("jumio data delete status  : "+ deleteString, "API_Verifications.java", "Verifications", null, Logger.INFO, netVerifyReqDto.getGroupId());
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9013");
			remitAPIRespDTO.setErrorMessage("Missing parameter in NetVerify response data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}
	
	public TUVerificationResponseDTO verifyUserWithTransUnion(TransUnionRequestDTO remitAPIReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		TUVerificationResponseDTO tuAPIRespDTO = new TUVerificationResponseDTO();
	
		tuAPIRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		tuAPIRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		tuAPIRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		tuAPIRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", remitAPIReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("tuResponseType", "tuResponseType", remitAPIReqDto.getTuResponseType());
		siteValidation.checkSpaceValueEntered("tuResponseType", "tuResponseType", remitAPIReqDto.getTuResponseType());
		
		if(null != remitAPIReqDto.getTuResponseType() && !("VERIFICATION").equals(remitAPIReqDto.getTuResponseType()))
		{
			siteValidation.checkMandatoryTxtbox("verificationToken", "verificationToken", remitAPIReqDto.getVerificationToken());
			siteValidation.checkMandatoryTxtbox("answerData", "answerData", remitAPIReqDto.getAnswerData());
			siteValidation.validateBase64Format("answerData", "answerData", remitAPIReqDto.getAnswerData());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		String verificationToken = "",decryptCode = "",decUserId = "",decApplicationId = "",decTuId = "";
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		if(null != remitAPIReqDto.getVerificationToken() && !"".equals(remitAPIReqDto.getVerificationToken()))
		{
			try
			{	
				decryptCode = encDec.decryptString(remitAPIReqDto.getVerificationToken());
			}
			catch(Throwable t)
			{
				decryptCode = "";
				Logger.log("Error while decrypting data", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
			}
			
			if(decryptCode.indexOf("~") > -1)
			{
				decUserId = decryptCode.split("~", -1)[0];
				decTuId = decryptCode.split("~", -1)[1];
				decApplicationId = decryptCode.split("~", -1)[2];
				remitAPIReqDto.setTuId(decTuId);
				remitAPIReqDto.setApplicationId(decApplicationId);
			}
			
			if("".equals(decUserId) || null == decUserId)
			{
				tuAPIRespDTO.setErrorCode("4101");
				tuAPIRespDTO.setErrorMessage("Invalid Verification Token");
				tuAPIRespDTO.setStatus("F");
				
				return tuAPIRespDTO;
			}
		}
		
		if(remitAPIReqDto.getTuResponseType() != null && !remitAPIReqDto.getTuResponseType().equals("VERIFICATION"))
		{
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			
			String decodedData = base64.decodeString(remitAPIReqDto.getAnswerData());
			
			Logger.log("before replace : answerData  :"+decodedData, "API_Verifications.java", "Verifications", null, Logger.INFO,remitAPIReqDto.getGroupId());

			/*//Remove Existing Escape Characters
			decodedData = decodedData.replace("\\", "");
	        //Remove single quote from string
			decodedData = decodedData.replaceAll("\'","");

			 //Remove single quote from string
			decodedData = decodedData.replaceAll("&quot;","\\\"");

	        //sending data to format response
			decodedData = addEscapeCharactersinString(decodedData,remitAPIReqDto.getGroupId());
			*/
			   
			String finalString = "";
			   
		  
		    try
		    {
		       /* if(!decodedData.equals(""))
		        {
		        	decodedData.replaceAll("\"", "\\\"");
		           
		            int examDetailsIndex = decodedData.indexOf("<ExamDetails");
		           
		            String strExamDetailStartData = decodedData.substring(0, examDetailsIndex);
		           
		            //int lastIndex = answerRequest.indexOf("</ExamDetails>");
		            int examDetailsLastIndexPos = decodedData.indexOf("</ExamDetails>")+14;
		           
		            String strExamDetailsLastData = decodedData.substring(examDetailsLastIndexPos);
		          
		            strXMLVal = decodedData.substring(examDetailsIndex, examDetailsLastIndexPos);
		           
		            strXMLVal = strXMLVal.replaceAll("\"","\\\"");
		            strXMLVal = strXMLVal.replaceAll("\\\\\"","||");
		            strXMLVal = strXMLVal.replaceAll("\\\"","&quot;");
		            strXMLVal = strXMLVal.replaceAll("\\|\\|", "\\\\\"");
		           
		            strFinalVal.append(strExamDetailStartData).append(strXMLVal).append(strExamDetailsLastData);
		        }*/
		    	
		    	//Remove Existing Escape Characters
				decodedData = decodedData.replace("\\", "");
		        //Remove single quote from string
				decodedData = decodedData.replaceAll("\'","");

				 //Remove single quote from string
				//decodedData = decodedData.replaceAll("&quot;","\\\"");
		    	
		    	/*Matcher m = Pattern.compile("(\\s+[\\w:.-]+=\")([^\"]*(?:\"(?!\\s+[\\w:.-]+=\"|\\s*(?:/?|\\?)>)[^\"]*)*)\"")
						.matcher(decodedData);
		    
		    	
				Logger.log("matcher decodedData  :"+decodedData, "API_Verifications.java", "Verifications", null, Logger.INFO,remitAPIReqDto.getGroupId());

				StringBuffer result1 = new StringBuffer();
				
				while (m.find()) {
					m.appendReplacement(result1, m.group(1) + m.group(2).replace("\"", "&quot;") + "\"");
				}
				m.appendTail(result1);
				
				Logger.log("result1  :"+result1, "API_Verifications.java", "Verifications", null, Logger.INFO,remitAPIReqDto.getGroupId());
		    	 */
				
				finalString = decodedData.toString().replace("\"", "\\\"").replace("'", "");

				Logger.log("in try finalString  :"+finalString, "API_Verifications.java", "Verifications", null, Logger.INFO,remitAPIReqDto.getGroupId());

		    } 
		    catch (Exception e) 
		    {
		    	Logger.log("in catch finalString  :"+finalString, "API_Verifications.java", "Verifications", e, Logger.CRITICAL,remitAPIReqDto.getGroupId());
		    }
		   
			Logger.log("after replace : answerData :"+finalString, "API_Verifications.java", "Verifications", null, Logger.INFO,remitAPIReqDto.getGroupId());

			remitAPIReqDto.setAnswerData(finalString);
		}
		
		RGUserController usrCntrl = new RGUserController();
		ArrayList<String[]> result = new ArrayList<String[]>();
		try
		{
			result  = usrCntrl.getSenderDetails(remitAPIReqDto.getGroupId(), "", remitAPIReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getSenderDetails()", "API_Verifications.java","Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}
		
		String address1 = "",status = "F", countryCode = "";
		
		if(result != null && result.size() > 0)
		{	
			String [] temp	= (String [])result.get(0);	
			
			address1 = (temp[8] == null ? "" : temp[8]);
			countryCode = (temp[12] == null ? "" : temp[12]);
			
			ArrayList<String> response1 = new ArrayList<String>();	
			
			if(!"".equals(address1) && null != address1)
			{
				Integrations integrations = new Integrations();
						
				response1 = integrations.TUIntegration(remitAPIReqDto, result);
			
				String tuReferenceId = "", eBVS = "", HRFA = "", HRFACode = "",  Category = "", IDMatch = "", AuthQuestion = "",examData = "",tuId = "",applicationId = "",tuStatus= "";
				String nextAction	= "";
				String TUStatus		= "";
				String msg			= "";
				String dtdCode 		= "", amlBureau = "", uniqueId = "", type01 = "", sourceName01 ="", accNo01 = "", type02 = "", sourceName02 ="", accNo02 = "";
				
				if(response1 != null && response1.size() > 0)
				{
					tuReferenceId= (String)response1.get(1);
					eBVS 		= (String)response1.get(2);
					HRFA 		= (String)response1.get(3);
					HRFACode 	= (String)response1.get(4);
					Category 	= (String)response1.get(5);
					IDMatch 	= (String)response1.get(6);
					AuthQuestion= (String)response1.get(7);
					examData	= (String)response1.get(8);
					tuId 		= (String)response1.get(9);
					applicationId = (String)response1.get(10);
					tuStatus 	  = (String)response1.get(11);
					dtdCode 	  = (String)response1.get(12);
					amlBureau 	  = (String)response1.get(13);
					uniqueId 	  = (String)response1.get(14);
					type01 	  	  = (String)response1.get(15);
					sourceName01  = (String)response1.get(16);
					accNo01 	  = (String)response1.get(17);
					type02 	  	  = (String)response1.get(18);
					sourceName02  = (String)response1.get(19);
					accNo02	  	  = (String)response1.get(20);
					
					if(!"success".equalsIgnoreCase(tuStatus))
					{
						TUStatus = "TU_TimeOut";
						msg = "TU Validation Fail";
						status = "F";
						nextAction = "ShuftiPro_DOC2";
						
						//Update TUStatus in Sender KYC Details		
						int updateResult = -1;
						ArrayList<String> tuDataList = new ArrayList<String>();		
						
						tuDataList.add(remitAPIReqDto.getGroupId());//0 strGroupId	
						tuDataList.add(remitAPIReqDto.getUserId());
						tuDataList.add(TUStatus);
						tuDataList.add(nextAction);	
						tuDataList.add(msg);
						tuDataList.add(tuReferenceId);
						tuDataList.add(eBVS);
						tuDataList.add(HRFA);
						tuDataList.add(HRFACode);
						tuDataList.add(Category);
						tuDataList.add(IDMatch);
						tuDataList.add(AuthQuestion);
						tuDataList.add(uniqueId);
						
						try
						{
							updateResult = grpCustRiskLimitCtrl.updateTUResponse(tuDataList);
						}
						catch(Throwable t)
						{
							Logger.log("Error in calling updateTUResponse()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
						}
						
						Logger.log("updateResult: "+updateResult+": msg :"+msg, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
						
						tuAPIRespDTO.setErrorCode("9012");
						tuAPIRespDTO.setErrorMessage(msg);
						tuAPIRespDTO.setStatus(status);
						return tuAPIRespDTO;
					}
					
					if(!"".equals(examData))
					{
						TUStatus = "EXAM_PAGE";
						nextAction = "TU_EXAM";
						msg = "TU EXAM PAGE";
						status = "S";
					}
					else if(eBVS.equalsIgnoreCase("Fail"))
					{
						TUStatus = "FAIL";
						nextAction = "ShuftiPro_DOC2";
						msg = "TU Validation Fail";
						status = "F";
						nextAction = "ShuftiPro_DOC2";
						
						tuAPIRespDTO.setErrorMessage(msg);
					} 
					else if(eBVS.equalsIgnoreCase("Pass") && HRFA.equalsIgnoreCase("Fail"))
					{
						if(HRFACode.equals("183") && dtdCode.equals("20204"))
						{
							TUStatus = "FAIL";
							nextAction = "Exit";
							//msg = "Sorry we cannot process your online application";
							msg = EnvProperties.getMessage("message.verifications.unableToVerifyProfile",language);
							status = "F";
							tuAPIRespDTO.setErrorMessage(msg);
						}
						else if(",20202,20214,20213,20302,20425,20109,20110,20332,20101,20320,".contains("," + dtdCode + ","))
						{
							TUStatus = "FAIL";
							nextAction = "ShuftiPro_DOC2"; //TODO expecting this will taking user to Selfie-based KYC
							msg = "TU dtd Code Validation Fail";
							tuAPIRespDTO.setErrorMessage(msg);
							status = "F";
						}						
						else if(",20306,20307,20310,20311,20312,20313,20314,20711,20315,20316,20317,20318,20319,20323,20331,20334,20335,20338,20339,20340,".contains("," + dtdCode + ","))
						{
							TUStatus = "FAIL";
							nextAction = "EditProfile";
							//msg = "Address mentioned is not a residential address, please update & try again";
							msg = EnvProperties.getMessage("message.verifications.notResidenceAddress",language);
							status = "F";
						}
						else if(",191,192,193,194,195,196,197,212,213,214,215,216,220,226,227,230,231,232,234,235,236,".contains("," + HRFACode + ","))
						{
							TUStatus = "FAIL";
							nextAction = "EditProfile";
							//msg = "Address mentioned is not a residential address, please update & try again";
							msg = EnvProperties.getMessage("message.verifications.notResidenceAddress",language);
							status = "F";
						}
						else if(HRFACode.equals("209"))
						{
							TUStatus = "FAIL";
							nextAction = "EditProfile";
							msg = "Address mentioned without Appt#, please update & try again";
							tuAPIRespDTO.setErrorMessage(msg);
							status = "F";
						} 
						else if(",181,186,187,188,1025,1129,1160,1161,359,217,".contains("," + HRFACode + ","))
						{
							TUStatus = "FAIL";
							nextAction = "ShuftiPro_DOC2"; //TODO expecting this will taking user to Selfie-based KYC
							msg = "TU HRFA Validation Fail";
							tuAPIRespDTO.setErrorMessage(msg);
							status = "F";
						}
//						else if(",181,186,187,188,1025,1129,1160,1161,359,217,".contains("," + HRFACode + ","))
//						{
//							TUStatus = "FAIL";
//							nextAction = "TransUnion"; 
//							msg = "Invalid TU HRFA code";
//						}
					}
					else if(eBVS.equalsIgnoreCase("Pass") && HRFA.equalsIgnoreCase("Pass") && IDMatch.equalsIgnoreCase("Fail"))
					{
						TUStatus = "FAIL";
						nextAction = "ShuftiPro_DOC2"; //TODO expecting this will taking user to Selfie-based KYC
						msg = "TU IDMatch Validation Fail";
						tuAPIRespDTO.setErrorMessage(msg);
						status = "F";
					}
					else if(eBVS.equalsIgnoreCase("Pass") && HRFA.equalsIgnoreCase("Pass") && IDMatch.equalsIgnoreCase("Pass") && AuthQuestion.equalsIgnoreCase("Fail"))
					{
						TUStatus = "FAIL";
						nextAction = "ShuftiPro_DOC1";
						msg = "TU AuthQuestion Validation Fail";
						tuAPIRespDTO.setErrorMessage(msg);
						status = "F";
					}
					else if(eBVS.equalsIgnoreCase("Pass") && HRFA.equalsIgnoreCase("Pass") && IDMatch.equalsIgnoreCase("Pass") && AuthQuestion.equalsIgnoreCase("Pass"))
					{
						TUStatus = "SUCCESS";
						nextAction = "KYCcompleted";
						msg = "TU Validation Success";
						status = "S";
					}
					else
					{
						TUStatus = "FAIL";
						nextAction = "ShuftiPro_DOC2";
						msg = "TU Validation Fail Invalid Response";
						status = "F";
						
						//Update TUStatus in Sender KYC Details		
						int updateResult = -1;
						ArrayList<String> tuDataList = new ArrayList<String>();		
						
						tuDataList.add(remitAPIReqDto.getGroupId());//0 strGroupId	
						tuDataList.add(remitAPIReqDto.getUserId());
						tuDataList.add(TUStatus);
						tuDataList.add(nextAction);	
						tuDataList.add(msg);
						tuDataList.add(tuReferenceId);
						tuDataList.add(eBVS);
						tuDataList.add(HRFA);
						tuDataList.add(HRFACode);
						tuDataList.add(Category);
						tuDataList.add(IDMatch);
						tuDataList.add(AuthQuestion);
						tuDataList.add(uniqueId);
						
						try
						{
							updateResult = grpCustRiskLimitCtrl.updateTUResponse(tuDataList);
						}
						catch(Throwable t)
						{
							Logger.log("Error in calling updateTUResponse()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
						}
						
						Logger.log("updateResult: "+updateResult+": msg :"+msg, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
						
						IntegrationsController intgCntrl = new IntegrationsController();
						
						int count = 0;
						
						try
						{
							count = intgCntrl.getTUUserCount(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId());
						} 
						catch (Throwable t) 
						{
							Logger.log("Error in getTUUserCount", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
						}
						
						if(count > 2)
							nextAction = "ShuftiPro_DOC2";
						else
							nextAction = "TransUnion";
						
						tuAPIRespDTO.setErrorCode("9014");
						tuAPIRespDTO.setErrorMessage(msg);
						tuAPIRespDTO.setStatus(status);
						
						return tuAPIRespDTO;
					}
	
					//Update TUStatus in Sender KYC Details		
					int updateResult = -1;
					ArrayList<String> tuDataList = new ArrayList<String>();		
					
					tuDataList.add(remitAPIReqDto.getGroupId());//0 strGroupId	
					tuDataList.add(remitAPIReqDto.getUserId());
					tuDataList.add(TUStatus);
					tuDataList.add(nextAction);	
					tuDataList.add(msg);
					tuDataList.add(tuReferenceId);
					tuDataList.add(eBVS);
					tuDataList.add(HRFA);
					tuDataList.add(HRFACode);
					tuDataList.add(Category);
					tuDataList.add(IDMatch);
					tuDataList.add(AuthQuestion);
					tuDataList.add(uniqueId);
					
					try
					{
						updateResult = grpCustRiskLimitCtrl.updateTUResponse(tuDataList);
					}
					catch(Throwable t)
					{
						Logger.log("Error in calling updateTUResponse()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
					}
					
					Logger.log("updateResult: "+updateResult, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
					
					if(updateResult != -1)
					{
						com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
						
						tuAPIRespDTO.setTuStatus(TUStatus);
						tuAPIRespDTO.setTuNextAction(nextAction);
						
						if(null != examData && !"".equals(examData))
						{
							verificationToken = encDec.encryptString(remitAPIReqDto.getUserId() + "~" + tuId  + "~" + applicationId + "~"  + UUID.randomUUID());
							StringBuffer sb = new StringBuffer();
							
							//code to remove extra double quates in xml attributes
							try
							{
								Matcher m = Pattern.compile("(\\s+[\\w:.-]+=\")([^\"]*(?:\"(?!\\s+[\\w:.-]+=\"|\\s*(?:/?|\\?)>)[^\"]*)*)\"").matcher(examData);
								while (m.find()) {
								    m.appendReplacement(sb, m.group(1) + m.group(2).replace("\"", "&quot;") + "\"");
								}
								m.appendTail(sb);
								
								examData = sb.toString();
							}
							catch(Throwable t)
							{
								Logger.log("Error in calling regular expression ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
							}
							
							if(null != remitAPIReqDto.getAnswerData() && !"".equals(remitAPIReqDto.getAnswerData()))
							{
								tuAPIRespDTO.setExamPage("2");
							}
							else
							{
								tuAPIRespDTO.setExamPage("1");
							}
							
							tuAPIRespDTO.setExamData(base64.encodeString(examData));
							tuAPIRespDTO.setVerificationToken(verificationToken);
							
						}
						
						if(null != amlBureau && !"".equals(amlBureau))
						{
							if("SUCCESS".equals(TUStatus))
							{
								String priIdDocCode = "", priIdNo = "", priIdIssueCountry = "", priIdIssueDate = "", priIdExpDate = "", secIdDocCode = "", secIdNo = "", secIdIssueCountry = "", secIdIssueDate = "", secIdExpDate = "";
								
								if("Y".equals(amlBureau))
								{
									priIdDocCode = "P0042R";
									priIdNo = uniqueId;
									priIdIssueCountry = "TU CANADA";
									priIdIssueDate = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
									priIdExpDate = "2099-12-31";
									secIdDocCode = "";
									secIdNo = "";
									secIdIssueCountry = "";
									secIdIssueDate =  null;
									secIdExpDate = null;
								}
								else if("R".equals(amlBureau))
								{
									priIdDocCode = "P055R";
									priIdNo = accNo01.trim();
	
									if(sourceName01.length() > 30)
										sourceName01 = sourceName01.substring(0, 31);
									
									priIdIssueCountry = (sourceName01+" ,CANADA");
									 
									if(priIdIssueCountry.length() > 39)
										priIdIssueCountry = priIdIssueCountry.substring(0, 40);
									
									priIdIssueDate = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
									priIdExpDate = "2099-12-31";
									secIdDocCode = "S059R";
									secIdNo = accNo02;
									
									if(sourceName02.length() > 30)
										sourceName02 = sourceName02.substring(0, 31);
									
									secIdIssueCountry = (sourceName02+" ,CANADA");
									 
									if(secIdIssueCountry.length() > 39)
										secIdIssueCountry = secIdIssueCountry.substring(0, 40);
									
									secIdIssueDate = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
									secIdExpDate = "2099-12-31";
								}
							
								int updDocResult = -1;
								
								ArrayList usrData = new ArrayList();
								
								usrData.add(remitAPIReqDto.getGroupId());
								usrData.add(remitAPIReqDto.getUserId());
								usrData.add(priIdDocCode);
								usrData.add(priIdNo);
								usrData.add(priIdIssueDate);
								usrData.add(priIdExpDate);
								usrData.add(priIdIssueCountry);
								usrData.add(secIdDocCode);
								usrData.add(secIdNo);
								usrData.add(secIdIssueDate);
								usrData.add(secIdExpDate);
								usrData.add(secIdIssueCountry);
								usrData.add("");
								usrData.add("");
								usrData.add("");
								usrData.add("");
								usrData.add("");
								
								try
								{
									updDocResult = usrCntrl.updateSenderDocDtls(usrData);
								}
								catch(Throwable t)
								{
									Logger.log("Error while calling updateSenderDocDtls usrData : " + usrData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
								}
								
								EventHandler eh = new EventHandler();
								eh.setGroupId(remitAPIReqDto.getGroupId());
								eh.setUserId(remitAPIReqDto.getUserId());
								eh.setEventName("KYC_SUCCESS_SMS");					
								eh.raiseEvent();		
					
								eh.setEventName("KYC_SUCCESS_MAIL");
								eh.raiseEvent();
								
								Logger.log("updateSenderDocDtls updDocResult : "+ updDocResult +":usrData:"+usrData, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
							
						
								String fircoTrustStatus = "";
								ArrayList userData   = new ArrayList();
								
								try
								{
									userData = usrCntrl.getSenderKYCDetails(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId());
								}
								catch(Throwable t)
								{
									Logger.log(" Error in getSenderDetails " , "API_Verifications.java", "Verifications", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
								}
								
								if(userData != null && userData.size() > 0)
								{
									String[] temp1 = (String[])userData.get(0);
									fircoTrustStatus = temp1[20] == null ? "N" : temp1[20];
								}
								
								String icoreRes = "",apiStatus = "",senderCustId = "";
								
								try
								{
									senderCustId = usrCntrl.getSenderCustId(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId());
								}
								catch(Throwable t)
								{	
									Logger.log( "4003 Error in getSenderCustId()  ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
								}
								
								Logger.log("CIF Creation senderCustId : " + senderCustId,"API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
								
								Logger.log("fircoTrustStatus : " + fircoTrustStatus,"API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
								
								if("Y".equals(fircoTrustStatus))
								{
									if("".equals(senderCustId))
									{
										try
										{
											icoreRes = integrations.iCoreCIFCreationIntegration(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId());
										}
										catch(Throwable t)
										{
											Logger.log("Error in calling iCoreCIFCreationIntegration for Group Id : " + remitAPIReqDto.getGroupId() + " user ID : " + remitAPIReqDto.getUserId(),"APIUser.java", "UserEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
										}
										
										Logger.log("icoreRes : " + icoreRes,"API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
										
										String integrationFlag = "",custId = "";
										
										if(icoreRes.indexOf("~") > -1)
										{
											String temp1[] = icoreRes.split("~", -1);
											
											integrationFlag = temp1[0] == null ? "" : temp1[0];
											apiStatus		= temp1[1] == null ? "" : temp1[1];
											custId	 		= temp1[2] == null ? "" : temp1[2];
										}
										
										Logger.log("icoreRes :"+icoreRes+" integrationFlag :"+integrationFlag+" apiStatus :"+apiStatus+" custId :"+custId, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
										
										if(!"".equals(custId))
										{
											try
											{
												updateResult  = usrCntrl.updateSenderCustId(remitAPIReqDto.getGroupId(),remitAPIReqDto.getUserId(),custId);
											}
											catch(Throwable t)
											{	
												Logger.log( "4003 Error in updateSenderCustId()  ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
											}
											
											Logger.log("updateSenderCustId updateResult :"+updateResult , "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
										}
									}
								}
								
								if(!"".equals(senderCustId))
								{
									ArrayList icoreData = new ArrayList();
									String KYCDateUpdate = "";
									
									icoreData.add(remitAPIReqDto.getGroupId());
									icoreData.add(senderCustId);
									icoreData.add(remitAPIReqDto.getUserId());
									icoreData.add("N");
									icoreData.add(countryCode);
									
									try
									{
										KYCDateUpdate = integrations.iCoreKYCDateUpdateIntegration(icoreData);	
									}
									catch(Throwable t)
									{
										Logger.log("Error in iCoreDateKYCUpdateIntegration : for custId :" +senderCustId ,"API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
									}
									
									Logger.log("KYCDateUpdate :"+KYCDateUpdate , "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
								}	
							}
						}
						
						tuAPIRespDTO.setTuReason(msg);
						tuAPIRespDTO.setMessage("Success");
						tuAPIRespDTO.setStatus(status);
					}
					else
					{
						tuAPIRespDTO.setErrorCode("9012");
						tuAPIRespDTO.setErrorMessage("Error in updating TU response");
						tuAPIRespDTO.setStatus("F");
					}
				}
				else
				{
					TUStatus = "TU_TimeOut";
					nextAction = "ShuftiPro_DOC2";
					msg = "TU Validation Fail";
					status = "F";
					
					//Update TUStatus in Sender KYC Details		
					int updateResult = -1;
					ArrayList<String> tuDataList = new ArrayList<String>();		
					
					tuDataList.add(remitAPIReqDto.getGroupId());//0 strGroupId	
					tuDataList.add(remitAPIReqDto.getUserId());
					tuDataList.add(TUStatus);
					tuDataList.add(nextAction);	
					tuDataList.add(msg);
					tuDataList.add(tuReferenceId);
					tuDataList.add(eBVS);
					tuDataList.add(HRFA);
					tuDataList.add(HRFACode);
					tuDataList.add(Category);
					tuDataList.add(IDMatch);
					tuDataList.add(AuthQuestion);
					tuDataList.add(uniqueId);
					
					try
					{
						updateResult = grpCustRiskLimitCtrl.updateTUResponse(tuDataList);
					}
					catch(Throwable t)
					{
						Logger.log("Error in calling updateTUResponse()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
					}
					
					Logger.log("updateResult: "+updateResult+": msg :"+msg, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
					
					tuAPIRespDTO.setErrorCode("9012");
					tuAPIRespDTO.setErrorMessage(msg);
					tuAPIRespDTO.setStatus(status);
					return tuAPIRespDTO;
				}
			}
			else
			{
				tuAPIRespDTO.setErrorCode("9013");
				tuAPIRespDTO.setErrorMessage("User profile not updated");
				tuAPIRespDTO.setStatus("F");
			}
		}
		else
		{
			tuAPIRespDTO.setErrorCode("9013");
			tuAPIRespDTO.setErrorMessage("User data not found");
			tuAPIRespDTO.setStatus("F");
		}
		
		return tuAPIRespDTO;
	}
	
	public ExperianVerificationResponseDTO verifyUserWithExperian(RemitAPIRequestDTO remitAPIReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		ExperianVerificationResponseDTO experianAPIRespDTO = new ExperianVerificationResponseDTO();
	
		experianAPIRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		experianAPIRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		experianAPIRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		experianAPIRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", remitAPIReqDto.getUserId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		RGUserController usrCntrl = new RGUserController();
		ArrayList<String[]> result = new ArrayList<String[]>();
		try
		{
			result  = usrCntrl.getSenderDetails(remitAPIReqDto.getGroupId(), "", remitAPIReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}
		
		String address1 = "", kycActivity = "", kycAction ="";
		
		kycActivity = "Experian";
		
		if(result != null && result.size() > 0)
		{	
			String [] temp	= (String [])result.get(0);	
			
			address1 = (temp[8] == null ? "" : temp[8]);
			ArrayList<String> response1 = new ArrayList<String>();	
			
			//if(!"".equals(address1) && null != address1)
			
				Integrations integrations = new Integrations();
				String reqType = "USER_INITIATE";
				response1 = integrations.ExperianIntegration2(remitAPIReqDto.getGroupId(),remitAPIReqDto.getUserId(), result,reqType);
			
				String experianReferencNo = "", authenticationDecision = "", authenticationIndex = "", hrpCount = "", pepSanctionCount = "", description = "", code ="", pepStatus = "";
				String nextAction	= "";
				String experianStatus= "";
				String msg			= "";
				String verificationStatus = "PENDING";
				boolean callFerco = true; 
				
				if(response1 != null && response1.size() > 0)
				{
					experianReferencNo = (String)response1.get(1);
					authenticationDecision = (String)response1.get(2);
					hrpCount = (String)response1.get(3);
					pepSanctionCount = (String)response1.get(4);
					authenticationIndex = (String)response1.get(5);
					description = (String)response1.get(6);
					code = (String)response1.get(7);
					
					Logger.log( "response1 : " + response1  + " experianReferencNo : " + experianReferencNo + " authenticationDecision : " + authenticationDecision + " hrpCount : " + hrpCount + " pepSanctionCount : " + pepSanctionCount + " authenticationIndex : " + authenticationIndex + " description : " + description + " Code : " + code, "API_Verifications.java","Verifications",null , Logger.INFO, remitAPIReqDto.getGroupId());

					/*if(Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) == 0 && Integer.parseInt("" +pepSanctionCount) > 0)
					{
						experianStatus = "PEP";
						nextAction = "NSTP";
						msg = "Experian Validation Success but PEP Found";
					}
					else if(Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) == 0)
					{
						experianStatus = "Authenticated";
						nextAction = "KYC completed";
						msg = "Experian Validation Success";
					}
					else if(Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) > 0)
					{
						experianStatus = "Refer";
						nextAction = "Jumio";
						msg = "Experian Verification Partially Success";					
					}					
					else
					{
						experianStatus = "Fail";
						nextAction = "Jumio";
						msg = "Experian Verification Fail";
					}*/
					
					if(authenticationDecision.equalsIgnoreCase("Authenticated") && Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) == 0 && Integer.parseInt("" +pepSanctionCount) > 0)
					{
						experianStatus = "PEP";
						nextAction = "NSTP";
						pepStatus = "U";
						msg = "Experian Validation Success but PEP Found";
						verificationStatus = "PEP";
						callFerco = true;
						kycAction = "PEP";
					}
					//else if(Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) == 0)
					else if(authenticationDecision.equalsIgnoreCase("Authenticated") && Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) == 0)
					{
						experianStatus = "Authenticated";
						nextAction = "KYC completed";
						msg = "Experian Validation Success";
						verificationStatus = "PENDING";
						callFerco = true;
						kycAction = "Authenticated";
					}
					else if(authenticationDecision.equalsIgnoreCase("Authenticated") && Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) > 0)
					{
						experianStatus = "Refer";
						nextAction = "DOC_UPLOAD";
						msg = "Experian Verification Partially Success";
						verificationStatus = "PENDING";
						callFerco = true;
						kycAction = "Fail";
					}
					else if(authenticationDecision.equalsIgnoreCase("Refer") && Integer.parseInt("" +hrpCount) > 0)
					{
						experianStatus = "Refer";
						nextAction = "DOC_UPLOAD";
						msg = "Experian Verification Partially Success";
						verificationStatus = "PENDING";
						callFerco = true;
						kycAction = "Refer";
						
						EventHandler eh = new EventHandler();
						eh.setGroupId(remitAPIReqDto.getGroupId());
						eh.setUserId(remitAPIReqDto.getUserId());
						eh.setEventName("KYC_REFER_SMS");					
						eh.raiseEvent();		
			
						eh.setEventName("KYC_REFER_MAIL");
						eh.raiseEvent();
					}
					else if (authenticationDecision.equalsIgnoreCase("Not Authenticated") && Integer.parseInt("" +hrpCount) > 0)
					{
						experianStatus = "Fail";
						nextAction = "DOC_UPLOAD";
						msg = "Experian Verification Fail";
						verificationStatus = "PENDING";
						callFerco = true;
						kycAction = "Fail";
					}
					else
					{
						experianStatus = "Fail";
						nextAction = "DOC_UPLOAD";
						msg = "Experian Verification Fail";
						verificationStatus = "PENDING";
						callFerco = true;
						
						kycAction = "Fail";
					}
					
				}
				else
				{
					experianStatus = "Fail";
					nextAction = "DOC_UPLOAD";
					msg = "Experian Verification Fail";
					verificationStatus = "PENDING";
					callFerco = true;
					
					kycAction = "Fail";
				}
	
				//Update ExperianStatus in Sender KYC Details		
				int updateResult = -1;
				ArrayList<String> experianDataList = new ArrayList<String>();		
				
				experianDataList.add(remitAPIReqDto.getGroupId());//0 strGroupId	
				experianDataList.add(remitAPIReqDto.getUserId());
				experianDataList.add(experianStatus);
				experianDataList.add(nextAction);	
				experianDataList.add(msg);
				experianDataList.add(experianReferencNo);
				experianDataList.add(authenticationDecision);
				experianDataList.add(hrpCount);
				experianDataList.add(pepSanctionCount);
				experianDataList.add(pepStatus);
				experianDataList.add(authenticationIndex);
				
				try
				{
					updateResult = grpCustRiskLimitCtrl.updateExperianResponse(experianDataList);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling updateExperianResponse()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
				}
				
				Logger.log("updateResult: "+updateResult, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
				
				
				Logger.log("verificationStatus: "+verificationStatus+ " ferco call :"+callFerco, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());

				// call fircotrustIntegration
				
				if(callFerco)
				{	
					User user = new User();
					
					String fercoStatus = "";
					try
					{
						fercoStatus = user.callFircoTrustIntegration(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in calling updateExperianResponse()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
					}
					
					Logger.log("fercoStatus: "+fercoStatus, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());

					/*
					 * if("N".equals(fercoStatus) || "U".equals(fercoStatus) ||
					 * "H".equals(fercoStatus)) { verificationStatus = "PENDING"; } else
					 * if("R".equals(fercoStatus)) { verificationStatus = "FAIL"; } else
					 * if("Y".equals(fercoStatus)) { verificationStatus = "SUCCESS"; }
					 */
					
				}
				
				int verifyUpdateResult= -1;
				
				ArrayList verifyDate = new ArrayList<>();
				
				verifyDate.add(remitAPIReqDto.getGroupId());
				verifyDate.add(remitAPIReqDto.getUserId());
				verifyDate.add(verificationStatus);
				verifyDate.add("");
				verifyDate.add("");
				
				try
				{
					verifyUpdateResult = grpCustRiskLimitCtrl.updateVerificationStatus(verifyDate);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling updateVerificationStatus()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
				}
				
				Logger.log("verifyUpdateResult: "+verifyUpdateResult, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
				
				if("Fail".equals(experianStatus))
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId(remitAPIReqDto.getGroupId());
					eh.setUserId(remitAPIReqDto.getUserId());
					eh.setEventName("KYC_PENDING_SMS");					
					eh.raiseEvent();		
		
					eh.setEventName("KYC_PENDING_MAIL");
					eh.raiseEvent();
				}
				 
				if(updateResult != -1)
				{
					experianAPIRespDTO.setExperianStatus(experianStatus);
					experianAPIRespDTO.setExperianNextAction(nextAction);
					experianAPIRespDTO.setExperianReason(msg);
					experianAPIRespDTO.setMessage("Success");
					experianAPIRespDTO.setStatus("S");
				}
				else
				{
					experianAPIRespDTO.setErrorCode("9012");
					experianAPIRespDTO.setErrorMessage("Error in updating Experian response");
					experianAPIRespDTO.setStatus("F");
				}
				
				//Update Sender KYC Audit	
				int auditResult = -1;
				ArrayList<String> userData = new ArrayList<String>();		
				
				userData.add(remitAPIReqDto.getGroupId());	
				userData.add(remitAPIReqDto.getUserId());
				userData.add(kycActivity);
				userData.add(kycAction);	
				userData.add(remitAPIReqDto.getUserId());
				userData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				
				try
				{
					auditResult = grpCustRiskLimitCtrl.addSenderKYCAudit(userData);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling addSenderKYCAudit()", "API_Verifications.java", "KYC_Verifications", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
				}
				
				Logger.log("auditResult: "+auditResult+": UserId:"+remitAPIReqDto.getUserId(), "API_Verifications.java", "KYC_Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());
				
			/*}
			else
			{
				experianAPIRespDTO.setErrorCode("9013");
				experianAPIRespDTO.setErrorMessage("User profile not updated");
				experianAPIRespDTO.setStatus("F");
			}*/
		}
		else
		{
			experianAPIRespDTO.setErrorCode("9013");
			experianAPIRespDTO.setErrorMessage("User data not found");
			experianAPIRespDTO.setStatus("F");
		}
		
		return experianAPIRespDTO;
	}

	public RemitAPIResponseDTO updateRoyalMailResponse(RoyalMailRequestDTO royalMailAPIReqDto) throws Throwable {
			
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
	
		remitAPIRespDTO.setRequestId(royalMailAPIReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(royalMailAPIReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(royalMailAPIReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(royalMailAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(royalMailAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(royalMailAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(royalMailAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(royalMailAPIReqDto.getRemitRequestId());		
		
		siteValidation.checkMandatoryTxtbox("royalMailRequest", "royalMailRequest", royalMailAPIReqDto.getRoyalMailRequest());
		siteValidation.validateBase64Format("royalMailRequest", "royalMailRequest", royalMailAPIReqDto.getRoyalMailRequest());
		
		siteValidation.checkMandatoryTxtbox("royalMailResponse", "royalMailResponse", royalMailAPIReqDto.getRoyalMailResponse());
		//siteValidation.checkAlphaNumeric("royalMailResponse", "royalMailResponse", royalMailAPIReqDto.getRoyalMailResponse());
		siteValidation.validateBase64Format("royalMailResponse", "royalMailResponse", royalMailAPIReqDto.getRoyalMailResponse());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", royalMailAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", royalMailAPIReqDto.getUserId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(royalMailAPIReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,royalMailAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+royalMailAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		royalMailAPIReqDto.setRoyalMailRequest(base64.decodeString(royalMailAPIReqDto.getRoyalMailRequest()));
		royalMailAPIReqDto.setRoyalMailResponse(base64.decodeString(royalMailAPIReqDto.getRoyalMailResponse()));
		
		ArrayList<String> regData =new ArrayList<String>();	
	
		ArrayList<String> royalMailData = new ArrayList<String>();
		royalMailData.add(royalMailAPIReqDto.getGroupId());//0 strGroupId
		royalMailData.add(royalMailAPIReqDto.getUserId());//1 strUserId		
		royalMailData.add(royalMailAPIReqDto.getRoyalMailRequest());	
		royalMailData.add(royalMailAPIReqDto.getRoyalMailResponse());	
		
		int updateResult = -1;

		try
		{
			updateResult = grpCustRiskLimitCtrl.updateRoyalMailResponse(royalMailData);
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling insertJumioNetverifyData()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,royalMailAPIReqDto.getGroupId());
		}
		
		Logger.log("updateResult: "+updateResult, "API_Verifications.java", "Verifications", null, Logger.INFO,royalMailAPIReqDto.getGroupId());
		
		if(updateResult != -1 )
		{
			remitAPIRespDTO.setMessage("Success");
			remitAPIRespDTO.setStatus("S");
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Error in updating RoyalMail Data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}
	
	public RemitAPIResponseDTO updateCanadaPostResponse(CanadaPostRequestDTO canadaPostAPIReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
	
		remitAPIRespDTO.setRequestId(canadaPostAPIReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(canadaPostAPIReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(canadaPostAPIReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(canadaPostAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(canadaPostAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(canadaPostAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(canadaPostAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(canadaPostAPIReqDto.getRemitRequestId());		
		
		siteValidation.checkMandatoryTxtbox("canadaPostRequest", "canadaPostRequest", canadaPostAPIReqDto.getCanadaPostRequest());
		siteValidation.validateBase64Format("canadaPostRequest", "canadaPostRequest", canadaPostAPIReqDto.getCanadaPostRequest());
		
		siteValidation.checkMandatoryTxtbox("canadaPostResponse", "canadaPostResponse", canadaPostAPIReqDto.getCanadaPostResponse());
		//siteValidation.checkAlphaNumeric("canadaPostResponse", "canadaPostResponse", royalMailAPIReqDto.getCanadaPostResponse());
		siteValidation.validateBase64Format("canadaPostResponse", "canadaPostResponse", canadaPostAPIReqDto.getCanadaPostResponse());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", canadaPostAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", canadaPostAPIReqDto.getUserId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(canadaPostAPIReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,canadaPostAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+canadaPostAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		canadaPostAPIReqDto.setCanadaPostRequest(base64.decodeString(canadaPostAPIReqDto.getCanadaPostRequest()));
		canadaPostAPIReqDto.setCanadaPostResponse(base64.decodeString(canadaPostAPIReqDto.getCanadaPostResponse()));
		
		ArrayList<String> regData =new ArrayList<String>();	
	
		ArrayList<String> royalMailData = new ArrayList<String>();
		royalMailData.add(canadaPostAPIReqDto.getGroupId());//0 strGroupId
		royalMailData.add(canadaPostAPIReqDto.getUserId());//0 strUserId
		royalMailData.add(canadaPostAPIReqDto.getCanadaPostRequest());
		royalMailData.add(canadaPostAPIReqDto.getCanadaPostResponse());	
		
		int updateResult = -1;

		try
		{
			updateResult = grpCustRiskLimitCtrl.updateCanadaPostResponse(royalMailData);
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling insertJumioNetverifyData()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,canadaPostAPIReqDto.getGroupId());
		}
		
		Logger.log("updateResult: "+updateResult, "API_Verifications.java", "Verifications", null, Logger.INFO , canadaPostAPIReqDto.getGroupId());
		
		if(updateResult != -1 )
		{
			remitAPIRespDTO.setMessage("Success");
			remitAPIRespDTO.setStatus("S");
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Error in updating RoyalMail Data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}	
	
	public ShuftiProResponseDTO verifyUserShuftiPro(ShiuftiProOnSiteRequestDTO requestDto) throws Throwable{
		
		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();
	
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());

		siteValidation.checkMandatoryTxtbox("redirectUrl", "redirectUrl", requestDto.getRedirectUrl());
		
		siteValidation.checkMandatoryTxtbox("verifyType", "verifyType", requestDto.getVerifyType());
		siteValidation.checkSpaceValueEntered("verifyType", "verifyType", requestDto.getVerifyType());

		if( null == requestDto.getDocType1() || "".equals(requestDto.getDocType1()))
		{
			siteValidation.addErrorMessage("docType1", "Please select Primary ID", "context", "docType1", requestDto.getDocType1());
		}
		else
		{
			siteValidation.checkMandatoryTxtbox("docType1", "docType1", requestDto.getDocType1());
			siteValidation.checkSpaceValueEntered("docType1", "docType1", requestDto.getDocType1());
		}
		
		siteValidation.checkMandatoryTxtbox("docCountryCode1", "docCountryCode1", requestDto.getDocCountryCode1());
		siteValidation.checkSpaceValueEntered("docCountryCode1", "docCountryCode1", requestDto.getDocCountryCode1());
		siteValidation.checkStringValue("docCountryCode1", "docCountryCode1", requestDto.getDocCountryCode1());
		siteValidation.validateLength("docCountryCode1", "docCountryCode1", requestDto.getDocCountryCode1(), 2, 2);
		
		if(!"".equals(requestDto.getVerifyType()) && null != requestDto.getVerifyType())
		{
			if("ON_2".equals(requestDto.getVerifyType()))
			{
				if( null == requestDto.getDocType2() || "".equals(requestDto.getDocType2()))
				{
					siteValidation.addErrorMessage("docType2", "constraint.SecondaryId.violated", "context", "docType2", requestDto.getDocType2());
				}
				else
				{
					siteValidation.checkMandatoryTxtbox("docType2", "docType2", requestDto.getDocType2());
					siteValidation.checkSpaceValueEntered("docType2", "docType2", requestDto.getDocType2());
				}
				
				siteValidation.checkMandatoryTxtbox("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.checkSpaceValueEntered("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.checkStringValue("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.validateLength("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2(), 2, 2);
			
				//siteValidation.checkMandatoryTxtbox("docProvince2", "docProvince2", requestDto.getDocProvince2());
				siteValidation.checkSpaceValueEntered("docProvince2", "docProvince2", requestDto.getDocProvince2());
				siteValidation.validateCityState("docProvince2", "docProvince2", requestDto.getDocProvince2());
				siteValidation.validateLength("docProvince2", "docProvince2", requestDto.getDocProvince2(), 2, 60);
				
				/*siteValidation.checkSpaceValueEntered("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.checkStringValue("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.validateLength("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2(), 2, 2);*/
			}
			else if("ON_OFF_2".equals(requestDto.getVerifyType()))
			{
				if( null == requestDto.getDocType2() || "".equals(requestDto.getDocType2()))
				{
					siteValidation.addErrorMessage("docType2", "constraint.SecondaryId.violated", "context", "docType2", requestDto.getDocType2());
				}
				else
				{
					siteValidation.checkMandatoryTxtbox("docType2", "docType2", requestDto.getDocType2());
					siteValidation.checkSpaceValueEntered("docType2", "docType2", requestDto.getDocType2());
				}
				
			/*	siteValidation.checkMandatoryTxtbox("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.checkSpaceValueEntered("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.checkStringValue("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.validateLength("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2(), 2, 2);*/
				
				if(null == requestDto.getProofImage() || "".equals(requestDto.getProofImage()))
				{
					siteValidation.addErrorMessage("proofImage", "constraint.FileUpload.violated", "context", "ProofImage", requestDto.getProofImage());
				}
				else
				{
					siteValidation.checkMandatoryTxtbox("proofImage", "proofImage", requestDto.getProofImage());
				}
				
				siteValidation.checkMandatoryTxtbox("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.checkSpaceValueEntered("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.checkStringValue("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
				siteValidation.validateLength("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2(), 2, 2);
			
				//siteValidation.checkMandatoryTxtbox("docProvince2", "docProvince2", requestDto.getDocProvince2());
				siteValidation.checkSpaceValueEntered("docProvince2", "docProvince2", requestDto.getDocProvince2());
				siteValidation.validateCityState("docProvince2", "docProvince2", requestDto.getDocProvince2());
				siteValidation.validateLength("docProvince2", "docProvince2", requestDto.getDocProvince2(), 2, 60);
				
			}
		}
			
		
		//siteValidation.checkMandatoryTxtbox("docProvince1", "docProvince1", requestDto.getDocProvince1());
		siteValidation.checkSpaceValueEntered("docProvince1", "docProvince1", requestDto.getDocProvince1());
		siteValidation.validateCityState("docProvince1", "docProvince1", requestDto.getDocProvince1());
		siteValidation.validateLength("docProvince1", "docProvince1", requestDto.getDocProvince1(), 2, 60);
		
		
		if(!"".equals(requestDto.getDocType2()) && null != requestDto.getDocType2())
		{
			siteValidation.checkSpaceValueEntered("docType2", "docType2", requestDto.getDocType2());
		}
		
		if(!"".equals(requestDto.getDocProvince1()) && null != requestDto.getDocProvince1())
		{
			siteValidation.checkSpaceValueEntered("docProvince1", "docProvince1", requestDto.getDocProvince1());
			siteValidation.validateCityState("docProvince1", "docProvince1", requestDto.getDocProvince1());
			siteValidation.validateLength("docProvince1", "docProvince1", requestDto.getDocProvince1(), 2, 60);
		}
		
		//siteValidation.checkAlphaNumeric("netVerifyResponse", "netVerifyResponse", requestDto.getNetverifyResponse());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		ArrayList<String> userData = new ArrayList<>();
		userData.add(requestDto.getGroupId());//0
		userData.add(requestDto.getUserId());//1
		userData.add(requestDto.getRedirectUrl() == null ? "" : requestDto.getRedirectUrl());//2
		userData.add(requestDto.getVerifyType() == null ? "ON_1" : requestDto.getVerifyType());//3
		userData.add(requestDto.getDocType1() == null ? "" : requestDto.getDocType1());//4 
		userData.add(requestDto.getDocCountryCode1() == null ? "" : requestDto.getDocCountryCode1());//5
		userData.add(requestDto.getDocProvince1() == null ? "" : requestDto.getDocProvince1());//6
		userData.add(requestDto.getDocType2() == null ? "" : requestDto.getDocType2());//7 
		userData.add(requestDto.getDocCountryCode2() == null ? "" : requestDto.getDocCountryCode2());//8 
		userData.add(requestDto.getDocProvince2() == null ? "" : requestDto.getDocProvince2());//9 
		userData.add(requestDto.getProofImage() == null ? "" : requestDto.getProofImage());//10
		
		String status = "failed";

		Integrations integrations = new Integrations();
		try 
		{
			status = integrations.ShuftiProIntegration(userData);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in ShuftiProIntegration ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		String insertResult = "",reference = "",apiStatus = "",event = "",verificationUrl = "";
		
		Logger.log("shuftipro initiate response: : " + status, "API_Verifications.java", "Verifications", null, Logger.INFO,requestDto.getGroupId());

		//respMsg + "~"+ insertResult+ "~" +reference + "~" +apiStatus + "~"+event+ "~"+verificationUrl;
		if(status.indexOf("~") > -1)
		{
			String temp[] = status.split("~");
			
			insertResult = status.split("~", -1)[1];			
			reference = status.split("~", -1)[2];
			apiStatus = status.split("~", -1)[3];
			event = status.split("~", -1)[4];
			verificationUrl = status.split("~", -1)[5];
			status = status.split("~", -1)[0];    
		}

		if ("failed".equalsIgnoreCase(status)) {
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Error in shuftiProOnsite");
			remitAPIRespDTO.setStatus("F");
		} else {
			remitAPIRespDTO.setMessage("Success");
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setReference(reference);
			remitAPIRespDTO.setVerificationUrl(verificationUrl);
			remitAPIRespDTO.setCallbackUrl(requestDto.getCallBackUrl());
			remitAPIRespDTO.setRedirectUrl(requestDto.getRedirectUrl());
		}

		return remitAPIRespDTO;
	}
	
	public TransUnionResponseDTO updateTransUnionResponse(TransUnionRequestDTO tuReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		TransUnionResponseDTO remitAPIRespDTO = new TransUnionResponseDTO();
	
		remitAPIRespDTO.setRequestId(tuReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(tuReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(tuReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(tuReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(tuReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(tuReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(tuReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(tuReqDto.getRemitRequestId());		
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", tuReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", tuReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("tuResponseType", "tuResponseType", tuReqDto.getTuResponseType());
		
		if(tuReqDto.getTuResponseType() != null && !tuReqDto.getTuResponseType().equals("VERIFICATION"))
			siteValidation.checkMandatoryTxtbox("transunionRequestId", "transunionRequestId", tuReqDto.getTransunionRequestId());
		
		siteValidation.checkMandatoryTxtbox("transunionRequest", "transunionRequest", tuReqDto.getTransunionRequest());
		siteValidation.validateBase64Format("transunionRequest", "transunionRequest", tuReqDto.getTransunionRequest());
		
		siteValidation.checkMandatoryTxtbox("transunionResponse", "transunionResponse", tuReqDto.getTransunionResponse());
		siteValidation.validateBase64Format("transunionResponse", "transunionResponse", tuReqDto.getTransunionResponse());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(tuReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,tuReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+tuReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		tuReqDto.setTransunionRequest(base64.decodeString(tuReqDto.getTransunionRequest()));
		tuReqDto.setTransunionResponse(base64.decodeString(tuReqDto.getTransunionResponse()));

		
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> tuData = new ArrayList<String>();
		
		if(tuReqDto.getTuResponseType() != null && tuReqDto.getTuResponseType().equals("VERIFICATION"))
		{	
			HashMap<String, String> resultHM = new HashMap<String, String>();
			try 
			{
				resultHM = convertXMLToHashMap(tuReqDto.getTransunionResponse(), tuReqDto.getGroupId());
			} 
			catch (Exception e) 
			{
				Logger.log("Error in reading resultHM " + resultHM + "\nresponse : " + tuReqDto.getTransunionResponse(), "API_Verifications.java", "Verifications", null, Logger.INFO,tuReqDto.getGroupId());	
			}
			
			Logger.log("parsedResponse resultHM : " + resultHM , "API_Verifications.java", "Verifications", null, Logger.INFO,tuReqDto.getGroupId());	
				
			tuData.add(tuReqDto.getGroupId()); //groupId
			tuData.add(tuReqDto.getUserId()); //userId			
			tuData.add(tuReqDto.getTransunionRequest()); //Request	
			tuData.add(tuReqDto.getUserId()); //createdBy
			tuData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			tuData.add(tuReqDto.getTransunionResponse());//Repsponse
						
			int insertResult = -1;
			try
			{
				insertResult = integContrl.insertTUData(tuData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertIMPSData", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, tuReqDto.getGroupId());
			}
			
			if(insertResult != -1)
			{
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setTuRequestId("" + insertResult);
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("Error in storing TransUnion Data");
				remitAPIRespDTO.setStatus("F");
			}
		}
		else if(tuReqDto.getTuResponseType() != null) // && tuReqDto.getTuResponseType().equals("ANSWERDETAILS"))
		{	
			String tuReferenceId = "";
			HashMap<String, String> resultHM = new HashMap<String, String>();
			try 
			{
				resultHM = convertXMLToHashMap(tuReqDto.getTransunionResponse(), tuReqDto.getGroupId());
			} 
			catch (Exception e) 
			{
				Logger.log("Error in reading resultHM " + resultHM + "\nresponse : " + tuReqDto.getTransunionResponse(), "API_Verifications.java", "Verifications", null, Logger.INFO,tuReqDto.getGroupId());	
			}
			
			Logger.log("parsedResponse resultHM : " + resultHM , "API_Verifications.java", "Verifications", null, Logger.INFO,tuReqDto.getGroupId());	
					
			tuData.add(tuReqDto.getGroupId()); //groupId
			tuData.add(tuReqDto.getUserId()); //userId			
			tuData.add(""+tuReqDto.getTransunionRequestId()); //tuId
			tuData.add(tuReqDto.getTransunionResponse()); //response
			tuData.add(tuReferenceId);
			tuData.add(resultHM.get("eBVS") == null ? "" :  resultHM.get("eBVS"));
			tuData.add(resultHM.get("HRFA") == null ? "" :  resultHM.get("HRFA"));
			tuData.add(resultHM.get("HRFACode") == null ? "" :  resultHM.get("HRFACode"));
			tuData.add(resultHM.get("Category") == null ? "" :  resultHM.get("Category"));
			tuData.add(resultHM.get("IDMatch") == null ? "" :  resultHM.get("IDMatch"));
			tuData.add(resultHM.get("AuthQuestion") == null ? "" :  resultHM.get("AuthQuestion"));
			tuData.add(tuReqDto.getUserId()); //updatedBy
			tuData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId	
			tuData.add(tuReqDto.getTransunionRequest()); //examRequest
			tuData.add(tuReqDto.getTuResponseType()); //14
			
			int updateResult = -1;
			try
			{
				updateResult = integContrl.updateTUData(tuData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTUData tuData : " + tuData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, tuReqDto.getGroupId());
			}
			
			if(updateResult != -1)
			{
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("Error in updating TransUnion Data");
				remitAPIRespDTO.setStatus("F");
			}
		}		
		else
		{
			remitAPIRespDTO.setErrorCode("9013");
			remitAPIRespDTO.setErrorMessage("Missing parameter in TransUnion response data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}
	
	public HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	Logger.log("xmlMap : " + xmlMap.toString() , "API_Verifications.java", "Verifications", null, Logger.INFO, groupId);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		//need new method to add data in map as per below pattern(ContextData~EBVSIDResult) to get final result in single map
        		HashMap<String,String> formulatedMap = new XmlParser().getFormulatedMap(xmlMap, groupId);
        		
        		//need to set all params from doc and set
        		//respMap.put("EBVSIDResult", formulatedMap.get("ContextData~EBVSIDResult"));
        		
        		//respMap.put("EBVSIDResult", "Pass");
        		
        		//respMap = xmlMap.get("ContextData");
        		HashMap<String,Object> ss =  (HashMap<String,Object>)xmlMap.get("ContextData");
        		for(Map.Entry<String,Object> m: ss.entrySet())
        		{
        			respMap.put(m.getKey(), (String)m.getValue());
        		}
        	}
        }
        catch(Throwable t)
		{
			Logger.log("Error in convertXMLToHashMap for queryString :"+xmlString+":", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, groupId);
		}

        return respMap;
    }
	
	public HashMap<String, String> convertXMLToHashMapForExperian(String xmlString, String groupId) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	Logger.log("xmlMap : " + xmlMap.toString() , "API_Verifications.java", "Verifications", null, Logger.INFO, groupId);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{        		
        		//need new method to add data in map as per below pattern(ContextData~EBVSIDResult) to get final result in single map
                HashMap<String,String> formulatedMap = new XmlParser().getFormulatedMap(xmlMap, groupId);
        		
        		HashMap<String,Object> experian =  (HashMap<String,Object>)xmlMap.get("Experian");
            	
        		HashMap<String,Object> decisionHeader =  (HashMap<String,Object>)experian.get("DecisionHeader");
        		
        		for(Map.Entry<String,Object> m: decisionHeader.entrySet())
        		{
        			respMap.put(m.getKey(), (String)m.getValue());
        		}
        		
        		HashMap<String,Object> eiaResults =  (HashMap<String,Object>)experian.get("EIAResults");
        		
        		if(null != eiaResults)
        		{
        			String hrpCount = (String)eiaResults.get("ReturnedHRPCount");
            		
            		respMap.put("ReturnedHRPCount", hrpCount);  
            		
            		/*<ReturnedHRPCount>1</ReturnedHRPCount>
            		<ReturnedHRP>
            			<HighRiskPolRuleID>U155</HighRiskPolRuleID>
            			<HighRiskPolRuleText>Applicant age match found, but supplied Date of Birth match not found</HighRiskPolRuleText>
            		</ReturnedHRP>*/
        		}
        		
        		HashMap<String,Object> eiaMessageBlock = (HashMap<String,Object>)experian.get("EIAMessageBlock");
        		
        		if(null != eiaMessageBlock)
        		{
        			for(Map.Entry<String,Object> m: eiaMessageBlock.entrySet())
            		{
        				respMap.put(m.getKey(), (String)m.getValue());
            		}
        		}
        	}
        }
        catch(Throwable t)
		{
			Logger.log("Error in convertXMLToHashMapForExperian for queryString :"+xmlString+":", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, groupId);
		}

        return respMap;
    }

	public RemitAPIResponseDTO updateExperianResponse(ExperianRequestDTO experianReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
	
		remitAPIRespDTO.setRequestId(experianReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(experianReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(experianReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(experianReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(experianReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(experianReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(experianReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(experianReqDto.getRemitRequestId());		
		
		siteValidation.checkMandatoryTxtbox("responseType", "responseType", experianReqDto.getResponseType());
		
		siteValidation.checkMandatoryTxtbox("experianRequest", "experianRequest", experianReqDto.getExperianRequest());
		siteValidation.validateBase64Format("experianRequest", "experianRequest", experianReqDto.getExperianRequest());
		
		siteValidation.checkMandatoryTxtbox("experianResponse", "experianResponse", experianReqDto.getExperianResponse());
		siteValidation.validateBase64Format("experianResponse", "experianResponse", experianReqDto.getExperianResponse());

		siteValidation.checkMandatoryTxtbox("userId", "userId", experianReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", experianReqDto.getUserId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(experianReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,experianReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+experianReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		experianReqDto.setExperianRequest(base64.decodeString(experianReqDto.getExperianRequest()));
		experianReqDto.setExperianResponse(base64.decodeString(experianReqDto.getExperianResponse()));
			
		IntegrationsController integContrl = new IntegrationsController();		
		
		if(experianReqDto.getResponseType() != null && experianReqDto.getResponseType().equals("VERIFICATION"))
		{	
			HashMap<String, String> resultHM = new HashMap<String, String>();
			try 
			{
				resultHM = convertXMLToHashMapForExperian(experianReqDto.getExperianResponse(), experianReqDto.getGroupId());
			} 
			catch (Exception e) 
			{
				Logger.log("Error in reading resultHM " + resultHM + "\nresponse : " + experianReqDto.getExperianResponse(), "API_Verifications.java", "Verifications", null, Logger.INFO,experianReqDto.getGroupId());	
			}
			
			Logger.log("parsedResponse resultHM : " + resultHM , "API_Verifications.java", "Verifications", null, Logger.INFO,experianReqDto.getGroupId());	
						
			String experianReferencNo = "", authenticationIndex = "", hrpCount = "", pepSanctionCount = "", pepStatus = "";
			String nextAction	= "", authenticationIndexScore = "";
			String experianStatus= "";
			String msg			= "";
			
			if(resultHM != null && resultHM.size() > 0)
			{
				experianReferencNo 	= (resultHM.get("UniqueReferenceNo") == null ? "" : resultHM.get("UniqueReferenceNo"));
				authenticationIndex = (resultHM.get("AuthenticationDecision") == null ? "0" : resultHM.get("AuthenticationDecision"));
				hrpCount			= (resultHM.get("ReturnedHRPCount") == null ? "0" : resultHM.get("ReturnedHRPCount"));	
				pepSanctionCount	= (resultHM.get("PepSanctionCount") == null ? "0" : resultHM.get("PepSanctionCount"));
				authenticationIndexScore = (resultHM.get("AuthenticationIndex") == null ? "0" : resultHM.get("AuthenticationIndex"));
			
				//if(Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) == 0 && Integer.parseInt("" +pepSanctionCount) > 0)
				if(authenticationIndex.equalsIgnoreCase("Authenticated") && Integer.parseInt("" +hrpCount) == 0 && Integer.parseInt("" +pepSanctionCount) > 0)
				{
					experianStatus = "PEP";
					nextAction = "NSTP";
					pepStatus = "U";
					msg = "Experian Validation Success but PEP Found";
				}
				//else if(Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) == 0)
				else if(authenticationIndex.equalsIgnoreCase("Authenticated") && Integer.parseInt("" +hrpCount) == 0)
				{
					experianStatus = "Authenticated";
					nextAction = "KYC completed";
					msg = "Experian Validation Success";
					
					
				}
				else if(authenticationIndex.equalsIgnoreCase("Refer") && Integer.parseInt("" +hrpCount) > 0)
				{
					experianStatus = "Refer";
					nextAction = "Jumio";
					msg = "Experian Verification Partially Success";					
				}
				else if (authenticationIndex.equalsIgnoreCase("Not Authenticated") && Integer.parseInt("" +hrpCount) > 0)
				{
					experianStatus = "Fail";
					nextAction = "Jumio";
					msg = "Experian Verification Fail";
				}
				else
				{
					experianStatus = "Fail";
					nextAction = "Jumio";
					msg = "Experian Verification Fail";
				}
			}
			
			ArrayList<String> experianData = new ArrayList<String>();
			experianData.add(experianReqDto.getGroupId()); //groupId
			experianData.add(experianReqDto.getUserId()); //userId			
			experianData.add(experianReqDto.getExperianRequest()); //Request	
			experianData.add(experianReqDto.getUserId()); //createdBy
			experianData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			experianData.add(experianReqDto.getExperianResponse());//Repsponse			
			experianData.add(experianReferencNo);
			experianData.add(authenticationIndex);
			experianData.add(hrpCount);	
			experianData.add(pepSanctionCount);		
			experianData.add(experianStatus);
			experianData.add(nextAction);	
			experianData.add(msg);
			experianData.add(pepStatus);
			experianData.add(authenticationIndexScore);
			
			Logger.log("pepStatus : "+pepStatus + " experianReqDto.getUserId() : " + experianReqDto.getUserId(), "API_Verifications.java", "Verifications", null, Logger.INFO, experianReqDto.getGroupId());
						
			int insertResult = -1;
			try
			{
				insertResult = integContrl.addExperianResultData(experianData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling addExperianResultData", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, experianReqDto.getGroupId());
			}			
			
			if(insertResult != -1)
			{
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("Error in storing Experian Data");
				remitAPIRespDTO.setStatus("F");
			}
		}				
		else
		{
			remitAPIRespDTO.setErrorCode("9013");
			remitAPIRespDTO.setErrorMessage("Missing parameter in Experian response data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}

	public RemitAPIResponseDTO updateShuftiProCallBackResponse(ShiuftiProOnSiteRequestDTO requestDto) throws Throwable{
		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		RGUserController userCntrl = new RGUserController();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		//siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkMandatoryTxtbox("callBackResponse", "callBackResponse", requestDto.getCallBackResponse());
		siteValidation.checkSpaceValueEntered("callBackResponse", "callBackResponse", requestDto.getCallBackResponse());
		siteValidation.validateBase64Format("callBackResponse", "callBackResponse", requestDto.getCallBackResponse());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		 
		requestDto.setCallBackResponse(base64.decodeString(requestDto.getCallBackResponse()));
		 
		ArrayList<String> regData =new ArrayList<String>();
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		JSONObject jsonObject = new JSONObject(requestDto.getCallBackResponse());

		Logger.log("shuftipro callback response : "+requestDto.getCallBackResponse()+"\n jsonObject : "+jsonObject.toString(), "API_Verifications.java", "Verifications",null, Logger.INFO,requestDto.getGroupId());	

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(requestDto.getCallBackResponse());
		Map<String,String> respMap = trjsonp.readJSONRequestData(reqData);	
		
		Logger.log("response map : "+respMap, "API_Verifications.java", "Verifications",null, Logger.INFO,requestDto.getGroupId());	

		IntegrationsController integContrl = new IntegrationsController();
		
		String event = "",error = "",declineCodes = "",declineReasons = "",reference = "", shuftiProStatus = "";
		if(null != respMap && respMap.size() > 0)
		{
			reference = respMap.get("reference") == null ? ""  : respMap.get("reference");
			event = respMap.get("event") == null ? ""  : respMap.get("event");
			error = respMap.get("error") == null ? ""  : respMap.get("error");
			declineCodes = respMap.get("declined_codes") == null ? ""  : respMap.get("declined_codes");
			declineReasons = respMap.get("declined_reason") == null ? ""  : respMap.get("declined_reason");
			
			Logger.log("event : "+event+": reference : "+reference, "API_Verifications.java", "Verifications",null, Logger.INFO,requestDto.getGroupId());	
			
			ArrayList sendData1   = new ArrayList();
			String strUserId= "";
			
			try
			{
				sendData1  = grpCustRiskLimitCtrl.getShuftiProUserId(requestDto.getGroupId(),reference);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getShuftiProUserId()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}

			if(sendData1 != null && sendData1.size() > 0)
			{	
				String [] temp	= (String [])sendData1.get(0);	
				
				strUserId = temp[0] == null ? "" : temp[0];
			}
			
			ArrayList resData2   = new ArrayList();
			try
			{
				resData2  = integContrl.checkShufticallBackDate(requestDto.getGroupId(),strUserId);
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in checkShufticallBackDate()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(resData2 == null || resData2.size() <= 0)
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId(requestDto.getGroupId());
				eh.setMailBody(reference);
				eh.setEventName("OPS_SHUFTIPRO_MAIL");
				eh.raiseEvent();
			}
			
			ArrayList resData3   = new ArrayList();
			try
			{
				resData3  = integContrl.checkShuftiKYCUpdate(requestDto.getGroupId(),strUserId);
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in checkShuftiProData()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(resData3 == null || resData3.size() <= 0)
			{
				ArrayList resData1   = new ArrayList();
				try
				{
					resData1  = integContrl.checkShuftiProData(requestDto.getGroupId(),reference);
				}
				catch(Throwable t)
				{	
					Logger.log("4003 Error in checkShuftiProData()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("resData1 size "+resData1.size(), "API_Verifications.java", "Verifications",null, Logger.INFO,requestDto.getGroupId());
				
				if(resData1 == null || resData1.size() <= 0)
				{
					ArrayList userData   = new ArrayList();
					ArrayList senderData = new ArrayList();
					String userId = "", firstName = "", lastName ="", failReason = "",verifyType = "",selectedcountryCode1 = "",selectedCountryCode2 = "",countryCode = "";
					ArrayList<String> resData = new ArrayList<String>();
					int updateResult = -1;
					
					HashMap<String, String> map = new HashMap<String, String>();
					String docCountryCode1 = "",docCountryCode2 = "",docNumber1 = "",docNumber2= "",issue_date1 = "",issue_date2 = "",expiry_date1 = "",expiry_date2 = "", province1 = "", province2 = "", country1 = "", country2 = "",priIssueCountry ="" , secIssueCountry = "";
					
					if(!("request.deleted".equals(event) || "request.pending".equals(event)))
					{
						resData.add(requestDto.getGroupId());
						resData.add(reference);
						resData.add(requestDto.getCallBackResponse());
						resData.add(""); //api response
						resData.add(event);
						resData.add("");//verification url
						resData.add(error);
						resData.add(declineCodes);
						resData.add(declineReasons);
						resData.add(""); //status response
						resData.add(""); //basic response
						resData.add(""); //fail reason
						resData.add("S");
						resData.add("Y");
						resData.add(requestDto.getUserId());
						resData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId
						
						try
						{
							updateResult = integContrl.updateShuftiProDataFromReferenceId(resData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateShuftiProDataFromReferenceId tuData : " + resData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						try
						{
							userData  = grpCustRiskLimitCtrl.getShuftiProUserId(requestDto.getGroupId(),reference);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getShuftiProUserId()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
						}
			
						if(userData != null && userData.size() > 0)
						{	
							String [] temp	= (String [])userData.get(0);	
							
							userId = temp[0] == null ? "" : temp[0];
							selectedcountryCode1 = temp[1] == null ? "" : temp[1];
							selectedCountryCode2 = temp[2] == null ? "" : temp[2];
							verifyType = temp[3] == null ? "" : temp[3];
						}
					
						try
						{
							senderData   = userCntrl.getSenderDetails(requestDto.getGroupId(),"",userId);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getSenderDetails()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL,requestDto.getGroupId());
						}
						
						if(senderData != null && senderData.size() > 0)
						{	
							String [] temp= (String [])senderData.get(0);
							
							firstName   = temp[0] == null ? "" : temp[0];
							lastName    = temp[2] == null ? "" : temp[2];
							countryCode = temp[12] == null ? "" : temp[12];
						}
						
						Logger.log("userId :" + userId +": firstName :"+firstName+": lastName :"+lastName, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
						
						String canadaPostApplicable = "N", branchKYCApplicable ="N";
						
						if("verification.accepted".equals(event))
						{
							ArrayList shuftiData = new ArrayList();
							
							shuftiData.add(requestDto.getGroupId());
							shuftiData.add(userId);
							shuftiData.add(reference);
		
							Integrations integrations = new Integrations();
							
							try 
							{
								map = integrations.ShuftiProStatusIntegration(shuftiData);
							} 
							catch (Throwable t) 
							{
								Logger.log("Error in ShuftiProStatusIntegration ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
							}
							
							JSONObject jsonResObject = new JSONObject(requestDto.getCallBackResponse());
							
							JSONObject jsonChildObject = (JSONObject)jsonResObject.get("verification_data");
							
							JSONObject document = (JSONObject)jsonChildObject.get("document");
							
							JSONObject name = (JSONObject)document.get("name");
							
							String shuftiFirstName = (String)name.get("first_name");
							String shuftiLastName = (String)name.get("last_name");
							
							Logger.log("shuftiFirstName :" + shuftiFirstName +": shuftiLastName :"+shuftiLastName, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
							
							String apiRes = map.get("respMsg") == null ? "" : map.get("respMsg");
							
							Logger.log("status response : apiRes : " + apiRes, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
							
							JSONObject jsonResStatusObject = null;
							try 
							{
								jsonResStatusObject = new JSONObject(apiRes);
								JSONObject jsonResChildObject = (JSONObject)jsonResStatusObject.get("additional_data");
								
								try 
								{	
									JSONObject document1 = (JSONObject)jsonResChildObject.get("document");
									JSONObject proof1 = (JSONObject)document1.get("proof");
									
									docCountryCode1 = (String)(proof1.get("document_country_code") == null ? "" : proof1.get("document_country_code"));
									docNumber1 = (String)(proof1.get("document_number") == null ? "" : proof1.get("document_number"));
									
									try
									{
										if(proof1.has("issue_date"))
											issue_date1 = (String)(proof1.get("issue_date") == null ? "" : proof1.get("issue_date"));
									} 
									catch (Exception e) 
									{
										Logger.log("Error while json converting apiRes : " + resData, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
									}
									
									expiry_date1 = (String)(proof1.get("expiry_date") == null ? "" : proof1.get("expiry_date"));
									country1 = (String)(proof1.get("document_country") == null ? "" : proof1.get("document_country"));
									
									if(proof1.has("document_state_code"))
										province1 = (String)(proof1.get("document_state_code") == null ? "" : proof1.get("document_state_code"));
								}
								catch (Throwable t) 
								{
									Logger.log("Error in reading document 1 details :", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
								}
								
								if("ON_2".equals(verifyType) || "ON_OFF_2".equals(verifyType))
								{
									try
									{
										JSONObject document2 = (JSONObject)jsonResChildObject.get("document_two");
										JSONObject proof2 = (JSONObject)document2.get("proof");
								
										docCountryCode2 = (String)(proof2.get("document_country_code") == null ? "" : proof2.get("document_country_code"));
										docNumber2 = (String)(proof2.get("document_number") == null ? "" : proof2.get("document_number"));
										expiry_date2 = (String)(proof2.get("expiry_date") == null ? "" : proof2.get("expiry_date"));
										country2 = (String)(proof2.get("document_country") == null ? "" : proof2.get("document_country"));
										if(proof2.has("province"))
											province2 = (String)(proof2.get("province") == null ? "" : proof2.get("province"));
									
									}
									catch (Throwable t) 
									{
										Logger.log("Error in reading document 2 details :", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
									}
								}
							}
							catch (Throwable t) 
							{
								Logger.log("Error in ShuftiProStatusIntegration ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
							}
							
							Logger.log("after additional data issue_date1 :"+issue_date1+": expiry_date1 :"+expiry_date1+": issue_date2 :"+issue_date2+": expiry_date2 :"+expiry_date2, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
							
							// get date from verification_data if document two data not found
							if("ON_2".equals(verifyType) || "ON_OFF_2".equals(verifyType))
							{
								if(null == docCountryCode2 || "".equals(docCountryCode2) || null == docNumber2 || "".equals(docNumber2))
								{
									JSONObject jsonRes1StatusObject = null;
									try 
									{
										jsonRes1StatusObject = new JSONObject(apiRes);
										
										JSONObject jsonResChildObject = (JSONObject)jsonRes1StatusObject.get("verification_data");
										
										JSONObject document2 = (JSONObject)jsonResChildObject.get("document_two");
								
										docNumber2 = (String)(document2.get("document_number") == null ? "" : document2.get("document_number"));
										
									}
									catch (Throwable t) 
									{
										Logger.log("Error in ShuftiProStatusIntegration ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
									}
									// set docCountryCode2 to canada as default
									docCountryCode2 = "CA";
								}
							}
							
							Logger.log("shuptifpro data : verifyType : " + verifyType+ " selectedcountryCode1 : "+selectedcountryCode1 + " selectedcountryCode2 : "+selectedCountryCode2 , "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
		
							Logger.log("shuptifpro data : docCountryCode1 : " + docCountryCode1+ " docNumber1 : "+docNumber1+ " docCountryCode2 : "+docCountryCode2+ " docNumber2 : "+docNumber2 , "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
							
							GroupController grpCntrl 	= new GroupController();
							double curMatchPercent  = 0.0;
							
							double matchPercentage = grpCntrl.getNameMatchPercentage(requestDto.getGroupId());
							
							curMatchPercent = NameMatch.getMaxPercentMatch((firstName + " " + lastName), (shuftiFirstName + " " + shuftiLastName));
							
							Logger.log("curMatchPercent :" + curMatchPercent +": matchPercentage :"+matchPercentage, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
						
							if(curMatchPercent < matchPercentage)
							{						
								failReason = "Document name matching percentage is " + curMatchPercent;
								shuftiProStatus = "FAIL";
								canadaPostApplicable = "N"; //"Y";
								branchKYCApplicable = "N";
							}
							else
							{
								shuftiProStatus = "SUCCESS";
							}
							
							if("ON_2".equals(verifyType) || "ON_OFF_2".equals(verifyType))
							{
								if(docNumber1.equals(docNumber2))
								{
									failReason = "Identical documents";
									shuftiProStatus = "FAIL";
									canadaPostApplicable = "N"; //"Y";
								}
								
								if(!(selectedcountryCode1.equals(docCountryCode1) && selectedCountryCode2.equals(docCountryCode2)))
								{
									failReason = "document country does not match";
									shuftiProStatus = "FAIL";
									canadaPostApplicable = "N"; //"Y";
								}
							}
							else
							{
								if(!(selectedcountryCode1.equals(docCountryCode1)))
								{
									failReason = "document country does not match";
									shuftiProStatus = "FAIL";
									canadaPostApplicable = "N"; //"Y";
								}
							}
						}
						else if("verification.declined".equals(event))
						{
							shuftiProStatus = "FAIL";
							canadaPostApplicable = "N"; //"Y";
						}
						else
						{
							shuftiProStatus = "PENDING";
						}
						
						Logger.log("shuftiProStatus :" + shuftiProStatus +": failReason :"+failReason+": branchKYCApplicable :"+branchKYCApplicable, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
						
						resData = new ArrayList<>();
						resData.add(requestDto.getGroupId());
						resData.add(reference);
						resData.add(shuftiProStatus);
						resData.add(branchKYCApplicable);
						resData.add(canadaPostApplicable);
						
						updateResult = -1;
						try
						{
							updateResult = integContrl.updateShuftiProKYCDetails(resData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateShuftiProKYCDetails tuData : " + resData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						int updateCount = -1;
						
						if("verification.declined".equals(event) || "verification.accepted".equals(event))
						{
							resData = new ArrayList<>();
							resData.add(requestDto.getGroupId());
							resData.add(userId);
							
							try
							{
								updateCount = integContrl.updateShuftiProKYCCount(resData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateShuftiProKYCDetails tuData : " + resData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
							}
						}
						
						Logger.log("updateCount : " + updateCount+": userId :"+userId, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
						
						resData = new ArrayList<>();
						int failUpdateResult = -1;
						//update failReason
						resData.add(requestDto.getGroupId());
						resData.add(reference);
						resData.add("");
						resData.add(""); //api response
						resData.add(event);
						resData.add("");//verification url
						resData.add("");
						resData.add("");
						resData.add("");
						resData.add(""); //status response
						resData.add(""); //basic response
						resData.add(failReason); //fail Reason
						resData.add("S");
						resData.add("Y");
						resData.add(requestDto.getUserId());
						resData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId
						
						try
						{
							failUpdateResult = integContrl.updateShuftiProDataFromReferenceId(resData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateShuftiProDataFromReferenceId tuData : " + resData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
						}
					}
					else
					{
						updateResult = 1;
					}
			
					if("verification.accepted".equals(event) && "SUCCESS".equals(shuftiProStatus))
					{	
						String docType = "", path = "", access_token = "";
						try
						{
							JSONObject jsonChildObject = (JSONObject)jsonObject.get("verification_data");
							Iterator iterator  = jsonChildObject.keys();
							String key = null;
							while(iterator.hasNext())
							{
								key = (String)iterator.next();
								
								if(key.equals("document"))
								{
									JSONObject jsonChildObject1 = (JSONObject)jsonChildObject.get(key);
									
									JSONArray doc =	(JSONArray) jsonChildObject1.get("selected_type");
								
									if(doc.optString(0).equals("passport"))
									{
										docType = "PP";
									}
									else if(doc.optString(0).equals("driving_license"))
									{
										docType = "DL";
									}
									else
									{
										docType = "OT";
									}
								}
							}
							
							/*HashMap<String, String> map = new HashMap<String, String>();
							
							ArrayList shuftiData = new ArrayList();
							
							shuftiData.add(requestDto.getGroupId());
							shuftiData.add(userId);
							shuftiData.add(reference);
		
							Integrations integrations = new Integrations();
							
							try 
							{
								map = integrations.ShuftiProStatusIntegration(shuftiData);
							} 
							catch (Throwable t) 
							{
								Logger.log("Error in ShuftiProStatusIntegration ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
							}*/
							
							String proofs = map.get("proofs") == null ? "" : map.get("proofs");
							
							Logger.log("proofs " +proofs ,"API_Verifications.java", "Verifications", null, Logger.INFO);
							
							JSONObject jsonProofObject = null;
							try 
							{
								jsonProofObject = new JSONObject(proofs);
							} 
							catch(Throwable t)
							{
								Logger.log("Error while converting json ","API_Verifications.java", "Verifications", t, Logger.CRITICAL);
							}
							
							ArrayList fileData = new ArrayList();
							int result = -1;
							
							access_token = (String)jsonProofObject.get("access_token");
							Logger.log("access_token : "+access_token ,"API_Verifications.java", "Verifications", null, Logger.INFO);
		
							if(null != jsonProofObject)
							{
								try 
								{	
									//JSONObject jsonChildObject1 = (JSONObject)jsonProofObject.get("proofs");
									Iterator iterator1  = jsonProofObject.keys();
									String key1 = null;
									while(iterator1.hasNext())
									{
										key1 = (String)iterator1.next();
										
										if(key1.equals("face") || key1.equals("document") || key1.equals("documenttwo"))
										{
											JSONObject jsonChildObject1 = (JSONObject)jsonProofObject.get(key1);
											
											path =	jsonChildObject1.get("proof") == null ? "" : (String)jsonChildObject1.get("proof");
											
											Logger.log("key1 : "+key1 ,"API_Verifications.java", "Verifications", null, Logger.INFO);
											
											String strImageName = "" , strJumioScanId = "";
											
											if(null!= path && !"".equals(path))
											{
												Logger.log("path : "+path, "API_Verifications.java", "Verifications", null, Logger.INFO);
												
												/*String[] temp  = path.split("/");
												String temp2   = temp[6] == null ? "" : temp[6];
												strImageName   = temp2.split("\\?")[0];
												strJumioScanId = temp2.split("\\?")[1];*/
												
												int lastIndex = path.lastIndexOf("/");											
												
												strImageName = path.substring(lastIndex + 1, path.length());
												strImageName = strImageName;
												
												Logger.log("path : "+path +" strImageName :"+strImageName +" strJumioScanId :"+strJumioScanId , "API_Verifications.java", "Verifications", null, Logger.INFO);
												
												fileData.add(requestDto.getGroupId());
												fileData.add(userId);
												fileData.add(docType);
												fileData.add(path);//3
												fileData.add(strImageName);//4
												fileData.add(access_token);//5
											}
		
											/*if("document".equals(key1) || key1.equals("documenttwo"))
											{
												 path =	 jsonChildObject1.get("additional_proof") == null ? "" : (String)jsonChildObject1.get("additional_proof");
												 Logger.log("key1 : "+key1 ,"API_Verifications.java", "Verifications", null, Logger.INFO);
												
												if(null!= path && !"".equals(path))
												{
													String[] temp  = path.split("/");
													String temp2   = temp[6] == null ? "" : temp[6];
													strImageName   = temp2.split("\\?")[0];
													strJumioScanId = temp2.split("\\?")[1];
													
													Logger.log("path : "+path +" strImageName :"+strImageName +" strJumioScanId :"+strJumioScanId , "API_Verifications.java", "Verifications", null, Logger.INFO);
													
													fileData.add(path);//3
													fileData.add(strImageName);//4
												}
											}*/
										}
									}
									
									Logger.log("fileData "+fileData.size() +": fileData :"+fileData,"API_Verifications.java", "Verifications", null, Logger.INFO);
								} 
								catch(Throwable t)
								{
									Logger.log("Error while readng json ","API_Verifications.java", "Verifications", t, Logger.CRITICAL);
								}
								
								if(fileData.size() > 4)
								{
									try
									{
										result = grpCustRiskLimitCtrl.addShuftiProCallBackFileData(fileData);
									}
									catch(Throwable t)
									{
										Logger.log("Error in calling addNetVerifyCallBackFileData()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
									}
								}
							}
							Logger.log("addNetVerifyCallBackFileDataresult: " + result, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
							
							String apiRes = map.get("respMsg") == null ? "" : map.get("respMsg");
							
							Logger.log("addNetVerifyCallBackFileDataresult: apiRes : " + apiRes, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
							
							JSONObject jsonResObject = null;
							
							try 
							{
								jsonResObject = new JSONObject(apiRes);
								
								JSONObject jsonResChildObject1 = (JSONObject)jsonResObject.get("verification_data");
		
								JSONObject veriDocument1 = (JSONObject)jsonResChildObject1.get("document");
								
								try
								{
									if("".equals(issue_date1))
									{
										if(veriDocument1.has("issue_date"))
											issue_date1 = (String)(veriDocument1.get("issue_date") == null ? "" : veriDocument1.get("issue_date"));
									}
								} 
								catch (Exception e) 
								{
									Logger.log("Error while json converting apiRes : " + resData, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
								}
								
								if("".equals(expiry_date1))
								{
									expiry_date1 = (String)(veriDocument1.get("expiry_date") == null ? "" : veriDocument1.get("expiry_date"));
								}
		
								JSONArray docType1 =	(JSONArray) veriDocument1.get("selected_type");
								
								JSONArray docType2 = null;
								
								if("ON_2".equals(verifyType) || "ON_OFF_2".equals(verifyType))
								{
									try
									{
										JSONObject veriDocument2 = (JSONObject)jsonResChildObject1.get("document_two");
										
										try
										{
											if("".equals(issue_date2))
											{
												issue_date2 = (String)(veriDocument2.get("issue_date") == null ? "" : veriDocument2.get("issue_date"));
											}
										} 
										catch (Exception e) 
										{
											Logger.log("Error while json converting apiRes issue_date : " + veriDocument2, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
										}
										
										if("".equals(expiry_date2))
										{
											expiry_date2 = (String)(veriDocument2.get("expiry_date") == null ? "" : veriDocument2.get("expiry_date"));
										}
										
										try
										{
											docType2 =	(JSONArray) veriDocument2.get("selected_type");
										} 
										catch (Exception e) 
										{
											Logger.log("Error while json converting veriDocument2 - selected_type: " + veriDocument2, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
										}
										
									} 
									catch (Exception e) 
									{
										Logger.log("Error while json converting apiRes - document_two: " + jsonResChildObject1, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
									}
									
								}
								
								Logger.log("after Verification data issue_date1 :"+issue_date1+": expiry_date1 :"+expiry_date1+": issue_date2 :"+issue_date2+": expiry_date2 :"+expiry_date2, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
							
								
								if(!"".equals(issue_date1))
								{
									DateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd");
									DateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
						
									try 
									{
										Date date = sdf.parse(issue_date1);
										issue_date1 = sdf1.format(date);
									}
									catch(Throwable t)
									{
										Logger.log(" Error while calling parsing  issue_date1 : " + t +":issue_date1:"+issue_date1, "API_Verifications.java", "Verifications", t, Logger.CRITICAL,requestDto.getGroupId());
										issue_date1 = "";
									}
								}
								
								if(!"".equals(issue_date2))
								{
									DateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd");
									DateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
						
									try 
									{
										Date date = sdf.parse(issue_date2);
										issue_date2 = sdf1.format(date);
									}
									catch(Throwable t)
									{
										Logger.log(" Error while calling parsing  issue_date2 : " + t +":issue_date2:"+issue_date2,  "API_Verifications.java", "Verifications", t, Logger.CRITICAL,requestDto.getGroupId());
										issue_date2 = "";
									}
								}
								
								
								
								String docCode1 = "",docCode2 = "";
								
								if("passport".contains(docType1.optString(0)))
								{
									if("Canada".equalsIgnoreCase(country1))
										docCode1 = "P0002R";
									else
										docCode1 = "P0056R";
								}
								else if("driving_license".contains(docType1.optString(0)))
								{
									docCode1 = "P0001R";
								}
								else if("id_card".contains(docType1.optString(0)))
								{
									docCode1 = "P0036R";
								}
								else
								{
									docCode1 = "OTHR";
								}
								
								if(null != docType2)
								{
									if("driving_license".contains(docType2.optString(0)))
									{
										docCode2 = "S0033R";
									}
									else if("work_permit".contains(docType2.optString(0)))
									{
										docCode2 = "S0019R";
									}
									else if("study_permit".contains(docType2.optString(0)))
									{
										docCode2 = "S0019R";
									}
									else if("copr_permit".contains(docType2.optString(0)))
									{
										docCode2 = "S0020R";
									}
									else if("id_card".contains(docType2.optString(0)))
									{
										docCode2 = "S0036R";
									}
									else if("PR Card".contains(docType2.optString(0)))
									{
										docCode1 = "S0036R";
									}
									else
									{
										docCode2 = "OTHR";
									}
								}
		
								//to be implemented -- P0023R	CIC Form IMM1442 | P0024R	CIC Form IMM5292
								
								if("".equals(issue_date1))
								{
									issue_date1 = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
								}
								
								if("".equals(issue_date2))
								{
									issue_date2 = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
								}
								
								if(!"".equals(province1))
									priIssueCountry = province1+" "+country1;
								else
									priIssueCountry = country1;
								
								if(!"".equals(province2))
									secIssueCountry = province2+" "+country2;
								else
									secIssueCountry = country2;
								
								RGUserController usrCntrl = new RGUserController();
								
								int updDocResult = -1;
								
								ArrayList usrData = new ArrayList();
								
								usrData.add(requestDto.getGroupId());
								usrData.add(userId);
								usrData.add(docCode1);
								usrData.add(docNumber1);
								usrData.add(issue_date1 == "" ? null : issue_date1);
								usrData.add(expiry_date1 == "" ? null : expiry_date1);
								usrData.add(priIssueCountry);
								usrData.add(docCode2);
								usrData.add(docNumber2);
								usrData.add(issue_date2 == "" ? null : issue_date2);
								usrData.add(expiry_date2 == "" ? null : expiry_date2);
								usrData.add(secIssueCountry);
								
								if(("passport".contains(docType1.optString(0))))
								{
									usrData.add("");
									usrData.add(docNumber1);
									usrData.add(priIssueCountry);
									usrData.add(expiry_date1 == "" ? null : expiry_date1);
									usrData.add(issue_date1 == "" ? null : issue_date1);
								}
								else if(( null != docType2 && "Foreign Passport".contains(docType2.optString(0))))
								{
									usrData.add("");
									usrData.add(docNumber2);
									usrData.add(secIssueCountry);
									usrData.add(expiry_date2 == "" ? null : expiry_date2);
									usrData.add(issue_date2 == "" ? null : issue_date2);
								}
								else
								{
									usrData.add("");
									usrData.add(null);
									usrData.add("");
									usrData.add("");
									usrData.add("");
								}
								
								Logger.log("updateSenderDocDtls usrData : "+ usrData, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
								
								try
								{
									updDocResult = usrCntrl.updateSenderDocDtls(usrData);
								}
								catch(Throwable t)
								{
									Logger.log("Error while calling updateSenderDocDtls usrData : " + usrData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
								}
								
								Logger.log("updateSenderDocDtls updDocResult : "+ updDocResult, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
							
								String fircoTrustStatus = "";
								ArrayList userData1   = new ArrayList();
								
								try
								{
									userData1 = usrCntrl.getSenderKYCDetails(requestDto.getGroupId(), userId);
								}
								catch(Throwable t)
								{
									Logger.log(" Error in getSenderDetails " , "API_Verifications.java", "Verifications", t, Logger.CRITICAL,requestDto.getGroupId());
								}
								
								if(userData1 != null && userData1.size() > 0)
								{
									String[] temp1 = (String[])userData1.get(0);
									fircoTrustStatus = temp1[20] == null ? "N" : temp1[20];
								}
								
								Logger.log("fircoTrustStatus : " + fircoTrustStatus,"API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
								
								if("Y".equals(fircoTrustStatus))
								{
									Integrations integrations = new Integrations();
									
									String icoreRes = "",status = "",senderCustId = "";
									try
									{
										senderCustId = usrCntrl.getSenderCustId(requestDto.getGroupId(), userId);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in getSenderCustId()  ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
									}
									
									Logger.log("CIF Creation senderCustId : " + senderCustId,"API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
									
									if("".equals(senderCustId))
									{
										try
										{
											icoreRes = integrations.iCoreCIFCreationIntegration(requestDto.getGroupId(), userId);
										}
										catch(Throwable t)
										{
											Logger.log("Error in calling iCoreCIFCreationIntegration for Group Id : " + requestDto.getGroupId() + " user ID : " + userId,"APIUser.java", "UserEP", t, Logger.CRITICAL, requestDto.getGroupId());
										}
										
										Logger.log("icoreRes : " + icoreRes,"APIUser.java", "UserEP", null, Logger.INFO, requestDto.getGroupId());
										
										String integrationFlag = "",custId = "";
										
										if(icoreRes.indexOf("~") > -1)
										{
											String temp1[] = icoreRes.split("~", -1);
											
											integrationFlag = temp1[0] == null ? "" : temp1[0];
											status			= temp1[1] == null ? "" : temp1[1];
											custId	 		= temp1[2] == null ? "" : temp1[2];
										}
										
										Logger.log("icoreRes :"+icoreRes+" integrationFlag :"+integrationFlag+" status :"+status+" custId :"+custId, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
										
										if(!"".equals(custId))
										{
											try
											{
												updateResult  = usrCntrl.updateSenderCustId(requestDto.getGroupId(),userId,custId);
											}
											catch(Throwable t)
											{	
												Logger.log( "4003 Error in updateSenderCustId()  ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
											}
											
											Logger.log("updateSenderCustId updateResult :"+updateResult , "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
										}
									}
									else
									{
										ArrayList icoreData = new ArrayList();
										String KYCDateUpdate = "";
										
										icoreData.add(requestDto.getGroupId());
										icoreData.add(senderCustId);
										icoreData.add(userId);
										icoreData.add("N");
										icoreData.add(countryCode);
										
										try
										{
											KYCDateUpdate = integrations.iCoreKYCDateUpdateIntegration(icoreData);	
										}
										catch(Throwable t)
										{
											Logger.log("Error in iCoreDateKYCUpdateIntegration : for custId :" +senderCustId ,"API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
										}
										
										Logger.log("KYCDateUpdate :"+KYCDateUpdate , "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
									}
								}
								
								EventHandler eh = new EventHandler();
								eh.setGroupId(requestDto.getGroupId());
								eh.setUserId(userId);
								eh.setEventName("KYC_SUCCESS_SMS");					
								eh.raiseEvent();		
					
								eh.setEventName("KYC_SUCCESS_MAIL");
								eh.raiseEvent();
							} 
							catch (JSONException e) 
							{
								Logger.log("Error while json converting apiRes : " + resData, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
							}
							
							Logger.log("user file uploaded successfully : "+ result, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
						
						} 
						catch(Throwable t)
						{
							Logger.log("Error while readng json ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL);
						}
					}
			
					if(!"request.pending".equals(event))
					{
						Integrations intg = new Integrations();
					
						String deleteString = "";
						try
						{
							deleteString = intg.shuftiProDeleteIntegration(requestDto.getGroupId(), reference, userId);
						}
						catch(Throwable t)
						{
							Logger.log("Error in calling shuftiProDeleteIntegration()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						Logger.log("shufti pro  data delete status  : "+ deleteString, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
					}
					
					if(updateResult != -1)
					{
						remitAPIRespDTO.setMessage("Call Back response updated successfully");
						remitAPIRespDTO.setStatus("S");
						remitAPIRespDTO.setReference(reference);
						remitAPIRespDTO.setEvent(event);
					}
					else
					{
						remitAPIRespDTO.setErrorCode("9012");
						remitAPIRespDTO.setErrorMessage("Error in updating Shufti Pro callback response Data");
						remitAPIRespDTO.setStatus("F");
					}
				}
				else
				{
					remitAPIRespDTO.setErrorCode("9012");
					remitAPIRespDTO.setErrorMessage("call back response already updated !");
					remitAPIRespDTO.setStatus("F");
				}
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("Success call back response already updated !");
				remitAPIRespDTO.setStatus("F");
			}
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Error in Parsing call back response Data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}

	public ShuftiProResponseDTO shuftiProOffSite(ShuftiProOffSiteRequestDTO requestDto) throws Throwable{
		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("documentProof", "documentProof", requestDto.getDocumentProof());
		siteValidation.checkMandatoryTxtbox("additionalProof", "additionalProof", requestDto.getAdditionalProof());
		siteValidation.checkAlphaNumeric("addressProof", "addressProof", requestDto.getAddressProof());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		ArrayList<String> userData = new ArrayList<>();
		userData.add(requestDto.getGroupId());
		userData.add(requestDto.getUserId());
		userData.add(requestDto.getDocumentProof() == null ? "" : requestDto.getDocumentProof());
		userData.add(requestDto.getAdditionalProof() == null ? "" : requestDto.getAdditionalProof());
		userData.add(requestDto.getAddressProof()  == null ? "" : requestDto.getAddressProof());
		
		String status = "failed";

		Integrations integrations = new Integrations();
		try 
		{
			status = integrations.ShuftiProOffsiteIntegration(userData);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in ShuftiProOffsiteIntegration ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		String insertResult = "",reference = "",apiStatus = "",event = "",declinedCodes = "",declinedReasons = "";
		
		Logger.log(" status response: : " + status, "API_Verifications.java", "Verifications", null, Logger.INFO,requestDto.getGroupId());

		//respMsg + "~"+ insertResult+ "~" +reference + "~" +apiStatus + "~"+event+ "~"+verificationUrl;
		if(status.indexOf("~") > -1)
		{
			String temp[] = status.split("~");
			
			insertResult = status.split("~", -1)[1];			
			reference = status.split("~", -1)[2];
			apiStatus = status.split("~", -1)[3];
			event = status.split("~", -1)[4];
			declinedCodes = status.split("~", -1)[5];
			declinedReasons = status.split("~", -1)[6];
			status = status.split("~", -1)[0];    
		}
		
		if(!"".equals(event) && !"".equals(reference))
		{
			String shuftiProStatus = "";
			String canadaPostApplicable = "N", branchKYCApplicable ="N";
			
			if("verification.accepted".equals(event))
			{
				shuftiProStatus = "SUCCESS";
			}
			else if("verification.declined".equals(event))
			{
				shuftiProStatus = "FAILED";
				canadaPostApplicable = "N"; //"Y";
				branchKYCApplicable = "Y";
			}
			else
			{
				shuftiProStatus = "PENDING";
			}
			
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList resData = new ArrayList<>();
			resData.add(requestDto.getGroupId());
			resData.add(reference);
			resData.add(shuftiProStatus);
			resData.add(branchKYCApplicable);
			resData.add(canadaPostApplicable);
			
			int updateResult = -1;
			try
			{
				updateResult = integContrl.updateShuftiProKYCDetails(resData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateShuftiProKYCDetails tuData : " + resData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}			
		}

		if ("failed".equalsIgnoreCase(status)) 
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Error in shuftiProOffsite");
			remitAPIRespDTO.setStatus("F");
		} 
		else 
		{
			if(!"".equals(event))
			{
				if("verification.accepted".equals(event))
				{
					remitAPIRespDTO.setMessage("Documents verified successfully");
					remitAPIRespDTO.setStatus("S");
					remitAPIRespDTO.setReference(reference);
					remitAPIRespDTO.setEvent(event);
				}
				else if("verification.declined".equals(event))
				{
					remitAPIRespDTO.setMessage("failed");
					remitAPIRespDTO.setStatus("F");
					remitAPIRespDTO.setErrorCode("9012");
					remitAPIRespDTO.setReference(reference);
					remitAPIRespDTO.setEvent(event);
					remitAPIRespDTO.setDeclinedCodes(declinedCodes);
					remitAPIRespDTO.setDeclinedReasons(declinedReasons);
				}
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("shufti pro integration failed");
				remitAPIRespDTO.setStatus("F");
			}
		}

		return remitAPIRespDTO;
	}

	public ShuftiProResponseDTO shuftiProStatus(ShuftiProOffSiteRequestDTO requestDto) throws Throwable{

		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("reference", "reference", requestDto.getReference());
		//siteValidation.checkMandatoryTxtbox("callbackUrl", "callBackUrl", requestDto.getCallBackUrl());
		//siteValidation.checkMandatoryTxtbox("redirectUrl", "redirectUrl", requestDto.getRedirectUrl());
		//siteValidation.checkAlphaNumeric("netVerifyResponse", "netVerifyResponse", requestDto.getNetverifyResponse());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		ArrayList<String> userData = new ArrayList<>();
		userData.add(requestDto.getGroupId());
		userData.add(requestDto.getUserId());
		userData.add(requestDto.getReference());
		
		String status = "failed";
		
		HashMap<String, String> map = new HashMap<String, String>();
		
		Integrations integrations = new Integrations();
		try 
		{
			map = integrations.ShuftiProStatusIntegration(userData);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in ShuftiProStatusIntegration ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		String insertResult = "",reference = "",apiStatus = "",event = "",verificationUrl = "",declinedCodes = "",declinedReasons = "",error = "";
		
		Logger.log(" status response: : " + status, "API_Verifications.java", "Verifications", null, Logger.INFO,requestDto.getGroupId());

		//respMsg + "~"+reference + "~" +apiStatus + "~"+event+ "~"+verificationUrl + "~"+error+ "~"+declineCodes + "~"+declineReasons
		if(status.indexOf("~") > -1)
		{
			String temp[] = status.split("~");
			
			reference = status.split("~", -1)[1];
			apiStatus = status.split("~", -1)[2];
			event = status.split("~", -1)[3];
			verificationUrl = status.split("~", -1)[4];
			error = status.split("~", -1)[5];
			declinedCodes = status.split("~", -1)[6];
			declinedReasons = status.split("~", -1)[7];
			status = status.split("~", -1)[0];    
		}
		
		if(!"".equals(event) && !"".equals(reference))
		{
			String shuftiProStatus = "";
			String canadaPostApplicable = "N", branchKYCApplicable ="N";
			if("verification.accepted".equals(event))
			{
				shuftiProStatus = "SUCCESS";
			}
			else if("verification.declined".equals(event))
			{
				shuftiProStatus = "FAILED";
				canadaPostApplicable = "N"; //"Y";
				branchKYCApplicable = "Y";
			}
			else
			{
				shuftiProStatus = "PENDING";
			}
			
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList resData = new ArrayList<>();
			resData.add(requestDto.getGroupId());
			resData.add(reference);
			resData.add(shuftiProStatus);
			resData.add(branchKYCApplicable);
			resData.add(canadaPostApplicable);
			
			int updateResult = -1;
			try
			{
				updateResult = integContrl.updateShuftiProKYCDetails(resData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateShuftiProDataFromReferenceId tuData : " + resData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
		}

		if ("failed".equalsIgnoreCase(status)) 
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Error in shufti pro status");
			remitAPIRespDTO.setStatus("F");
		} 
		else 
		{
			if(!"".equals(event))
			{
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setReference(reference);
				remitAPIRespDTO.setEvent(event);
				remitAPIRespDTO.setVerificationUrl(verificationUrl);
				remitAPIRespDTO.setDeclinedCodes(declinedCodes);
				remitAPIRespDTO.setDeclinedReasons(declinedReasons);
				remitAPIRespDTO.setError(error);
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("shufti pro integration failed");
				remitAPIRespDTO.setStatus("F");
			}
		}

		return remitAPIRespDTO;
	}

	public UserDataListResponseDTO getAPICredentials(ApiDetailsRequestDTO requestDto) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.IntegrationsController intgCntrl = new com.api.remitGuru.web.controller.IntegrationsController();
		HashMap<String,String> propMap = new HashMap<String,String>();
		
		ArrayList<Map<String,String>> resList = new ArrayList<>();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("apiName", "apiName", requestDto.getApiName());
		siteValidation.checkSpaceValueEntered("apiName", "apiName", requestDto.getApiName());
		siteValidation.validateMessage("apiName", "apiName", requestDto.getApiName());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
	
		//****************** Verify Data in requestHandlerDataObject ******************
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		try
		{
			propMap = intgCntrl.getApiPropDetails(requestDto.getGroupId(), requestDto.getApiName());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getApiPropDetails()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		if(null != propMap && propMap.size() > 0)
		{
			for(Map.Entry<String,String> map : propMap.entrySet()) 
			{
				String val = new Base64Coder().encodeString(map.getValue());
				propMap.put(map.getKey(), val);
			}
			
			resList.add(propMap);
			
			remitAPIRespDTO.setResponseData(resList);
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setMessage("Success");
		}
		else
		{
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("No Records Found");
			remitAPIRespDTO.setStatus("F");
		}		
		return remitAPIRespDTO;
	}


	public ShuftiProResponseDTO shuftiProResponse(ShuftiProRequestDTO requestDto) throws Throwable{
		
		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("verifyType", "verifyType", requestDto.getVerifyType());
		siteValidation.checkSpaceValueEntered("verifyType", "verifyType", requestDto.getVerifyType());
		siteValidation.checkStringValue("verifyType", "verifyType", requestDto.getVerifyType());
		siteValidation.validateLength("verifyType", "verifyType", requestDto.getVerifyType(),1,3);
		
		siteValidation.checkMandatoryTxtbox("shuftiProRequest", "shuftiProRequest", requestDto.getShuftiProRequest());
		siteValidation.checkSpaceValueEntered("shuftiProRequest", "shuftiProRequest", requestDto.getShuftiProRequest());
		siteValidation.validateBase64Format("shuftiProRequest", "shuftiProRequest", requestDto.getShuftiProRequest());

		siteValidation.checkMandatoryTxtbox("shuftiProResponse", "shuftiProResponse", requestDto.getShuftiProResponse());
		siteValidation.checkSpaceValueEntered("shuftiProResponse", "shuftiProResponse", requestDto.getShuftiProResponse());
		siteValidation.validateBase64Format("shuftiProResponse", "shuftiProResponse", requestDto.getShuftiProResponse());

		if(!"".equals(requestDto.getDocType1()) && null != requestDto.getDocType1())
		{
			siteValidation.checkSpaceValueEntered("docType1", "docType1", requestDto.getDocType1());
			siteValidation.checkStringValue("docType1", "docType1", requestDto.getDocType1());
		}
		
		if(!"".equals(requestDto.getDocCountryCode1()) && null != requestDto.getDocCountryCode1())
		{
			siteValidation.checkSpaceValueEntered("docCountryCode1", "docCountryCode1", requestDto.getDocCountryCode1());
			siteValidation.checkStringValue("docCountryCode1", "docCountryCode1", requestDto.getDocCountryCode1());
			siteValidation.validateLength("docCountryCode1", "docCountryCode1", requestDto.getDocCountryCode1(), 2, 2);
		}
		
		if(!"".equals(requestDto.getDocProvince1()) && null != requestDto.getDocProvince1())
		{
			siteValidation.checkSpaceValueEntered("docProvince1", "docProvince1", requestDto.getDocProvince1());
			siteValidation.validateCityState("docProvince1", "docProvince1", requestDto.getDocProvince1());
			siteValidation.validateLength("docProvince1", "docProvince1", requestDto.getDocProvince1(), 2, 60);
		}
		
		if(!"".equals(requestDto.getDocType2()) && null != requestDto.getDocType2())
		{
			siteValidation.checkSpaceValueEntered("docType2", "docType2", requestDto.getDocType2());
			siteValidation.checkStringValue("docType2", "docType2", requestDto.getDocType2());
		}
		
		if(!"".equals(requestDto.getDocCountryCode2()) && null != requestDto.getDocCountryCode2())
		{
			siteValidation.checkSpaceValueEntered("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
			siteValidation.checkStringValue("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2());
			siteValidation.validateLength("docCountryCode2", "docCountryCode2", requestDto.getDocCountryCode2(), 2, 2);
		}
		
		if(!"".equals(requestDto.getDocProvince2()) && null != requestDto.getDocProvince2())
		{
			siteValidation.checkSpaceValueEntered("docProvince2", "docProvince2", requestDto.getDocProvince2());
			siteValidation.validateCityState("docProvince2", "docProvince2", requestDto.getDocProvince2());
			siteValidation.validateLength("docProvince2", "docProvince2", requestDto.getDocProvince2(), 2, 60);
		}
		
		if(!"".equals(requestDto.getDocType3()) && null != requestDto.getDocType3())
		{
			siteValidation.checkSpaceValueEntered("docType3", "docType3", requestDto.getDocType3());
			siteValidation.checkStringValue("docType3", "docType3", requestDto.getDocType3());
		}
		
		if(!"".equals(requestDto.getDocCountryCode3()) && null != requestDto.getDocCountryCode3())
		{
			siteValidation.checkSpaceValueEntered("docCountryCode3", "docCountryCode3", requestDto.getDocCountryCode3());
			siteValidation.checkStringValue("docCountryCode3", "docCountryCode3", requestDto.getDocCountryCode3());
			siteValidation.validateLength("docCountryCode3", "docCountryCode3", requestDto.getDocCountryCode3(), 2, 2);
		}
		
		if(!"".equals(requestDto.getDocProvince3()) && null != requestDto.getDocProvince3())
		{
			siteValidation.checkSpaceValueEntered("docProvince3", "docProvince3", requestDto.getDocProvince3());
			siteValidation.validateCityState("docProvince3", "docProvince3", requestDto.getDocProvince3());
			siteValidation.validateLength("docProvince3", "docProvince3", requestDto.getDocProvince3(), 2, 60);
		}
		
		if(!"".equals(requestDto.getDocType4()) && null != requestDto.getDocType4())
		{
			siteValidation.checkSpaceValueEntered("docType4", "docType4", requestDto.getDocType4());
			siteValidation.checkStringValue("docType4", "docType4", requestDto.getDocType4());
		}
		
		if(!"".equals(requestDto.getDocCountryCode4()) && null != requestDto.getDocCountryCode4())
		{
			siteValidation.checkSpaceValueEntered("docCountryCode4", "docCountryCode4", requestDto.getDocCountryCode4());
			siteValidation.checkStringValue("docCountryCode4", "docCountryCode4", requestDto.getDocCountryCode4());
			siteValidation.validateLength("docCountryCode4", "docCountryCode4", requestDto.getDocCountryCode4(), 2, 2);
		}
		
		if(!"".equals(requestDto.getDocProvince4()) && null != requestDto.getDocProvince4())
		{
			siteValidation.checkSpaceValueEntered("docProvince4", "docProvince4", requestDto.getDocProvince4());
			siteValidation.validateCityState("docProvince4", "docProvince4", requestDto.getDocProvince4());
			siteValidation.validateLength("docProvince4", "docProvince4", requestDto.getDocProvince4(), 2, 60);
		}
		
		if(!"".equals(requestDto.getDocType5()) && null != requestDto.getDocType5())
		{
			siteValidation.checkSpaceValueEntered("docType5", "docType5", requestDto.getDocType5());
			siteValidation.checkStringValue("docType5", "docType5", requestDto.getDocType5());
		}
		
		if(!"".equals(requestDto.getDocCountryCode5()) && null != requestDto.getDocCountryCode5())
		{
			siteValidation.checkSpaceValueEntered("docCountryCode5", "docCountryCode5", requestDto.getDocCountryCode5());
			siteValidation.checkStringValue("docCountryCode5", "docCountryCode5", requestDto.getDocCountryCode5());
			siteValidation.validateLength("docCountryCode5", "docCountryCode5", requestDto.getDocCountryCode5(), 2, 2);
		}
		
		if(!"".equals(requestDto.getDocProvince5()) && null != requestDto.getDocProvince5())
		{
			siteValidation.checkSpaceValueEntered("docProvince5", "docProvince5", requestDto.getDocProvince5());
			siteValidation.validateCityState("docProvince5", "docProvince5", requestDto.getDocProvince5());
			siteValidation.validateLength("docProvince5", "docProvince5", requestDto.getDocProvince5(), 2, 60);
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		requestDto.setShuftiProRequest(base64.decodeString(requestDto.getShuftiProRequest()));
		requestDto.setShuftiProResponse(base64.decodeString(requestDto.getShuftiProResponse()));
		
		ArrayList<String> regData =new ArrayList<String>();
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		JSONObject jsonObject = new JSONObject(requestDto.getShuftiProResponse());

		Logger.log("webserviceResponse: "+requestDto.getShuftiProResponse()+"\n jsonObject : "+jsonObject.toString(), "API_Verifications.java", "Verifications",null, Logger.INFO, requestDto.getGroupId());	

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(requestDto.getShuftiProResponse());
		Map<String,String> respMap = trjsonp.readJSONRequestData(reqData);	
		
		IntegrationsController integContrl = new IntegrationsController();
		
		String event = "",error = "",declineCodes = "",declineReasons = "",reference = "",verificationURl = "",email = "",country = "";
		if(null != respMap && respMap.size() > 0)
		{
			if("ON".equals(requestDto.getVerifyType()))
			{
				verificationURl = respMap.get("verification_url") == null ? ""  : respMap.get("verification_url");
			}
			
			reference = respMap.get("reference") == null ? ""  : respMap.get("reference");
			event = respMap.get("event") == null ? ""  : respMap.get("event");
			error = respMap.get("error") == null ? ""  : respMap.get("error");
			declineCodes = respMap.get("declined_codes") == null ? ""  : respMap.get("declined_codes");
			declineReasons = respMap.get("declined_reason") == null ? ""  : respMap.get("declined_reason");
			email = respMap.get("email") == null ? ""  : respMap.get("email");
			country = respMap.get("country") == null ? ""  : respMap.get("country");
			
			if(reference != null && !reference.equals(""))
			{			
				ArrayList shuftiProData = new ArrayList<>();				
				
				shuftiProData.add(requestDto.getGroupId());
				shuftiProData.add(requestDto.getUserId());
				shuftiProData.add(reference);
				shuftiProData.add(requestDto.getVerifyType());
				shuftiProData.add(email);
				shuftiProData.add(country);
				shuftiProData.add(requestDto.getShuftiProRequest());
				shuftiProData.add(requestDto.getShuftiProResponse());
				shuftiProData.add(event);
				shuftiProData.add(verificationURl); //verification url
				shuftiProData.add(error);
				shuftiProData.add(declineCodes);
				shuftiProData.add(declineReasons);
				shuftiProData.add("S");
				shuftiProData.add("Y");
				shuftiProData.add(requestDto.getUserId());//createdBy
				shuftiProData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId
				shuftiProData.add(requestDto.getDocType1());//17 
				shuftiProData.add(requestDto.getDocCountryCode1());//18 
				shuftiProData.add(requestDto.getDocProvince1());//19 
				shuftiProData.add(requestDto.getDocType2());//20 
				shuftiProData.add(requestDto.getDocCountryCode2());//21 
				shuftiProData.add(requestDto.getDocProvince2());//22 
				shuftiProData.add(requestDto.getDocType3());//23 
				shuftiProData.add(requestDto.getDocCountryCode3());//24 
				shuftiProData.add(requestDto.getDocProvince3());//25 
				shuftiProData.add(requestDto.getDocType4());//26 
				shuftiProData.add(requestDto.getDocCountryCode4());//27 
				shuftiProData.add(requestDto.getDocProvince4());//28 
				shuftiProData.add(requestDto.getDocType5());//29 
				shuftiProData.add(requestDto.getDocCountryCode5());//30 
				shuftiProData.add(requestDto.getDocProvince5());//31 
				
				int updateResult = 1;
				try
				{
					//updateResult = integContrl.insertOrUpdateShuftiProData(shuftiProData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling insertOrUpdateShuftiProData tuData : " + shuftiProData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				String canadaPostApplicable = "N", branchKYCApplicable ="N";
				if("OFF".equals(requestDto.getVerifyType()))
				{
					String shuftiProStatus = "";
					if("verification.accepted".equals(event))
					{
						shuftiProStatus = "SUCCESS";
					}
					else if("verification.declined".equals(event))
					{
						shuftiProStatus = "FAIL";
						canadaPostApplicable = "N"; //"Y";
						branchKYCApplicable ="Y";
					}
					else
					{
						shuftiProStatus = "PENDING";
					}
					
					ArrayList resData = new ArrayList<>();
					resData.add(requestDto.getGroupId());
					resData.add(reference);
					resData.add(shuftiProStatus);					
					resData.add(branchKYCApplicable);
					resData.add(canadaPostApplicable);
					
					updateResult = 1;
					try
					{
						//updateResult = integContrl.updateShuftiProKYCDetails(resData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateShuftiProKYCDetails tuData : " + resData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				
				if(updateResult != -1)
				{
					remitAPIRespDTO.setMessage("Response Added Successfully");
					remitAPIRespDTO.setStatus("S");
					remitAPIRespDTO.setReference(reference);
					remitAPIRespDTO.setEvent(event);
					//remitAPIRespDTO.setNoofAttempts("" + updateResult);
				}
				else
				{
					remitAPIRespDTO.setErrorCode("9012");
					remitAPIRespDTO.setErrorMessage("Error in storing shuftiPro Data");
					remitAPIRespDTO.setStatus("F");
				}
			}			
			else
			{
				remitAPIRespDTO.setErrorCode("9013");
				remitAPIRespDTO.setErrorMessage("Missing parameter in shuftiPro response data");
				remitAPIRespDTO.setStatus("F");
			}	
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9013");
			remitAPIRespDTO.setErrorMessage("Missing parameter in shuftiPro response data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}

	public RemitAPIResponseDTO updateShuftiProBasicResponse(ShuftiProRequestDTO requestDto) throws Throwable{
		
		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("shuftiProBasicResponse", "shuftiProBasicResponse", requestDto.getShuftiProBasicResponse());
		siteValidation.checkSpaceValueEntered("shuftiProBasicResponse", "shuftiProBasicResponse", requestDto.getShuftiProBasicResponse());
		siteValidation.validateBase64Format("shuftiProBasicResponse", "shuftiProBasicResponse", requestDto.getShuftiProBasicResponse());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		 
		requestDto.setShuftiProBasicResponse(base64.decodeString(requestDto.getShuftiProBasicResponse()));
		 
		ArrayList<String> regData =new ArrayList<String>();
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		JSONObject jsonObject = new JSONObject(requestDto.getShuftiProBasicResponse());

		Logger.log("shuftipro basic Response : "+requestDto.getShuftiProBasicResponse()+"\n jsonObject : "+jsonObject.toString(), "API_Verifications.java", "Verifications",null, Logger.INFO, requestDto.getGroupId());	

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(requestDto.getShuftiProBasicResponse());
		Map<String,String> respMap = trjsonp.readJSONRequestData(reqData);	
		
		IntegrationsController integContrl = new IntegrationsController();
		
		String event = "",error = "",declineCodes = "",declineReasons = "",reference = "";
		if(null != respMap && respMap.size() > 0)
		{
			reference = respMap.get("reference") == null ? ""  : respMap.get("reference");
			event = respMap.get("event") == null ? ""  : respMap.get("event");
			error = respMap.get("error") == null ? ""  : respMap.get("error");
			declineCodes = respMap.get("declined_codes") == null ? ""  : respMap.get("declined_codes");
			declineReasons = respMap.get("declined_reason") == null ? ""  : respMap.get("declined_reason");
			
			ArrayList<String> resData = new ArrayList<String>();
			
			resData.add(requestDto.getGroupId());
			resData.add(reference);
			resData.add("");//calbackResponse
			resData.add(""); //api response
			resData.add(event);
			resData.add("");//verification url
			resData.add(error);
			resData.add(declineCodes);
			resData.add(declineReasons);
			resData.add(""); //status response
			resData.add(requestDto.getShuftiProBasicResponse()); //basic response
			resData.add(""); //fail reason
			resData.add("S");
			resData.add("Y");
			resData.add(requestDto.getUserId());
			resData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId
			
			int updateResult = -1;
			try
			{
				updateResult = integContrl.updateShuftiProDataFromReferenceId(resData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateShuftiProDataFromReferenceId resData : " + resData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			String shuftiProStatus = "";
			
			String canadaPostApplicable = "N", branchKYCApplicable ="N";
			
			if("verification.accepted".equals(event))
			{
				shuftiProStatus = "SUCCESS";
			}
			else if("verification.declined".equals(event))
			{
				shuftiProStatus = "FAIL";
				canadaPostApplicable = "N"; //"Y";
				branchKYCApplicable = "Y";
			}
			else
			{
				shuftiProStatus = "PENDING";
			}
			
			resData = new ArrayList<>();
			resData.add(requestDto.getGroupId());
			resData.add(reference);
			resData.add(shuftiProStatus);
			resData.add(branchKYCApplicable);
			resData.add(canadaPostApplicable);
			
			updateResult = -1;
			try
			{
				updateResult = integContrl.updateShuftiProKYCDetails(resData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateShuftiProKYCDetails tuData : " + resData, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(updateResult != -1)
			{
				remitAPIRespDTO.setMessage("Basic response updated successfully");
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setReference(reference);
				remitAPIRespDTO.setEvent(event);
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("Error in updating Shufti Pro basic response Data");
				remitAPIRespDTO.setStatus("F");
			}
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Error in Parsing basic response Data");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}
	
	
	public UserRiskCalcResponseDTO userRiskCalculate(RemitAPIRequestDTO remitAPIReqDto) throws Throwable{

		UserRiskCalcResponseDTO userriskCalcRespDTO = new UserRiskCalcResponseDTO();		
		RGUserController usrCntrl = new RGUserController();
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<String[]> resultQue = new ArrayList<String[]>();
		ArrayList<Map<String,Object>> riskQuestionList = new ArrayList<>();
		
		userriskCalcRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		userriskCalcRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		userriskCalcRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		userriskCalcRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", remitAPIReqDto.getUserId());
			
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		try
		{
			result  = usrCntrl.getUserRiskCalculationData(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}
		
		try
		{
			resultQue  = grpCustRiskLimitCtrl.getRiskQuestionair(remitAPIReqDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}
		
		String professionScore = "", industryScore = "", pepScore = "", riskRating = "", riskQuestionairApplicable = "N",occupationScore = "";
		int score = 0;

		if(result != null && result.size() > 0)
		{	
			String [] temp	= (String [])result.get(0);
			
			professionScore = temp[2] == null ? "0" : temp[2];
			industryScore	= temp[5] == null ? "0" : temp[5];
			pepScore		= temp[8] == null ? "0" : temp[8];
			occupationScore	= temp[11] == null ? "0" : temp[11];
			
			boolean showQuestions = false; 
			
			if("IUK".equals(remitAPIReqDto.getGroupId()))
			{
				score = 1 * (Integer.parseInt("" + occupationScore) * Integer.parseInt("" + professionScore));
				
				if(score < 3)
					riskRating = "Low";	
				else if(score >= 3 && score < 6)
					riskRating = "Medium";	
				else if(score >= 6)
					riskRating = "High";
				
				if(score >= 6)
				{
					showQuestions = true;
				}
			}
			else
			{
				score = (Integer.parseInt("" + industryScore) * Integer.parseInt("" + professionScore)) + Integer.parseInt("" + pepScore);
				
				if(score < 3)
					riskRating = "Low-Med";	
				else if(score >= 3 && score < 6)
					riskRating = "HL1";	
				else if(score >= 6 && score < 9)
					riskRating = "HL2";
				else if(score >= 9)
					riskRating = "HL3";	
				
				if(score > 2)
				{
					showQuestions = true;
				}
			}
			
			userriskCalcRespDTO.setRiskRating(riskRating);
			userriskCalcRespDTO.setRiskScore(""+score);
			
			if(showQuestions)
			{
				riskQuestionairApplicable = "Y";
				
				if(resultQue != null && resultQue.size() > 0)
				{			
					String prevQue = "";
					ArrayList<Map<String,String>> options = new ArrayList<>();
					Map<String, Object> riskQueMap = new HashMap<String, Object>();
					
					for(int i=0;i<resultQue.size();i++)
					{
						String [] tempQue	= (String [])resultQue.get(i);						
						
						if(!tempQue[0].equals(prevQue))
						{
							riskQueMap.put("riskQuestionId", tempQue[0]);
							riskQueMap.put("riskQuestion", tempQue[1]);
							riskQueMap.put("optionType", tempQue[2]);						
							
							prevQue = tempQue[0];
						}
						
						Map<String, String> option = new HashMap<>();
						
						option.put("riskQueOptionId", tempQue[4]);			
						option.put("riskQueOption", tempQue[5]);		
						
						options.add(option);	
						
						if(i+1 < resultQue.size())
						{
							if(!(((String [])resultQue.get(i+1))[0]).equals(prevQue))
							{
								riskQuestionList.add(riskQueMap);
								riskQueMap.put("optionData", options);
								
								riskQueMap = new HashMap<String, Object>();
								options = new ArrayList<>();
							}
						}
					}
					
					riskQueMap.put("optionData", options);
					riskQuestionList.add(riskQueMap);
					
					userriskCalcRespDTO.setHasNext("0");
					userriskCalcRespDTO.setQuestionData(riskQuestionList);
				}
			}			
			
			int riskQuestionair = -1;
			ArrayList<String> userRiskQueFlag = new ArrayList<String>();

			userRiskQueFlag.add(remitAPIReqDto.getGroupId());//0 strGroupId
			userRiskQueFlag.add(remitAPIReqDto.getUserId());//1 userId
			userRiskQueFlag.add(riskQuestionairApplicable);//2 userId			
			userRiskQueFlag.add(""+score);//3 userId			
			userRiskQueFlag.add(riskRating);//4 userId			
			
			try
			{
				riskQuestionair = grpCustRiskLimitCtrl.updateUserRiskQuestionair(userRiskQueFlag);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling updateUserRiskQuestionair()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}
			
			if("IUK".equals(remitAPIReqDto.getGroupId()) && !showQuestions)
			{
				int riskDecisionResult = -1;
				ArrayList<String> userRiskQueF = new ArrayList<String>();
	
				//approve 
				userRiskQueF.add(remitAPIReqDto.getGroupId());//0 strGroupId
				userRiskQueF.add(remitAPIReqDto.getUserId());//1 userId
				userRiskQueF.add("A");//2 riskdecision		
				userRiskQueF.add("A");//3 riskRecordStatus		
				
				try
				{
					riskDecisionResult = grpCustRiskLimitCtrl.updateUserRiskDecision(userRiskQueF);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling updateUserRiskDecision()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
				}
				
				Logger.log("updateUserRiskDecision riskDecisionResult: "+riskDecisionResult, "API_Verifications.java", "Verifications", null, Logger.INFO, remitAPIReqDto.getGroupId());

			}
			
			userriskCalcRespDTO.setStatus("S");
			userriskCalcRespDTO.setMessage("Success");
		}
		else
		{
			userriskCalcRespDTO.setErrorCode("4089");
			userriskCalcRespDTO.setErrorMessage("Error Getting Sender Details");
			userriskCalcRespDTO.setStatus("F");
		}	
		
		return userriskCalcRespDTO;
	}
	
	
	public RemitAPIResponseDTO userRiskQuestionnaire(UserRiskQuestainaireRequestDTO usrRiskQueAPIReqDto) throws Throwable {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		RGUserController usrCntrl = new RGUserController();
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<String[]> resultQue = new ArrayList<String[]>();
		ArrayList<Map<String,Object>> riskQuestionList = new ArrayList<>();
		
		remitAPIRespDTO.setRequestId(usrRiskQueAPIReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(usrRiskQueAPIReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(usrRiskQueAPIReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(usrRiskQueAPIReqDto.getRemitRequestId());	
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(usrRiskQueAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(usrRiskQueAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(usrRiskQueAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(usrRiskQueAPIReqDto.getRemitRequestId());		
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", usrRiskQueAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", usrRiskQueAPIReqDto.getUserId());
			
		UserRiskQuestions[] queValidateData = usrRiskQueAPIReqDto.getQuestionData();
		
		for(UserRiskQuestions q : queValidateData) 
		{
			siteValidation.checkMandatoryTxtbox("riskQuestionId", "riskQuestionId", q.getRiskQuestionId());
			siteValidation.checkSpaceValueEntered("riskQuestionId", "riskQuestionId", q.getRiskQuestionId());
			siteValidation.checkNumberValue("riskQuestionId", "riskQuestionId", q.getRiskQuestionId());
			
			siteValidation.checkMandatoryTxtbox("riskQuestion", "riskQuestion", q.getRiskQuestion());
			siteValidation.checkSpaceValueEntered("riskQuestion", "riskQuestion", q.getRiskQuestion());
			siteValidation.validateMessage("riskQuestion", "riskQuestion", q.getRiskQuestion());
			
			siteValidation.checkMandatoryTxtbox("optionType", "optionType", q.getOptionType());
			siteValidation.checkSpaceValueEntered("optionType", "optionType", q.getOptionType());
			siteValidation.checkStringValue("optionType", "optionType", q.getOptionType());
			siteValidation.validateLength("optionType", "optionType", q.getOptionType(),2,2);
			
			for(UserRiskAnswer a : q.getAnswerData()) 
			{
				
				siteValidation.checkMandatoryTxtbox("riskQueOptionId", "riskQueOptionId", a.getRiskQueOptionId());
				siteValidation.checkSpaceValueEntered("riskQueOptionId", "riskQueOptionId", a.getRiskQueOptionId());
				siteValidation.checkNumberValue("riskQueOptionId", "riskQueOptionId", a.getRiskQueOptionId());
				
				siteValidation.checkMandatoryTxtbox("riskQueOption", "riskQueOption", a.getRiskQueOption());
				siteValidation.checkSpaceValueEntered("riskQueOption", "riskQueOption", a.getRiskQueOption());
			}
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(usrRiskQueAPIReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,usrRiskQueAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+usrRiskQueAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		String loginid = "";
		
		try
		{
			loginid = usrCntrl.getLoginId(usrRiskQueAPIReqDto.getGroupId(), usrRiskQueAPIReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in Account addSenderAccount getLoginId()  ", "API_Verification.java","Verifications", t, Logger.CRITICAL, usrRiskQueAPIReqDto.getGroupId());
		}
		
		if(!"".equals(loginid))
		{
			ArrayList<String> userRiskQueList = new ArrayList<String>();
	
			userRiskQueList.add(usrRiskQueAPIReqDto.getGroupId());//0 strGroupId
			userRiskQueList.add(usrRiskQueAPIReqDto.getUserId());//1 userId
		
			
			UserRiskQuestions[] questionData = usrRiskQueAPIReqDto.getQuestionData();
			
			for(UserRiskQuestions q : questionData) {
				
				//Logger.log( "Question :   " + q.getRiskQuestion()  + "\n  ID: " + q.getRiskQuestionId() + "\n type : " + q.getOptionType(), "API_Verifications.java","Verifications", null , Logger.CRITICAL, usrRiskQueAPIReqDto.getGroupId());
				
				userRiskQueList.add(q.getRiskQuestionId());//Question id
				userRiskQueList.add(q.getRiskQuestion());//Question
				userRiskQueList.add(q.getOptionType());//Question Type
				
				String answerIds = "";
				String answers = "";
				
				for(UserRiskAnswer a : q.getAnswerData()) {
					
					UserRiskAnswer[] answerData = q.getAnswerData();		
					
					answerIds = answerIds + "|"+ a.getRiskQueOptionId();
					answers = answers + "|" + a.getRiskQueOption();	
					
					//Logger.log( "answer :   " + a.getRiskQueOption()  + "\n  ID: " + a.getRiskQueOptionId(), "API_Verifications.java","Verifications", null, Logger.CRITICAL, usrRiskQueAPIReqDto.getGroupId());
	
				}
				
				if(!"".equals(answerIds))
					answerIds 	= answerIds.substring(1, answerIds.length());
				
				if(!"".equals(answers))
					answers 	= answers.substring(1, answers.length());
				
				userRiskQueList.add(answerIds);//answer ids
				userRiskQueList.add(answers);//answers
			}
			
			int riskAnswerId = -1;
			
			try
			{
				riskAnswerId = grpCustRiskLimitCtrl.insertUserRiskQueData(userRiskQueList);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling Verifications()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, usrRiskQueAPIReqDto.getGroupId());
			}
			
			if("IUK".equals(usrRiskQueAPIReqDto.getGroupId()))
			{
				int riskDecisionResult = -1;
				ArrayList<String> userRiskQueFlag = new ArrayList<String>();
	
				userRiskQueFlag.add(usrRiskQueAPIReqDto.getGroupId());//0 strGroupId
				userRiskQueFlag.add(usrRiskQueAPIReqDto.getUserId());//1 userId
				userRiskQueFlag.add("U");//2 riskdecision		
				userRiskQueFlag.add("U");//3 riskRecordStatus		
				
				try
				{
					riskDecisionResult = grpCustRiskLimitCtrl.updateUserRiskDecision(userRiskQueFlag);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling updateUserRiskDecision()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, usrRiskQueAPIReqDto.getGroupId());
				}
				
				Logger.log("updateUserRiskDecision riskDecisionResult: "+riskDecisionResult, "API_Verifications.java", "Verifications", null, Logger.INFO, usrRiskQueAPIReqDto.getGroupId());

			}
			
			if(riskAnswerId != -1)
			{
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage("Error in storing risk Data");
				remitAPIRespDTO.setStatus("F");
			}
	    }
		else
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("User Not Exists");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}

	public UserDocUploadResponseDTO userDocUplaod(UserDocUploadDTO requestDto) throws Throwable{

		UserDocUploadResponseDTO remitAPIRespDTO = new UserDocUploadResponseDTO();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		UserDocUploadResponseDTO siteValidationRespDTO = new UserDocUploadResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("docType", "docType", requestDto.getDocType());
		siteValidation.checkSpaceValueEntered("docType", "docType", requestDto.getDocType());
		if ("HDFC".equals(requestDto.getGroupId())) {
			siteValidation.validateLength("docType", "docType", requestDto.getDocType(), 1, 10);
			siteValidation.checkAplhaOrNumeric("docType", "docType", requestDto.getDocType());			
		} else {
			siteValidation.validateMessage("docType", "docType", requestDto.getDocType());
		}
		
		siteValidation.checkMandatoryTxtbox("docName", "docName", requestDto.getDocName());
		siteValidation.checkSpaceValueEntered("docName", "docName", requestDto.getDocName());
		siteValidation.validateLength("docName", "docName", requestDto.getDocName(),1,100);
		
		siteValidation.checkMandatoryTxtbox("docExtension", "docExtension", requestDto.getDocExtension());
		siteValidation.checkSpaceValueEntered("docExtension", "docExtension", requestDto.getDocExtension());
		siteValidation.validateNickName("docExtension", "docExtension", requestDto.getDocExtension());
		
		if("AU".equals(requestDto.getGroupId()) || "OEQ".equals(requestDto.getGroupId()))
		{
			if(!("pdf".equalsIgnoreCase(requestDto.getDocExtension()) || "img".equalsIgnoreCase(requestDto.getDocExtension()) || "png".equalsIgnoreCase(requestDto.getDocExtension()) || "jpeg".equalsIgnoreCase(requestDto.getDocExtension()) || "eml".equalsIgnoreCase(requestDto.getDocExtension()) || "msg".equalsIgnoreCase(requestDto.getDocExtension()) || "xls".equalsIgnoreCase(requestDto.getDocExtension()) || "xlsx".equalsIgnoreCase(requestDto.getDocExtension()) || "zip".equalsIgnoreCase(requestDto.getDocExtension()) || "txt".equalsIgnoreCase(requestDto.getDocExtension()) || "html".equalsIgnoreCase(requestDto.getDocExtension()) || "doc".equalsIgnoreCase(requestDto.getDocExtension()) || "docx".equalsIgnoreCase(requestDto.getDocExtension()) || "jpg".equalsIgnoreCase(requestDto.getDocExtension())))
			{
				siteValidation.addErrorMessage("DocExtension", "Only pdf,img,png,jpg,jpeg,jpg,eml,msg,xls,xlsx,zip,html,doc,docx,txt extension allowed", "context", "DocExtension", requestDto.getDocExtension());
			}
		}
		else if ("DE".equals(requestDto.getGroupId()))
		{
			if(!"json".equalsIgnoreCase(requestDto.getDocExtension()))
			{
				siteValidation.addErrorMessage("DocExtension", "Only json extension allowed", "context", "DocExtension", requestDto.getDocExtension());
			}
		}
		else
		{
			if(!("pdf".equalsIgnoreCase(requestDto.getDocExtension()) || "img".equalsIgnoreCase(requestDto.getDocExtension()) || "png".equalsIgnoreCase(requestDto.getDocExtension()) || "jpeg".equalsIgnoreCase(requestDto.getDocExtension()) || "jpg".equalsIgnoreCase(requestDto.getDocExtension()) || "eml".equalsIgnoreCase(requestDto.getDocExtension())  || "msg".equalsIgnoreCase(requestDto.getDocExtension()) || (("IFR".equals(requestDto.getGroupId()) || "RRR".equals(requestDto.getGroupId()) || "C2R".equals(requestDto.getGroupId())) && "jpg".equalsIgnoreCase(requestDto.getDocExtension())) ||("ALN".equals(requestDto.getGroupId()) && "jpg".equalsIgnoreCase(requestDto.getDocExtension())) ))
			{
				siteValidation.addErrorMessage("DocExtension", "Only pdf,img,jpeg,jpg,png extension allowed", "context", "DocExtension", requestDto.getDocExtension());
			}
		}
		
		//siteValidation.checkMandatoryTxtbox("docSize", "docSize", requestDto.getDocSize());
		
		siteValidation.checkMandatoryTxtbox("document", "document", requestDto.getDocument());
		siteValidation.checkSpaceValueEntered("document", "document", requestDto.getDocument());
		
		if(requestDto.getGroupId()!=null && "ALN".equals(requestDto.getGroupId()))
		{
			if(requestDto.getDocType()!=null && !"RCP".equals(requestDto.getDocType()))
			{
				siteValidation.checkMandatoryTxtbox("docIssueDate", "docIssueDate", requestDto.getDocIssueDate());
				siteValidation.checkMandatoryTxtbox("docExpiryDate", "docExpiryDate", requestDto.getDocExpiryDate());
				siteValidation.checkMandatoryTxtbox("docIdOrigin", "docIdOrigin", requestDto.getDocIdOrigin());
				siteValidation.checkMandatoryTxtbox("docIdNumber", "docIdNumber", requestDto.getDocIdNumber());
			}
		}
		if("IUK".equals(requestDto.getGroupId()) && "KYCDOCUPLOAD".equals(requestDto.getRequestType()))
		{
			siteValidation.checkMandatoryTxtbox("uploadCount", "uploadCount", requestDto.getUploadCount());
			siteValidation.checkSpaceValueEntered("uploadCount", "uploadCount", requestDto.getUploadCount());
		}
		
		if("IUS".equals(requestDto.getGroupId()))
		{
			siteValidation.checkMandatoryTxtbox("userRefIdInfo", "userRefIdInfo", requestDto.getUserRefIdInfo());
			siteValidation.checkSpaceValueEntered("userRefIdInfo", "userRefIdInfo", requestDto.getUserRefIdInfo());
		}
		if(null != requestDto.getTxnRefNo() && !("").equals(requestDto.getTxnRefNo()))
		{
			siteValidation.checkMandatoryTxtbox("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());
			siteValidation.checkTxnRefNo("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());
		}

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		if("UI".equals(requestDto.getDocType()) && "DE".equals(requestDto.getGroupId()))
		{
			Logger.log("Doc Type UI : ", "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
			
			try
			{
				String mimeType = "",document = "";
				if(requestDto.getDocument().indexOf("base64") > -1)
				{
					 mimeType = requestDto.getDocument().substring(0,requestDto.getDocument().indexOf(","));
		    	
					 document = requestDto.getDocument().substring(requestDto.getDocument().indexOf(",")+1, requestDto.getDocument().length());
				}
				else
				{
					document  = requestDto.getDocument();
				}
				
				byte[] decodedBytes = Base64.getDecoder().decode(document.trim().getBytes(StandardCharsets.UTF_8));
				try(OutputStream fileWriter = new FileOutputStream(
						Constants.warPath + "secure/ui/"+requestDto.getDocName().trim())){				
					//Auto-Closable
					fileWriter.write(decodedBytes);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDocumentData storing data for UI : ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setDocName(requestDto.getDocName());			
				remitAPIRespDTO.setSrduId("-1");
				return remitAPIRespDTO;
			}
			
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setDocName(requestDto.getDocName());			
			remitAPIRespDTO.setSrduId("1");
			return remitAPIRespDTO;
		}
			
		String rgtn = "";
		if(null != requestDto.getTxnRefNo() && !("").equals(requestDto.getTxnRefNo()))
		{
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			ArrayList<String[]> rgtnData = new ArrayList<String[]>();
			ArrayList rgtnDtl = new ArrayList();
			rgtnDtl.add(requestDto.getGroupId());
			rgtnDtl.add(requestDto.getUserId());
			rgtnDtl.add(requestDto.getTxnRefNo());	
			
			try
			{
				rgtnData = txnQueryCntrl.getRGTNfromUserId(rgtnDtl);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: TRANSACTIONLIST Could Not Get Records By getRGTN() for rgtn : " + requestDto.getTxnRefNo(), "API_Transactions.java", "Transactions", t, Logger.CRITICAL,requestDto.getGroupId());
			}

			if(rgtnData != null && rgtnData.size() > 0)
			{
				String [] temp	= (String []) rgtnData.get(0);
				rgtn = temp[0];
			}
			else 
			{
				remitAPIRespDTO.setErrorCode("4003");
				remitAPIRespDTO.setErrorMessage("Transaction reference number not found");
				remitAPIRespDTO.setStatus("F");
				return remitAPIRespDTO;
			}
		} 
		
		if("ALN".equals(requestDto.getGroupId())){
			
			try {
				ArrayList getAgencyId = new ArrayList<>();
				RGUserController usrCntrl = new RGUserController();
				
				getAgencyId = usrCntrl.getAgentIdForLogin(requestDto.getGroupId(), requestDto.getUserId(),requestDto.getAgencyId());
				String agencyId ="";

				if(getAgencyId !=null && getAgencyId.size() > 0){
					 agencyId = ((String[]) getAgencyId.get(0))[0];
				}
				
				String custAgencyTagging = EnvProperties.getPropertyValue("CUSTOMER_AGENCY_TAGGING") == null ? "" : EnvProperties.getPropertyValue("CUSTOMER_AGENCY_TAGGING");
				Logger.log("5668 in user-doc-upload agencyId:" + agencyId +"\n userId :" + requestDto.getUserId()
				+"custAgencyTagging :"+custAgencyTagging, "API_User.java", "UserEP", null, Logger.INFO, requestDto.getGroupId());
				
				if("Yes".equals(custAgencyTagging) && !requestDto.getAgencyId().equals(agencyId)){
					remitAPIRespDTO.setStatus("F");
					remitAPIRespDTO.setErrorCode("208");
					remitAPIRespDTO.setErrorMessage("You Are Not Authorized To Perform This Action, Please Contact Alfanow Support");
					return remitAPIRespDTO;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getAgentIdForLogin :" + requestDto.getAgentId(),"API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
		}
		
    	String mimeType = "",document = "";
		if(requestDto.getDocument().indexOf("base64") > -1)
		{
			 mimeType = requestDto.getDocument().substring(0,requestDto.getDocument().indexOf(","));
    	
			 document = requestDto.getDocument().substring(requestDto.getDocument().indexOf(",")+1, requestDto.getDocument().length());
		}
		else
		{
			document  = requestDto.getDocument();
		}
		
    	 byte[] fileData = org.apache.commons.codec.binary.Base64.decodeBase64(document.trim());
 
		if(null == fileData)
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("invalid document");
			remitAPIRespDTO.setStatus("F");
			
			return remitAPIRespDTO;
		}
		
		if("AU".equals(requestDto.getGroupId()))
		{
		    try {
		        String declaredExtension = requestDto.getDocExtension().toUpperCase();
		        if("PDF".equals(declaredExtension)) {
		            String pdfText = new String(fileData, StandardCharsets.ISO_8859_1);
		            boolean containsScript = false;
		            String detectedKeyword = "";
		            if (pdfText.contains("/JavaScript")) {
		                containsScript = true;
		                detectedKeyword = "/JavaScript";
		            } else if (pdfText.contains("/JS")) {
		                containsScript = true;
		                detectedKeyword = "/JS";
		            } else if (pdfText.contains("/OpenAction")) {
		                containsScript = true;
		                detectedKeyword = "/OpenAction";
		            } else if (pdfText.contains("/AA")) {
		                containsScript = true;
		                detectedKeyword = "/AA (Additional Actions)";
		            } else if (pdfText.contains("/Launch")) {
		                containsScript = true;
		                detectedKeyword = "/Launch";
		            } else if (pdfText.contains("/SubmitForm")) {
		                containsScript = true;
		                detectedKeyword = "/SubmitForm";
		            } else if (pdfText.contains("/ImportData")) {
		                containsScript = true;
		                detectedKeyword = "/ImportData";
		            } else if (pdfText.contains("eval(")) {
		                containsScript = true;
		                detectedKeyword = "eval()";
		            } else if (pdfText.contains("unescape(")) {
		                containsScript = true;
		                detectedKeyword = "unescape()";
		            } else if (pdfText.contains("String.fromCharCode(")) {
		                containsScript = true;
		                detectedKeyword = "String.fromCharCode()";
		            }
		            if (containsScript) {
		                Logger.log("SECURITY ALERT: PDF contains JavaScript! Keyword: " + detectedKeyword + "\n User: " + requestDto.getUserId() + " \n File: " + requestDto.getDocName() ,"API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
		                remitAPIRespDTO.setErrorCode("2042");
		                remitAPIRespDTO.setErrorMessage("Invalid File - PDF contains malicious content");
		                remitAPIRespDTO.setStatus("F");
		                return remitAPIRespDTO;
		            }
		        }
		        Logger.log("\nSecurity check passed for user: " + requestDto.getUserId() + " | File: " + requestDto.getDocName(), "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
		    } catch(Throwable t) {
		        Logger.log("Error during PDF JavaScript check for user: " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		        remitAPIRespDTO.setErrorCode("2043");
		        remitAPIRespDTO.setErrorMessage("Security validation error");
		        remitAPIRespDTO.setStatus("F");
		        return remitAPIRespDTO;
		    }
		}
		//insert into sender risk doc uplaod
		
		ArrayList addData = new ArrayList();

		addData.add(requestDto.getGroupId());//0
		addData.add(requestDto.getUserId());		//1
		
		Logger.log("5664 in insertDocumentData storing data getAgentId : " + requestDto.getAgentId() + " getUserId(): " + requestDto.getUserId(), "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
		
		if(requestDto.getAgentId()!=null && !"".equals(requestDto.getAgentId()))
		{
			addData.add(requestDto.getAgentId());//2
			
		}
		else {
			addData.add(requestDto.getUserId());	    //2
			
		}
		addData.add(requestDto.getDocType());		//3
		addData.add("U");						    //4
		
		if("RXM".equals(requestDto.getGroupId()))
		{
			addData.add("Y");						    //5	- Mail to Sender
			addData.add("Y");						    //6	- Mail to CS
		}
		else
		{
			addData.add("N");						    //5	- Mail to Sender
			addData.add("N");						    //6	- Mail to CS
		}
		
		addData.add("document");					//7
		
		Logger.log("5681 in insertDocumentData storing data getAgentId : " + requestDto.getAgentId() + " getUserId(): " + requestDto.getUserId(), "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
		if(requestDto.getAgentId()!=null && !"".equals(requestDto.getAgentId()))
		{ 
			addData.add(requestDto.getAgentId());//8 - Added for same uploadBy
			
		}
		else {
			addData.add(requestDto.getUserId());		//8 - Added for same uploadBy
			
		}
		if ("ALN".equals(requestDto.getGroupId())) {
			addData.add(requestDto.getRecvNickName());//9 - RecvNickName
		} else {
			addData.add(rgtn);// 9 - rgtn
		}
		addData.add("");//10
		
		DateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmssS");
		String strFileName = df.format(new java.util.Date());
		strFileName  = strFileName + "_" + requestDto.getUserId() + "_" + requestDto.getDocType() + "."+ requestDto.getDocExtension();
		String IdExpiryDateTime="";

		IdExpiryDateTime = requestDto.getDocExpiryDate();

		if ("ALN".equals(requestDto.getGroupId()) && IdExpiryDateTime != null && !IdExpiryDateTime.isEmpty() && !IdExpiryDateTime.contains(":")) {
		    
			try {
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				Date parsedDate = dateFormat.parse(IdExpiryDateTime);
				Logger.log("\n 5735 in append Date & Time  " + parsedDate, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());

				if (IdExpiryDateTime.equals(dateFormat.format(parsedDate))) {
		            IdExpiryDateTime = IdExpiryDateTime + " 23:59:59.000"; 
		            Logger.log("\n 5739 in Try append Date & Time  " + IdExpiryDateTime, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
		        }
		    } catch (Exception e) {
		        Logger.log("Error while appending date & Time : ", "API_Verification.java", "Verification", e, Logger.CRITICAL, requestDto.getGroupId());
		    }

		} else {
		    
		    Logger.log("\n 5748 Else:-Expiry-Date contains times:-" + IdExpiryDateTime, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
		}

		
		if(null == requestDto.getDocOrder() || "".equals(requestDto.getDocOrder()))
			requestDto.setDocOrder("0");
		
		addData.add(strFileName.trim());//11
		addData.add("D");//12 save file type
		addData.add(fileData); //13 file byte array
		addData.add(mimeType); //14 mimeType
		addData.add(requestDto.getDocIssueDate()); //15 DocIssueDate
		if ("ALN".equals(requestDto.getGroupId()))
		{
			addData.add(IdExpiryDateTime); //16 DocExpiryDate
		}
		else
		{
			addData.add(requestDto.getDocExpiryDate()); //16 DocExpiryDate
		}
		addData.add(requestDto.getDocIdOrigin()); //17 DocIdOrigin
		addData.add(requestDto.getDocIdNumber()); //18 DocIdNumber
		addData.add(requestDto.getDocName()); //19 original file name
		addData.add(requestDto.getTypeOfDocument() == null ? "" : requestDto.getTypeOfDocument()); //20 typeof doc
		addData.add(requestDto.getReason() == null ? "" : requestDto.getReason()); //21 reason or purpose
		addData.add(requestDto.getDocOrder()); //22 docOrder
		addData.add(requestDto.getUserRefIdInfo()); //23 
		
		com.api.remitGuru.web.controller.GroupCustomerRiskLimitController groupCustCntrl = new com.api.remitGuru.web.controller.GroupCustomerRiskLimitController();
		
		boolean fileSystem = true;
		
		if("BCP".equals(requestDto.getGroupId()) || "DTBK".equals(requestDto.getGroupId()) || "DTBT".equals(requestDto.getGroupId()) || "DTBU".equals(requestDto.getGroupId()))
		{
			fileSystem = false;
			String fileExtension = strFileName.substring(strFileName.lastIndexOf(".") + 1).trim();
			if(!(mimeType.contains("jpeg") || mimeType.contains("png") || mimeType.contains("pdf") || mimeType.contains("jpg") ||  mimeType.contains("tif") ||  mimeType.contains("tiff")  ||  mimeType.contains("msg")  ||  mimeType.contains("eml") ||  mimeType.contains("xls") ||  fileExtension.contains("xlsx") ||  fileExtension.contains("zip") ||  fileExtension.contains("html") ||  fileExtension.contains("doc") ||  fileExtension.contains("docx")  ||  fileExtension.contains("txt")))
			{
				remitAPIRespDTO.setErrorCode("2038");
				remitAPIRespDTO.setErrorMessage("file uploading failed");
				remitAPIRespDTO.setStatus("F");
				return remitAPIRespDTO;
			}
		}
		
		try
		{
			if(fileSystem) 
			{ 
				//Check flag from properties to enable saving to file system
				//String raw = requestDto.getDocument();
				byte[] decodedBytes = Base64.getDecoder().decode(document.trim().getBytes(StandardCharsets.UTF_8));
				try(OutputStream fileWriter = new FileOutputStream(
						EnvProperties.getValue("KYCDOCPATH") + "riskDocUpload/"+strFileName.trim())){				
					//Auto-Closable
					fileWriter.write(decodedBytes);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDocumentData storing data loginId : " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		if(fileSystem)
		{
			try
			{
				Logger.log("userDocUplaod inside mimeType check" +mimeType, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
				
				File file = new File(EnvProperties.getValue("KYCDOCPATH") + "riskDocUpload/"+strFileName.trim()) ;
				
				mimeType = "Undefined";
				try
				{
					mimeType = net.sf.jmimemagic.Magic.getMagicMatch(file, false).getMimeType();
				}
				catch(Throwable t)
				{
					Logger.log("Some error occured while executing getMagicMatch : "+t, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				String[] bits = mimeType.split("/");
				mimeType = bits[bits.length-1];
				
				mimeType = mimeType.toLowerCase().trim();
				
				String fileExtension = strFileName.substring(strFileName.lastIndexOf(".") + 1).trim();
	
				Logger.log("userDocUplaod mimeType mimeType :" +mimeType, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
				
				if("AU".equals(requestDto.getGroupId()) || "OEQ".equals(requestDto.getGroupId()))
				{
					if((mimeType.contains("jpeg") || mimeType.contains("png") || mimeType.contains("pdf") || mimeType.contains("jpg") ||  mimeType.contains("tif") ||  mimeType.contains("tiff")  ||  fileExtension.contains("msg")  ||  fileExtension.contains("eml") ||  fileExtension.contains("xls") ||  fileExtension.contains("xlsx") ||  fileExtension.contains("zip") ||  fileExtension.contains("html") ||  fileExtension.contains("doc") ||  fileExtension.contains("docx")  ||  fileExtension.contains("txt")))
					{
						
					}
					else
					{
						boolean fileDelete = file.delete();
						if(fileDelete)
						{
							Logger.log("5802 file validation, file deleted successfully fileName : " + mimeType + " fileExtension : " + fileExtension + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
						}
						else
						{
							Logger.log("5806 file validation, file not deleted fileName : " + mimeType + " fileExtension : " + fileExtension + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						remitAPIRespDTO.setErrorCode("2038");
						remitAPIRespDTO.setErrorMessage("file uploading failed");
						remitAPIRespDTO.setStatus("F");
						return remitAPIRespDTO;
					}
				}
				else
				{
					if((mimeType.contains("jpeg") || mimeType.contains("png") || mimeType.contains("pdf") || mimeType.contains("jpg") ||  mimeType.contains("tif") ||  mimeType.contains("tiff")  ||  mimeType.contains("msg")  ||  mimeType.contains("eml")))
					{
						
					}
					else
					{
						boolean fileDelete = file.delete();
						if(fileDelete)
						{
							Logger.log("5826 file validation, file deleted successfully fileName : " + mimeType + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
						}
						else
						{
							Logger.log("5830 file validation, file not deleted fileName : " + mimeType + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						remitAPIRespDTO.setErrorCode("2038");
						remitAPIRespDTO.setErrorMessage("file uploading failed");
						remitAPIRespDTO.setStatus("F");
						return remitAPIRespDTO;
					}
				}
				
				Logger.log("userDocUplaod end mimeType check : " +mimeType, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in doc entention check 1 loginId : " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
		
		}
		
		int insResult = -1;
		
		DocUploadFileResDTO docFileAPIRespDTO = new DocUploadFileResDTO();
		ArrayList<String[]> getUploadDocumentData = new ArrayList<String[]>();
		
		try
		{
			Logger.log("5748 in insertDocumentData storing data getAgentId : " + requestDto.getAgentId() + " addData(): " + addData, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
			
			insResult = groupCustCntrl.insertDocumentData(addData);	// groupCustCntrl
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDocumentData loginId : " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
	
		if(insResult != -1 )
		{
			String ACTIVE_VIAMERICAS = EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS");
			
			if(!"".equals(requestDto.getGroupId()) && null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+requestDto.getGroupId().toUpperCase()+",") > -1)
			{
				ArrayList docData = new ArrayList();
				RGUserController usrCntrl = new RGUserController();
				
				docData.add(requestDto.getGroupId()); //0
				docData.add(requestDto.getUserId());	//1
				docData.add(requestDto.getDocType());	//2	
				docData.add(requestDto.getDocIdNumber());	//3
				docData.add(requestDto.getDocIssueDate());	//4
				docData.add(requestDto.getDocExpiryDate());	//5
				
				try
				{
					int updDocResult = usrCntrl.updateSenderDocDetails(docData);
				}
				catch(Throwable t)
				{	
					Logger.log("4003 Error in updateSenderDocDetails calling  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			Logger.log("groupId: "+requestDto.getGroupId()+": UserId:"+requestDto.getUserId()+":Reason:"+requestDto.getReason()+":uploadCount:"+requestDto.getUploadCount(), "API_Verifications.java", "KYC_Verifications", null, Logger.INFO, requestDto.getGroupId());
			if(("IUK".equals(requestDto.getGroupId()) || "ISG".equals(requestDto.getGroupId())) && "KYCDOCUPLOAD".equals(requestDto.getRequestType()))
			{
				RGUserController usrCntrl = new RGUserController();
				ArrayList usrData = new ArrayList();
				int docUpdResult = -1;
				
				usrData.add(requestDto.getGroupId());
				usrData.add(requestDto.getUserId());
				usrData.add(requestDto.getReason() == null ? "" : requestDto.getReason());
				usrData.add(requestDto.getUploadCount() == null ? "0" :requestDto.getUploadCount()); // default to "0" if null
				
				Logger.log("Inside IF block usrData :"+usrData+"groupId: "+requestDto.getGroupId()+": UserId:"+requestDto.getUserId()+":Reason:"+requestDto.getReason()+":uploadCount:"+requestDto.getUploadCount(), "API_Verifications.java", "KYC_Verifications", null, Logger.INFO, requestDto.getGroupId());
				try
				{
					docUpdResult  = usrCntrl.updateSenderKycDetailsDocUpload(usrData);
				}
				catch(Throwable t)
				{	
					Logger.log("4003 Error in updateSenderKycDetailsDocUpload  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("docUpdResult :"+docUpdResult, "API_Verifications.java","Verifications", null, Logger.INFO, requestDto.getGroupId());
				
				ArrayList userData1 = new ArrayList();
				
				try
				{
					userData1  = groupCustCntrl.getSenderKYCCount(requestDto.getGroupId(),requestDto.getUserId());
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getSenderKYCCount()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}
	
				if(docUpdResult == 1)
				{
					if("0".equals(requestDto.getReqCount()))
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId(requestDto.getGroupId());
						eh.setUserId(requestDto.getUserId());
						eh.setEventName("KYC_DOC_UPLOAD_SMS");					
						eh.raiseEvent();		
			
						eh.setEventName("KYC_DOC_UPLOAD_MAIL");
						eh.raiseEvent();
					}
				}
				
				String kycActivity = "Remitter Action", kycAction ="Doc Uploaded";
				//Update Sender KYC Audit	
				int auditResult = -1;
				ArrayList<String> userData = new ArrayList<String>();		
				
				userData.add(requestDto.getGroupId());	
				userData.add(requestDto.getUserId());
				userData.add(kycActivity);
				userData.add(kycAction);	
				userData.add(requestDto.getUserId());
				userData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				
				try
				{
					auditResult = groupCustCntrl.addSenderKYCAudit(userData);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling addSenderKYCAudit()", "API_Verifications.java", "KYC_Verifications", t, Logger.CRITICAL,requestDto.getGroupId());
				}
				
				Logger.log("auditResult: "+auditResult+": UserId:"+requestDto.getUserId(), "API_Verifications.java", "KYC_Verifications", null, Logger.INFO, requestDto.getGroupId());
				
			}
			
			if("XR".equals(requestDto.getGroupId()))
			{
				int xrrFXDetails = -1;
				RGUserController usrCntrl = new RGUserController();
				ArrayList xrrFXData = new ArrayList();
				
				xrrFXData.add(requestDto.getGroupId());
				xrrFXData.add(requestDto.getUserId());
				xrrFXData.add(requestDto.getUserId());
				xrrFXData.add("DOCUPLOAD");
				xrrFXData.add("N");
				xrrFXData.add(requestDto.getUserId());
				
				try
				{
					xrrFXDetails  = usrCntrl.addXrrFXDaemon(xrrFXData);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in addXrrFXDaemon  ", "API_User.java","UserEP", t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if(xrrFXDetails != -1)
				{
					EventHandler eh = new EventHandler();

					eh.setGroupId(requestDto.getGroupId());
					eh.setUserId(requestDto.getUserId());
					eh.setLoginId(requestDto.getUserId());

					eh.setEventName("ADDITIONAL_DOC_UPLOAD");
					eh.raiseEvent();
				}
			}
			
			try
			{
				getUploadDocumentData  = groupCustCntrl.getUploadDocumentData(requestDto.getGroupId(), requestDto.getUserId(), requestDto.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in getUploadDocumentData  ", "API_User.java","UserEP", t, Logger.CRITICAL, requestDto.getGroupId());
			}

			String fileName = "", createdBy = "";
			
			if (getUploadDocumentData != null && getUploadDocumentData.size() > 0)
			{	
				String [] temp	= (String [])getUploadDocumentData.get(0);
				
				fileName 	= temp[7] == null ? "" : temp[7];
				createdBy 	= temp[5] == null ? "" : temp[5];
				
				docFileAPIRespDTO.setFileName(fileName == null ? "" : fileName);
			}	
			
			// added by Pradeep Nishad for ALN doKia
			if("ALN".equals(requestDto.getGroupId()))
			{  
				User usr = new User();
				ArrayList<String[]> result = new ArrayList<String[]>();
				String loginId="",pepIndiv="",pepForKia="",roleId="",pepCorp="";
				RGUserController usrCntrl = new RGUserController();
				result  = usrCntrl.getSenderDetailsPartner(requestDto.getGroupId(), "", requestDto.getUserId());

				if(result != null && result.size() > 0)
				{	
					String [] temp	 = (String [])result.get(0);	
					loginId  	 	 =  temp[65] == null ? "" : temp[65];
					pepIndiv 		 =  temp[42] == null ? "" : temp[42];
					pepCorp 		 =  temp[140] == null ? "" : temp[140];
					roleId 			 =  temp[50] == null ? "" : temp[50];
				}
				try
				{
					  
					    if("2".equals(roleId))
					    	pepForKia = pepIndiv.equals("1") ? "Yes" : "No";
					    else
					    	 pepForKia = pepCorp.equals("Y") ? "Yes" : "No";

						ArrayList<String> kiaAndFraudCheck = new ArrayList();
						kiaAndFraudCheck.add(requestDto.getGroupId());//0
						kiaAndFraudCheck.add(loginId);//1
						kiaAndFraudCheck.add(requestDto.getUserId());					//2
						kiaAndFraudCheck.add(requestDto.getSessionId());//3
						kiaAndFraudCheck.add(requestDto.getIpAddress());//4
						kiaAndFraudCheck.add(usrCntrl.getAgencyIdByUserID(requestDto.getGroupId(), requestDto.getUserId()));//5
						kiaAndFraudCheck.add(requestDto.getSendCountry());//6
						kiaAndFraudCheck.add(pepForKia);//7
						
						Logger.log("\n 6008 doKiaAndFraudCheckSenderSignup() edit \n getGroupId: "+requestDto.getGroupId()+"\n getLoginId: "+loginId+"\n userId: "+requestDto.getUserId()+
								"\n kiaAndFraudCheck :" + kiaAndFraudCheck, "API_User.java", "DoKiaAndFraudCheckUser", null, Logger.CRITICAL, requestDto.getGroupId());
						if(!kiaAndFraudCheck.isEmpty())	{
							usr.doKiaAndFraudCheckSenderSignup(kiaAndFraudCheck);
						}
					 
				}
				catch(Throwable t)
				{
					Logger.log("6017 ERROR: doKiaAndFraudCheckSenderSignup() ", "API_User.java", "DoKiaAndFraudCheckUser", t, Logger.CRITICAL, requestDto.getGroupId());
				}
				 
			}
			
			
			
			if("CPP".equalsIgnoreCase(requestDto.getDocType() == null ? "" : requestDto.getDocType()) && ("IFR".equals(requestDto.getGroupId() == null ? "" :requestDto.getGroupId()) || "RRR".equals(requestDto.getGroupId() == null ? "" :requestDto.getGroupId())))
				remitAPIRespDTO.setMessage("Success~"+fileName);
			else
				remitAPIRespDTO.setMessage("Success");
			
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setDocName(requestDto.getDocName());			
			remitAPIRespDTO.setSrduId(""+insResult);
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("file uploading failed");
			remitAPIRespDTO.setStatus("F");
		}

		return remitAPIRespDTO;
	}

	public RemitAPIResponseDTO updateTouchId(TouchIdRequestDTO requestDto) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		RGUserController usrCntrl = new RGUserController();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("touchId", "touchId", requestDto.getTouchId());
		siteValidation.checkSpaceValueEntered("touchId", "touchId", requestDto.getTouchId());
		siteValidation.checkStringValue("touchId", "touchId", requestDto.getTouchId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verifications.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		if("Y".equalsIgnoreCase(requestDto.getTwofa()) && "Y".equalsIgnoreCase(requestDto.getTouchId()) && "ICA".equals(requestDto.getGroupId()))
		{
			// verified  token - decryption
			String decNumber="",decOtpId ="",decryptCode="";
		
			try
			{	
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
				decryptCode = encDec.decryptString(requestDto.getVerifiedToken());
			}
			catch(Throwable t)
			{
				decryptCode = "";
				Logger.log("Error while decrypting data", "API_User.java", "API_User", t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(decryptCode.contains("~"))
			{
				decNumber = decryptCode.split("~", -1)[0];
				decOtpId = decryptCode.split("~", -1)[1];
			}
			
			//Logger.log("verifiedToken :"+ decryptCode +" decNumber : " + decNumber + " decOtpId : "+decOtpId, "API_User.java", "API_User", null, Logger.CONF, requestDto.getGroupId());  //--> use for debug
	
			// otpId verify check

			ArrayList uidData = new ArrayList();
			
			uidData.add(requestDto.getGroupId());
			uidData.add(decOtpId);
			uidData.add("Y"); // statusFlag
			uidData.add("");// mobileNo
			uidData.add("");//emailId
			
			ArrayList OTPdata = new ArrayList();
			
			try
			{
				OTPdata = usrCntrl.getOtpPoolDetails(uidData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getting result from table getOtpPoolDetails","API_User.java", "UserEP", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if("".equals(decNumber) || null == decNumber || null == OTPdata || OTPdata.size() == 0)
			{
				remitAPIRespDTO.setErrorCode("4101");
				remitAPIRespDTO.setErrorMessage("Invalid Verified Token");
				remitAPIRespDTO.setStatus("F");	
				return remitAPIRespDTO;
			}
		}
		
		ArrayList<String> senderData = new ArrayList<String>();
		
		int result = -1;
		
		senderData.add(requestDto.getGroupId()); // 0
		senderData.add(requestDto.getUserId()); // 1
		senderData.add(requestDto.getTouchId());//2 touchId
		senderData.add("");//3 faceId
		 
		try
		{
			result  = usrCntrl.updateSenderTouchAndFaceIds(senderData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in updateSenderTouchAndFaceIds()  ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		Logger.log( "Update result :  " + result, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
		
		if(result == -1)
		{
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("Sender Data not updated");
			remitAPIRespDTO.setStatus("F");
		}
		else
		{
			remitAPIRespDTO.setMessage("Sender TouchId Updated Successfully");
			remitAPIRespDTO.setStatus("S");
		}
		
		return remitAPIRespDTO;
	}

	public TouchIdResponseDTO getTouchAndFaceId(RemitAPIRequestDTO requestDto) throws Throwable{
		
		TouchIdResponseDTO remitAPIRespDTO = new TouchIdResponseDTO();
		
		RGUserController usrCntrl = new RGUserController();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verifications.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		String loginid = "";
		try
		{
			loginid = usrCntrl.getLoginId(requestDto.getGroupId(), requestDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getLoginId()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
				
		try
		{
			result  = usrCntrl.getSenderDetails(requestDto.getGroupId(), loginid, requestDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getSenderDetails()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		boolean result1 =  false;
		String isMPINUser = "N";
		
		try
		{
			result1 = usrCntrl.getMPINUser(requestDto.getGroupId(), requestDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getMPINUser()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		if(result1)
		{
			isMPINUser = "Y";
		}
		
		remitAPIRespDTO.setMpin(""+isMPINUser);
		
		if(result != null && result.size() > 0)
		{	
			String [] temp	= (String [])result.get(0);
			
			remitAPIRespDTO.setTouchId(temp[57] == null ? "N" : temp[57]);
			remitAPIRespDTO.setFaceId(temp[58] == null ? "N" : temp[58]);
			
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setMessage("Success");
		}
		else
		{
			remitAPIRespDTO.setMessage("No Records Found for face Id");
			remitAPIRespDTO.setStatus("F");
		}	
		
		return remitAPIRespDTO;
	}

	public RemitAPIResponseDTO updateFaceId(TouchIdRequestDTO requestDto) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		RGUserController usrCntrl = new RGUserController();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("faceId", "faceId", requestDto.getFaceId());
		siteValidation.checkSpaceValueEntered("faceId", "faceId", requestDto.getFaceId());
		siteValidation.checkStringValue("faceId", "faceId", requestDto.getFaceId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verifications.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		if("Y".equalsIgnoreCase(requestDto.getTwofa()) && "Y".equalsIgnoreCase(requestDto.getFaceId()) && "ICA".equals(requestDto.getGroupId()))
		{
			// verified  token - decryption
			String decNumber="",decOtpId ="",decryptCode="";
		
			try
			{	
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
				decryptCode = encDec.decryptString(requestDto.getVerifiedToken());
			}
			catch(Throwable t)
			{
				decryptCode = "";
				Logger.log("Error while decrypting data", "API_User.java", "API_User", t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(decryptCode.contains("~"))
			{
				decNumber = decryptCode.split("~", -1)[0];
				decOtpId = decryptCode.split("~", -1)[1];
			}
			
			//Logger.log("verifiedToken :"+ decryptCode +" decNumber : " + decNumber + " decOtpId : "+decOtpId, "API_User.java", "API_User", null, Logger.CONF, requestDto.getGroupId()); //--> use for debug
	
			// otpId verify check

			ArrayList uidData = new ArrayList();
			
			uidData.add(requestDto.getGroupId());
			uidData.add(decOtpId);
			uidData.add("Y"); // statusFlag
			uidData.add("");// mobileNo
			uidData.add("");//emailId
			
			ArrayList OTPdata = new ArrayList();
			
			try
			{
				OTPdata = usrCntrl.getOtpPoolDetails(uidData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getting result from table getOtpPoolDetails","API_User.java", "UserEP", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if("".equals(decNumber) || null == decNumber || null == OTPdata || OTPdata.size() == 0)
			{
				remitAPIRespDTO.setErrorCode("4101");
				remitAPIRespDTO.setErrorMessage("Invalid Verified Token");
				remitAPIRespDTO.setStatus("F");	
				return remitAPIRespDTO;
			}
		}
		
		ArrayList<String> senderData = new ArrayList<String>();
		
		int result = -1;
		
		senderData.add(requestDto.getGroupId()); // 0
		senderData.add(requestDto.getUserId()); // 1
		senderData.add("");//2 touchId
		senderData.add(requestDto.getFaceId());//3 faceId
		 
		try
		{
			result  = usrCntrl.updateSenderTouchAndFaceIds(senderData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in updateSenderTouchAndFaceIds()  ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		Logger.log( "Update result :  " + result, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
		
		if(result == -1)
		{
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("Sender Data not updated");
			remitAPIRespDTO.setStatus("F");
		}
		else
		{
			remitAPIRespDTO.setMessage("Sender FaceId Updated Successfully");
			remitAPIRespDTO.setStatus("S");
		}
		
		return remitAPIRespDTO;
	}
	
	public static String addEscapeCharactersinString(String content, String groupId)
    {
        String strResponse = "";
        try 
        {
        	strResponse=content.replaceAll("\"","\\\\\"");
           
        }
        catch(Throwable t)
		{	
			Logger.log( "4003 Error in addEscapeCharactersinString()  ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, groupId);
		}
       
        return strResponse;
    }
	
	public boolean updateFircoTrustCallBackResponse(String fircoResponse) {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		IntegrationsController integContrl = new IntegrationsController();
		ReceiverController receiverCntrl = new ReceiverController();
		
		/*RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
	
		remitAPIRespDTO.setRequestId(fircoReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(fircoReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(fircoReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(fircoReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(fircoReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(fircoReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(fircoReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(fircoReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("fircoResponse", "fircoResponse", fircoReqDto.getFircoResponse());
		siteValidation.validateBase64Format("fircoResponse", "fircoResponse", fircoReqDto.getFircoResponse());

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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,fircoReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+regAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	*/
		
		/*com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		fircoReqDto.setFircoResponse(base64.decodeString(fircoReqDto.getFircoResponse()));
		*/
		
		
		HashMap<String, String> values = new HashMap<>();
		
		Document xml = RGUtil.convertStringToDocument(fircoResponse,"IUK");
        Node user = xml.getFirstChild();
        NodeList childs = user.getChildNodes();
        Node child;      
        for (int i = 0; i < childs.getLength(); i++) 
        {
           child = childs.item(i);
           values.put(child.getNodeName(), child.getTextContent());
        }
	    
		Logger.log("responseMessage : "+fircoResponse, "API_Verifications.java", "Verifications", null, Logger.INFO,"IUK");
		
        String trn = "" , resMessage = "" , resStatus = "";
        
        if(null != values && values.size() > 0)
		{
			trn 		= values.get("TRN") == null ? ""  : values.get("TRN");
			resMessage 	= values.get("ResponseMessage") == null ? ""  : values.get("ResponseMessage");
		}
        
        String  groupId = "";
        
        try
        {
        	groupId = trn.substring(0,3);
        }
        catch(Throwable t)
		{	
			Logger.log( "4003 Error in slpitting groupId trn : "+trn, "API_Verifications.java","Verifications", t, Logger.CRITICAL, groupId);
		}
		
        if(!"".equals(resMessage))
        {
        	resStatus = resMessage.substring(3, 9);
        }
        
        Logger.log("trn : "+trn+" resMessage : "+resMessage+" resStatus : "+resStatus, "API_Verifications.java", "Verifications", null, Logger.INFO,groupId);
		
        if(!"".equals(resStatus) && !"".equals(trn))
        {
        	ArrayList userData = new ArrayList();
			String userId = "", fircoStatus = "", reqForType = "", nickName = "";
			
        	if("FFF_OK".equals(resStatus))
        		fircoStatus = "Y";
        	else if("FFFBAD".equals(resStatus))
        		fircoStatus = "R";
			else if("FFFPEN".equals(resStatus))
        		fircoStatus = "H";
			else if("FFFERR".equals(resStatus))
        		fircoStatus = "U";
			else if("FFF001".equals(resStatus))
        		fircoStatus = "U";
			else if("FFF002".equals(resStatus))
        		fircoStatus = "U";
        	
        	Logger.log("fircoStatus : "+fircoStatus, "API_Verifications.java", "Verifications", null, Logger.INFO,groupId);
			
			try
			{
				userData  = grpCustRiskLimitCtrl.getFircoTrustUserId(groupId,trn);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getFircoTrustUserId()  ", "API_Verifications.java","Verifications", t, Logger.CRITICAL, groupId);
			}

			if(userData != null && userData.size() > 0)
			{	
				String [] temp	= (String [])userData.get(0);	
				
				userId 		= temp[0] == null ? "" : temp[0];
				reqForType  = temp[1] == null ? "" : temp[1];
				nickName    = temp[2] == null ? "" : temp[2];
			}
			
			Logger.log("userId  : "+userId+ " reqForType  : "+reqForType+ " nickName  : "+nickName, "API_Verifications.java", "Verifications", null, Logger.INFO, groupId);
			
			ArrayList fircoData = new ArrayList();
			
			fircoData.add(fircoResponse);
			fircoData.add(resMessage);
			fircoData.add(resStatus);
			fircoData.add(fircoStatus);
			fircoData.add(userId);
			fircoData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			fircoData.add(groupId);
			fircoData.add(userId);
			fircoData.add(trn);
			
			int updateResult = -1;
			try
			{
				updateResult = integContrl.updateFircoTrustCallbackData(fircoData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateFircoSoftData", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("integContrl updateResult: "+updateResult, "API_Verifications.java", "Verifications", null, Logger.INFO, groupId);
			
			int updateKYCResult = -1;
			
			if("SEND".equals(reqForType))
			{
				fircoData = new ArrayList();	
			
				fircoData.add(groupId);	
				fircoData.add(userId);
				fircoData.add(fircoStatus);
				fircoData.add(trn);
				fircoData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				
				try
				{
					updateKYCResult = grpCustRiskLimitCtrl.updateFircoResponse(fircoData);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling updateFircoResponse()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("grpCustRiskLimitCtrl Sender updateKYCResult: "+updateKYCResult, "API_Verifications.java", "Verifications", null, Logger.INFO,groupId);
				
				RGUserController rgUserCntrl = new RGUserController();
				ArrayList userData1   = new ArrayList();
				try
				{
					userData1 = rgUserCntrl.getSenderKYCDetails(groupId, userId);
				}
				catch(Throwable t)
				{
					Logger.log(" Error in getSenderDetails " , "API_Verifications.java", "API_Verifications", t, Logger.CRITICAL,groupId);
				}
				
				String tuNextAction ="", tuReason = "", experianNextAction = "", experianReason = "", riskQuestionairApplicable = "", riskQuestionairFlag = "",yearlyKYCDate = "", fircoTrustStatus = "", kycStatus = "";
				
				String verifyStatus = "",experianStatus = "",docKYCStatus = "";
				if(userData1 != null && userData1.size() > 0)
				{
					String[] temp = (String[]) userData1.get(0);
					
					verifyStatus = temp[23] == null ? "" : temp[23];
					experianStatus = temp[6] == null ? "" : temp[6];
					docKYCStatus = temp[29] == null ? "" : temp[29];
				}
				
				String OPSQueueFlag = "";
				
				if(verifyStatus.equals("PEP"))
				{
					OPSQueueFlag ="EPC"; //experian pep clear
				}
				
				String verificationStatus = "PENDING";
				
				if("N".equals(fircoStatus) || "U".equals(fircoStatus) ||  "H".equals(fircoStatus))
				{	
					verificationStatus = "PENDING";
				}
				else if("R".equals(fircoStatus))
				{
					verificationStatus = "FAIL";
				}
				else if("Y".equals(fircoStatus))
				{
					if("Authenticated".equalsIgnoreCase(experianStatus))
						verificationStatus = "SUCCESS";
					else if("A".equals(docKYCStatus))
						verificationStatus = "SUCCESS";
					else
						verificationStatus = "PENDING";
				}
				
				if(!"".equals(OPSQueueFlag))
				{
					verificationStatus = verifyStatus; 
				}
				
				Logger.log("verificationStatus: "+verificationStatus + " fircoStatus :"+ fircoStatus+ " OPSQueueFlag :"+OPSQueueFlag + " experianStatus :"+ experianStatus+ " OPSQueueFlag :"+docKYCStatus, "API_Verifications.java", "Verifications", null, Logger.INFO, groupId);
				
				int verifyUpdateResult= -1;
				
				ArrayList verifyDate = new ArrayList<>();
				
				verifyDate.add(groupId);
				verifyDate.add(userId);
				verifyDate.add(verificationStatus);
				verifyDate.add(OPSQueueFlag);
				verifyDate.add("");
				
				try
				{
					verifyUpdateResult = grpCustRiskLimitCtrl.updateVerificationStatus(verifyDate);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling updateVerificationStatus()", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("verifyUpdateResult: "+verifyUpdateResult+":userId:"+userId+":groupId:"+groupId+":verificationStatus:"+verificationStatus, "API_Verifications.java", "Verifications", null, Logger.INFO, groupId);
				
				if("R".equals(fircoStatus))
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId);
					eh.setUserId(userId);
					eh.setEventName("FIRCO_FAIL_SMS");					
					eh.raiseEvent();		
		
					eh.setEventName("FIRCO_FAIL_MAIL");
					eh.raiseEvent();
				}
				
				if("SUCCESS".equals(verificationStatus) && "IUK".equals(groupId))
				{
					if("A".equals(docKYCStatus))
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId(groupId);
						eh.setUserId(userId);
						eh.setEventName("KYC_SUCCESS_SMS");					
						eh.raiseEvent();		
			
						eh.setEventName("KYC_SUCCESS_MAIL");
						eh.raiseEvent();
					}
				}
				else if("FAIL".equals(verificationStatus) && "IUK".equals(groupId))
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId);
					eh.setUserId(userId);
					eh.setEventName("KYC_REJECT_SMS");					
					eh.raiseEvent();		
		
					eh.setEventName("KYC_REJECT_MAIL");
					eh.raiseEvent();
				}
				
				if("IUK".equals(groupId))
				{
					String kycActivity = "Firco Trust", kycAction =resStatus;
					
					//Update Sender KYC Audit	
					int auditResult = -1;
					ArrayList<String> userData2 = new ArrayList<String>();		
					
					userData2.add(groupId);	
					userData2.add(userId);
					userData2.add(kycActivity);
					userData2.add(kycAction);	
					userData2.add(userId);
					userData2.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					
					try
					{
						auditResult = grpCustRiskLimitCtrl.addSenderKYCAudit(userData2);
					}
					catch(Throwable t)
					{
						Logger.log("Error in calling addSenderKYCAudit()", "API_Verifications.java", "KYC_Verifications", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("auditResult: "+auditResult+": UserId:"+userId, "API_Verifications.java", "KYC_Verifications", null, Logger.INFO, groupId);
				}
			}
			else if("RECV".equals(reqForType))
			{
				try
				{
					ArrayList<String> recvKycData = new ArrayList<>();
					
					recvKycData.add(groupId);
					recvKycData.add(userId);
					recvKycData.add(nickName);
					recvKycData.add("3");
					recvKycData.add("");
					recvKycData.add("");
					recvKycData.add("");
					recvKycData.add(fircoStatus);
					recvKycData.add("");
					recvKycData.add("");//9
					recvKycData.add("");//10
					recvKycData.add("");//11
					recvKycData.add("");//12
					recvKycData.add(trn);//13
					recvKycData.add("");//14
					recvKycData.add("");//15
					recvKycData.add("");//16
					recvKycData.add("");//17
					recvKycData.add("");//18
					recvKycData.add("");//19
					recvKycData.add("");//20
					recvKycData.add("");//21
					recvKycData.add("");//22
					recvKycData.add("");//23
					recvKycData.add("");//24
					recvKycData.add("");//25
					recvKycData.add("");//26
					
					updateKYCResult  = receiverCntrl.updateReceiverKYC(recvKycData);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in updateReceiverKYC()  ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("updateKYCResult: "+updateKYCResult, "API_Verifications.java", "Verifications", null, Logger.INFO,groupId);
			}
			
			Logger.log("reqForType : "+ reqForType+ " updateKYCResult: "+updateKYCResult, "API_Verifications.java", "Verifications", null, Logger.INFO,groupId);
			
			if(updateKYCResult != -1)
			{
				return true;
			}
			else
			{
				return false;
			}
		}
		else
		{
			return false;
		}
	}

	public UserDataListResponseDTO getUserDocUploadLists(UserDataListRequestDTO remitAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();
		
		GroupCustomerRiskLimitController groupCustCntrl = new GroupCustomerRiskLimitController();
		
		ArrayList<Map<String,String>> uniqueDocList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		userDataListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		userDataListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		userDataListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		userDataListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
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
		String language = SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId());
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
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation

		try
		{
			result = groupCustCntrl.getUploadDocumentDataDetails(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId(), (remitAPIReqDto.getIdFor() == null ? "SEND" : remitAPIReqDto.getIdFor()),remitAPIReqDto.getIsActive(),remitAPIReqDto.getTypeOfDocument(),remitAPIReqDto.getUserRefIdInfo());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getDocList", "API_User.java","UserEP", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
		}
		
		String bookingDate = "";
		Map<String, String> map = new HashMap<String, String>();
		
		if("RXM".equals(remitAPIReqDto.getGroupId()))
		{
			if(result !=null && result.size() > 0)
			{
				for(int x = 0; x < result.size(); x++)
				{
					String [] temp	= (String [])result.get(x);

					String docType 		= temp[3] == null ? "" : temp[3];
					String recordStatus	= temp[4] == null ? "" : temp[4];
					
					if(recordStatus.equals("P"))
					{
						map.put(docType,recordStatus);
					}
				}
			}
			
			ArrayList senderTxnStatusData = new ArrayList();
			ArrayList userData = new ArrayList();
			

			userData.add(remitAPIReqDto.getGroupId());
			userData.add(remitAPIReqDto.getUserId());
			userData.add(remitAPIReqDto.getUserId());

			try
			{
				senderTxnStatusData = groupCustCntrl.getSenderTxnStatus(userData);
			}
			catch (Throwable t)
			{
				Logger.log("Error in calculating getSenderTxnStatus", "dashboardUploadDocument.jsp", "dashboardUploadDocument", t, Logger.CRITICAL);
			}

			if(senderTxnStatusData != null && senderTxnStatusData.size() > 0)
			{
				String [] temp	= (String [])senderTxnStatusData.get(0);
				bookingDate 	= temp[2] == null ? "" : temp[2];
			}
		}
		
		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> docListMap = new HashMap<String, String>();
				
				docListMap.put("docType", temp[3]);
				docListMap.put("fileName", temp[7]);
				docListMap.put("fileId",temp[14]);
				docListMap.put("docName",temp[15]);
				docListMap.put("docIdNumber",temp[16]);
				docListMap.put("expiryDate",temp[17]);
				docListMap.put("issueDate",temp[18]);
				docListMap.put("idDocOrigin",temp[19]);
				docListMap.put("isexpired",temp[20]);
				docListMap.put("uploadedDate",temp[8]);
				docListMap.put("typeOfDocument",temp[21]);
				docListMap.put("docOrder",temp[22]); 
				docListMap.put("isActive",temp[23]);
				docListMap.put("reason",temp[24]);
				if("RXM".equals(remitAPIReqDto.getGroupId()))
				{
					String docType 		= temp[3] == null ? "" : temp[3];
					String uploadDate 	= temp[8] == null ? "" : temp[8];
					String recordStatus	= temp[4] == null ? "" : temp[4];
					
					DateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
					DateFormat dateFormat  = new SimpleDateFormat("dd MMMM yyyy");

					String status = "P";

					String finalUploadDate = "";
					
					if(!recordStatus.equals("P"))
					{
						Date Upldate  = dateFormat1.parse(uploadDate);
						
						if(!bookingDate.equals(""))
						{
							try
							{
								Date bookDate = dateFormat1.parse(bookingDate);

								if(bookDate.after(Upldate))
								{
									status = "V";
								}
								else
								{
									status = "P";
								}
							}
							catch (Throwable t)
							{
								Logger.log("Error in dateFormat1 " + t, "dashboardUploadDocument.jsp", "dashboardUploadDocument", t, Logger.CRITICAL);
							}
						}
					}
					
					if(status.equals("V"))
					{
						docListMap.put("docStatus","Verified");
					}
					else if(status.equals("P") && map.get(docType) != null && !recordStatus.equals("P"))
					{
						map.remove(docType);
						docListMap.put("docStatus","Verification Failed");
					}
					else if(recordStatus.equals("P") && map.get(docType) != null)
					{
						docListMap.put("docStatus","Upload Pending");
					}
					else if(status.equals("P") && !recordStatus.equals("P"))
					{
						docListMap.put("docStatus","Verification Pending");
					}
					else
					{
						docListMap.put("docStatus","");
					}
				}
				/*if(!"".equals(temp[14]) && !"".equals(temp[7]))
				{
					String fileNameWithPath = EnvProperties.getValue("KYCDOCPATH");
					
					String filePath = groupCustCntrl.getFileFromDBToBase64(remitAPIReqDto.getGroupId(), temp[14], fileNameWithPath);
					
					docListMap.put("document", filePath);
				}*/

				uniqueDocList.add(docListMap);				
			}
			
			userDataListRespDTO.setHasNext("0");
			userDataListRespDTO.setResponseData(uniqueDocList);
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
	
	public UserDataListResponseDTO getRecvUserDocUploadLists(UserDataListRequestDTO remitAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();
		
		GroupCustomerRiskLimitController groupCustCntrl = new GroupCustomerRiskLimitController();
		
		ArrayList<Map<String,String>> recvUniqueDocList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		userDataListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		userDataListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		userDataListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		userDataListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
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
		String language = SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId());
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
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		String source = (remitAPIReqDto.getSource() == null ? "" : remitAPIReqDto.getSource());
		//SiteValidation
		Logger.log("recv source : " + source , "Verifications.java", "Verifications", null,Logger.INFO,remitAPIReqDto.getGroupId());
		try
		{
			if ("ALN".equals(remitAPIReqDto.getGroupId()) && source!= null && "WEBSITE".equalsIgnoreCase(source))
			{
				result = groupCustCntrl.getRecvUploadDocumentDataDetailsALN(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId(), (remitAPIReqDto.getIdFor() == null ? "" : remitAPIReqDto.getIdFor()),remitAPIReqDto.getIsActive(), remitAPIReqDto.getRecvNickName());
			}
			else
			{
				result = groupCustCntrl.getRecvUploadDocumentDataDetails(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId(), (remitAPIReqDto.getIdFor() == null ? "" : remitAPIReqDto.getIdFor()),remitAPIReqDto.getIsActive(), remitAPIReqDto.getRecvNickName());
			}
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getDocList", "API_User.java","UserEP", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> docListMap = new HashMap<String, String>();
				
				docListMap.put("docType", temp[3]);
				docListMap.put("fileName", temp[7]);
				docListMap.put("fileId",temp[14]);
				docListMap.put("docName",temp[15]);
				docListMap.put("docIdNumber",temp[16]);
				docListMap.put("expiryDate",temp[17]);
				docListMap.put("issueDate",temp[18]);
				docListMap.put("idDocOrigin",temp[19]);
				docListMap.put("isexpired",temp[20]);
				docListMap.put("uploadedDate",temp[8]);
				docListMap.put("typeOfDocument",temp[21]);
				docListMap.put("docOrder",temp[22]); 
				docListMap.put("isActive",temp[23]);
				if(!"".equals(temp[14]) && !"".equals(temp[7]))
				{
					String fileNameWithPath = EnvProperties.getValue("KYCDOCPATH");
					
					String filePath = groupCustCntrl.getRecvDocFileFromDBToBase64(remitAPIReqDto.getGroupId(), temp[14], fileNameWithPath);
					
					Logger.log("recv filePath : " + filePath , "Verifications.java", "Verifications", null,Logger.INFO);
					
					docListMap.put("document", filePath);
				}

				recvUniqueDocList.add(docListMap);				
			}
			
			userDataListRespDTO.setHasNext("0");
			userDataListRespDTO.setResponseData(recvUniqueDocList);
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
	
	public UserDataListResponseDTO getDocumentRepositoryList(UserDataListRequestDTO remitAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();
		
		GroupCustomerRiskLimitController groupCustCntrl = new GroupCustomerRiskLimitController();
		
		ArrayList<Map<String,String>> uniqueDocList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		userDataListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		userDataListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		userDataListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		userDataListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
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
		String language = SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId());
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
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation

		try
		{
			result = groupCustCntrl.getDocumentRepositoryList(remitAPIReqDto.getGroupId(), remitAPIReqDto.getCategory(), "");
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getDocumentRepositoryList", "API_User.java","UserEP", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> docListMap = new HashMap<String, String>();
				
				docListMap.put("DocumentRepositoryCategory", temp[0]);
				docListMap.put("DocumentRepositoryName", temp[1]);
				docListMap.put("DocumentRepositoryFileContent",temp[2]);
				docListMap.put("DocumentRepositoryFileName",temp[3]);
				docListMap.put("DocumentRepositoryOrignalFileName",temp[4]);
				docListMap.put("displayOrder", ""+(i+1));	

				uniqueDocList.add(docListMap);				
			}
			
			userDataListRespDTO.setHasNext("0");
			userDataListRespDTO.setResponseData(uniqueDocList);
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

	public UserDocDetailsResponseDTO userDocUploadDetails(UserDocDetailsRequestDTO requestDto) throws Throwable {
		
		UserDocDetailsResponseDTO remitAPIRespDTO = new UserDocDetailsResponseDTO();
		
		GroupCustomerRiskLimitController groupCustCntrl = new GroupCustomerRiskLimitController();

		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("fileId", "fileId", requestDto.getFileId());
		siteValidation.checkSpaceValueEntered("fileId", "fileId", requestDto.getFileId());
		siteValidation.checkNumberValue("fileId", "fileId", requestDto.getFileId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verifications.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		String fileNameWithPath = EnvProperties.getValue("KYCDOCPATH");
		
		String filePath = "";
		try
		{
			if("ALN".equals(requestDto.getGroupId()))
			{
				filePath = groupCustCntrl.getFileFromDBToBase64ALN(requestDto.getGroupId(), requestDto.getFileId(), fileNameWithPath);
			}else {
				filePath = groupCustCntrl.getFileFromDBToBase64ALN(requestDto.getGroupId(), requestDto.getFileId(), fileNameWithPath);
			}
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getFileFromDBToBase64", "API_User.java","UserEP", t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		if(null != filePath && !"".equals(filePath))
		{
			remitAPIRespDTO.setDocument(filePath);
			remitAPIRespDTO.setMessage("success");
			remitAPIRespDTO.setStatus("S");
		}
		else
		{
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("No record found");
			remitAPIRespDTO.setStatus("F");
		}
			
		return remitAPIRespDTO;
	}
	
	public UserDocDetailsResponseDTO preUserDocUploadDetails(UserDocDetailsRequestDTO requestDto) throws Throwable {
		
		UserDocDetailsResponseDTO remitAPIRespDTO = new UserDocDetailsResponseDTO();
		
		GroupCustomerRiskLimitController groupCustCntrl = new GroupCustomerRiskLimitController();

		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		
		
		siteValidation.checkMandatoryTxtbox("fileId", "fileId", requestDto.getFileId());
		siteValidation.checkSpaceValueEntered("fileId", "fileId", requestDto.getFileId());
		siteValidation.checkNumberValue("fileId", "fileId", requestDto.getFileId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verifications.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		String fileNameWithPath = EnvProperties.getValue("KYCDOCPATH");
		
		String filePath = "";
		try
		{
			filePath = groupCustCntrl.getFileFromDBToBase64ALN(requestDto.getGroupId(), requestDto.getFileId(), fileNameWithPath);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getFileFromDBToBase64", "API_User.java","UserEP", t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		try
		{
			result = groupCustCntrl.getPreDocumentDataDetails(requestDto.getGroupId(), requestDto.getFileId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getPreDocumentDataDetails(", "API_User.java","UserEP", t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		if(null != filePath && !"".equals(filePath))
		{
			remitAPIRespDTO.setDocument(filePath);
			remitAPIRespDTO.setMessage("success");
			remitAPIRespDTO.setStatus("S");
			
			if(result != null && result.size() > 0)
			{	
				String [] temp	= (String [])result.get(0);	
				
				remitAPIRespDTO.setDocType(temp[0] == null ? "" : temp[0]);
				remitAPIRespDTO.setFileName(temp[1] == null ? "" : temp[1]);
			}
		}
		else
		{
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("No record found");
			remitAPIRespDTO.setStatus("F");
		}
			
		return remitAPIRespDTO;
	}
	
	public RemitAPIResponseDTO viaUserDocUplaod(ViAmericaUploadDocRequestDTO requestDto) throws Throwable{

		RemitAPIResponseDTO remitAPIRespDTO 		= new RemitAPIResponseDTO();		
		Map<String, String> viaMap					= new HashMap<String, String>();
		ViAmericaIntegrations viaIntg 				= new ViAmericaIntegrations();
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		ViAmericaRequestDTO viAmericaRequestDTO 	= new ViAmericaRequestDTO();
		ArrayList viaUserData 						= new ArrayList<>();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("imageToUpload", "imageToUpload", requestDto.getImageToUpload());
		siteValidation.checkSpaceValueEntered("imageToUpload", "imageToUpload", requestDto.getImageToUpload());
		
		if(null != requestDto.getIddoc() && !"".equals(requestDto.getIddoc()))
		{
			siteValidation.checkSpaceValueEntered("iddoc", "iddoc", requestDto.getIddoc());
			siteValidation.validateNumericOrAlphaNumeric("iddoc", "iddoc", requestDto.getIddoc(),3,20);
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
    	String mimeType = "",document = "";
		if(requestDto.getImageToUpload().indexOf("base64") > -1)
		{
			 mimeType = requestDto.getImageToUpload().substring(0,requestDto.getImageToUpload().indexOf(","));
    	
			 document = requestDto.getImageToUpload().substring(requestDto.getImageToUpload().indexOf(",")+1, requestDto.getImageToUpload().length());
		}
		else
		{
			document  = requestDto.getImageToUpload();
		}
		
    	byte[] fileData = org.apache.commons.codec.binary.Base64.decodeBase64(document.trim());
    	
		if(null == fileData)
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("invalid document");
			remitAPIRespDTO.setStatus("F");
			
			return remitAPIRespDTO;
		}
		
		try
		{
			viaUserData = viaQryCntrl.getSenderDetails(requestDto.getUserId(), requestDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: in calling getSenderDetails method for loginId : " + requestDto.getUserId(), "User.java", "VIA_UPDATE_SENDER_Service", t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		String isViaSignin = "", loginId = "", idSenderGlobal = "";
		
		if(viaUserData.size() > 0 && viaUserData != null)
		{
			for(int x = 0; x < viaUserData.size(); x++) // loop for row
			{
				String [] temp = (String [])viaUserData.get(x);
									
				isViaSignin		= temp[14]	== null ? "" :  temp[14];
				loginId			= temp[9]	== null ? "" :  temp[9];
				idSenderGlobal	= temp[16]	== null ? "" :  temp[16];
				viAmericaRequestDTO.setPassword(temp[10] == null ? "" :  temp[10]);
			}				
		}
		
		viAmericaRequestDTO.setEmailId(loginId);
		viAmericaRequestDTO.setDevicekey("123456");
		viAmericaRequestDTO.setGroupId(requestDto.getGroupId());
		viAmericaRequestDTO.setUserId(requestDto.getUserId());
		
		if("".equals(isViaSignin))
		{	
			//call via sign in api	
			Map <String, String> viaResMap = new HashMap<String, String>();

			try
			{			
				viaResMap = viaIntg.viaLogin(viAmericaRequestDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaGetRate for loginId : " + loginId, "API_Verification.java", "Verification", t, Logger.CRITICAL,requestDto.getGroupId());
			}

			Logger.log("\n Signin api response for loginId " + viAmericaRequestDTO.getEmailId() + " : " + viaResMap.toString(), "API_Verification.java", "Verification", null, Logger.INFO,requestDto.getGroupId());
			
			if(viaResMap != null && viaResMap.size() > 0)
			{
				if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
				{
					if("OTP Sent".equalsIgnoreCase((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message")))
					{
						remitAPIRespDTO.setStatus("S");
						remitAPIRespDTO.setMessage("OTP Sent");						
					}
					else
					{
						isViaSignin	= (String)viaResMap.get("id_token") == null ? "" : (String)viaResMap.get("id_token");
						idSenderGlobal = (String)viaResMap.get("idSenderGlobal") == null ? "" : (String)viaResMap.get("idSenderGlobal");
					}
				}
				else
				{
					remitAPIRespDTO.setStatus("F");
					remitAPIRespDTO.setMessage((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message"));
					remitAPIRespDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninFail_"+requestDto.getGroupId(),language));
					
					return remitAPIRespDTO;
				}
			}
			else
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));
				
				return remitAPIRespDTO;
			}
		}
		
		requestDto.setViaIdToken(isViaSignin);
		requestDto.setIdSenderGlobal(idSenderGlobal);
		requestDto.setUserId(requestDto.getUserId());
		requestDto.setLoginId(loginId);
		
		if(!"".equals(isViaSignin))
		{
			try 
			{
				viaMap = viaIntg.uploadDocumnet(requestDto);
			} 
			catch (Exception e) 
			{
				Logger.log("Error while calling uploadDocumnet : ", "API_Verification.java", "Verification", null, Logger.WARNING,requestDto.getGroupId());
			}
			
			if(null != viaMap && viaMap.size() > 0)
			{
				if("S".equals(viaMap.get("status") == null ? "" : viaMap.get("status")))
				{
					ArrayList kycData = new ArrayList();
					int updKycDetails = -1;
					
					RGUserController usrCntrl = new RGUserController();
					
					kycData.add(requestDto.getGroupId());	//0
					kycData.add(requestDto.getUserId()); 	//1
					kycData.add("JUMIOKYC");	//2
					kycData.add(""); 	//3
					kycData.add(""); 	//4
					kycData.add(""); 	//5
					kycData.add(""); 	//6
						
					try
					{
						updKycDetails  = usrCntrl.updateSenderKycDetails(kycData);
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in updateSenderKycDetails  ", "API_Verification.java","Verification", t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					remitAPIRespDTO.setMessage(viaMap.get("message") == null ? "Success" : viaMap.get("message"));
					remitAPIRespDTO.setStatus("S");
				}
				else
				{
					remitAPIRespDTO.setErrorMessage(viaMap.get("message") == null ? "" : viaMap.get("message"));
					remitAPIRespDTO.setStatus("F");
				}
			}
			else
			{
				remitAPIRespDTO.setErrorCode("9012");
				remitAPIRespDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaTechnicalError_"+requestDto.getGroupId(),language));
				remitAPIRespDTO.setStatus("F");
			}
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaTechnicalError_"+requestDto.getGroupId(),language));
			remitAPIRespDTO.setStatus("F");
		}	

		return remitAPIRespDTO;
	}
	
	public UserDocDetailsResponseDTO getUserDocDetailsUsingDocType(UserDocDetailsRequestDTO requestDto) throws Throwable {
		
		UserDocDetailsResponseDTO remitAPIRespDTO = new UserDocDetailsResponseDTO();
		
		GroupCustomerRiskLimitController groupCustCntrl = new GroupCustomerRiskLimitController();

		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("docType", "docType", requestDto.getDocType());
		siteValidation.checkSpaceValueEntered("docType", "docType", requestDto.getDocType());
		siteValidation.validateLength("docType", "docType", requestDto.getDocType(), 2, 10);

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verifications.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		String fileNameWithPath = EnvProperties.getValue("KYCDOCPATH");
		
		String fileData = "";
		try
		{
			ArrayList result = groupCustCntrl.getUploadDocumentDataDetailsByType(requestDto.getGroupId(), requestDto.getUserId(), requestDto.getDocType());
			if (result != null && result.size() > 0) {
				String[] temp = (String[]) result.get(0);
 
				String fieldId = temp[12]; // srduId
				
				remitAPIRespDTO.setDocType(temp[3]); // docType
				remitAPIRespDTO.setFileName(temp[7]); // fileName
				remitAPIRespDTO.setOriginalFileName(temp[17]); // originalFileName				

				fileData = groupCustCntrl.getFileFromDBToBase64ALN(requestDto.getGroupId(), fieldId, fileNameWithPath);
			}
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getFileFromDBToBase64", "API_User.java","UserEP", t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		if(null != fileData && !"".equals(fileData))
		{
			remitAPIRespDTO.setDocument(fileData);
			remitAPIRespDTO.setMessage("success");
			remitAPIRespDTO.setStatus("S");
		}
		else
		{
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("No record found");
			remitAPIRespDTO.setStatus("F");
		}
			
		return remitAPIRespDTO;
	}
	
	public RemitAPIResponseDTO recvDocUplaod(UserDocUploadDTO requestDto, String ipAddress) throws Throwable{

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		if(requestDto.getGroupId()!=null && !"ALN".equals(requestDto.getGroupId()) && !"WEBSITE".equalsIgnoreCase(requestDto.getSource()))
		{
			siteValidation.checkMandatoryTxtbox("docType", "docType", requestDto.getDocType());
			siteValidation.checkSpaceValueEntered("docType", "docType", requestDto.getDocType());
			siteValidation.checkStringValue("docType", "docType", requestDto.getDocType());
		
			siteValidation.checkMandatoryTxtbox("docName", "docName", requestDto.getDocName());
			siteValidation.checkSpaceValueEntered("docName", "docName", requestDto.getDocName());
		
			siteValidation.checkMandatoryTxtbox("docExtension", "docExtension", requestDto.getDocExtension());
			siteValidation.checkSpaceValueEntered("docExtension", "docExtension", requestDto.getDocExtension());
			siteValidation.validateNickName("docExtension", "docExtension", requestDto.getDocExtension());
			//siteValidation.checkMandatoryTxtbox("docSize", "docSize", requestDto.getDocSize());
		
			siteValidation.checkMandatoryTxtbox("document", "document", requestDto.getDocument());
			siteValidation.checkSpaceValueEntered("document", "document", requestDto.getDocument());
		}
		
		siteValidation.checkMandatoryTxtbox("recvNickName", "recvNickName", requestDto.getRecvNickName());
		siteValidation.checkSpaceValueEntered("recvNickName", "recvNickName", requestDto.getRecvNickName());
			
		Logger.log("\n 7750  getTxnRefNo : " + requestDto.getTxnRefNo() +" getAgencyId :"+requestDto.getAgencyId() , "API_Verifications.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
		if(requestDto.getGroupId()!=null && "ALN".equals(requestDto.getGroupId()))
		{
			if(requestDto.getDocType()!=null && !"".equals(requestDto.getDocType()) && !"RCP".equals(requestDto.getDocType()))
			{
				//siteValidation.checkMandatoryTxtbox("docIssueDate", "docIssueDate", requestDto.getDocIssueDate());
				if("AE".equals(requestDto.getRecvCountry()))
				{
				siteValidation.checkMandatoryTxtbox("docExpiryDate", "docExpiryDate", requestDto.getDocExpiryDate());
				siteValidation.checkMandatoryTxtbox("docIdOrigin", "docIdOrigin", requestDto.getDocIdOrigin());
				}
				//siteValidation.checkMandatoryTxtbox("docIdNumber", "docIdNumber", requestDto.getDocIdNumber());
				
				try {
					Logger.log("\n 7769 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "API_Transactions.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
					if(!"".equals(requestDto.getDocExpiryDate()) && null != requestDto.getDocExpiryDate())
					{
						siteValidation.validateLength("docExpiryDate", "docExpiryDate", requestDto.getDocExpiryDate(), 8 ,10);
						
						 try {
							 	DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
					            LocalDate.parse(requestDto.getDocExpiryDate(), DATE_FORMATTER); 
					        } catch (DateTimeParseException e) {
					        	Logger.log("\n 7777 getDocExpiryDate ", "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
					        	siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());					        	
					        }
						 Logger.log("\n 7781 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "API_Transactions.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
						 if (requestDto.getDocIssueDate() != null && !"".equals(requestDto.getDocIssueDate())) {
						 try {
							 	DateTimeFormatter DATE_FORMATTER2 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
					            LocalDate.parse(requestDto.getDocIssueDate(), DATE_FORMATTER2); 
					        } catch (DateTimeParseException e) {
					        	Logger.log("\n 7785 requestDto.getDocIssueDate() ", "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
					        	siteValidation.addErrorMessage("docIssueDate", "constraint.AssertValid.violated", "context", "docIssueDate", requestDto.getDocIssueDate());					        	
					        }
						 }
						 Logger.log("\n 7791 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "API_Transactions.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
						if(requestDto.getDocExpiryDate().indexOf("-") > -1)
						{
							String temp[] = requestDto.getDocExpiryDate().split("-", -1);
							if(temp.length > 2)
							{	
								siteValidation.validateDate("docExpiryDate", "docExpiryDate", "docExpiryDate", "docExpiryDate", "docExpiryMonth", "docExpiryYear", temp[2], temp[1], temp[0]);
							}
							else
							{
								siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());
							}
							
							Logger.log("\n 7804 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "API_Transactions.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
							//SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");							
							//String nowDate =  sdf2.format(new java.util.Date());
							String docIssueDate = requestDto.getDocIssueDate();
							RGUtil rgUtil = new RGUtil();
							
							if (docIssueDate != null && !"".equals(docIssueDate)) {
								int calDiffValue = rgUtil.calculateDaysDifference(docIssueDate,requestDto.getDocExpiryDate(), "yyyy-MM-dd", requestDto.getGroupId());

								if (calDiffValue < 1) {
									siteValidation.addErrorMessage("docExpiryDate", "docExpiryDate should be greater than docIssueDate.","context", "docExpiryDate", requestDto.getDocExpiryDate());
								}
							}
							Logger.log("\n 7871 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "API_Transactions.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
						}
						else
						{
							Logger.log("\n 7821 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "API_Transactions.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
							siteValidation.addErrorMessage("docExpiryDate", "constraint.AssertValid.violated", "context", "docExpiryDate", requestDto.getDocExpiryDate());
						}
					}
					
				} catch (Throwable t) {
					Logger.log("\n 9061 getDocExpiryDate ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}	
				Logger.log("\n 7829 In getTransactionLookupListV2: getDocExpiryDate " + requestDto.getDocExpiryDate() +" getDocIssueDate :"+requestDto.getDocIssueDate() , "API_Transactions.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
			}
			Logger.log("\n 7760  getTxnRefNo : " + requestDto.getTxnRefNo() +" getAgencyId :"+requestDto.getAgencyId() , "API_Verifications.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
			
			
			if (!"ALN".equals(requestDto.getGroupId()) && !"WEBSITE".equalsIgnoreCase(requestDto.getSource())) {
				siteValidation.checkMandatoryTxtbox("TxnRefNo", "TxnRefNo", requestDto.getTxnRefNo());
				siteValidation.validateLength("TxnRefNo", "TxnRefNo", requestDto.getTxnRefNo(), 14, 14);
			
				siteValidation.checkMandatoryTxtbox("AgencyToken", "AgencyToken", requestDto.getAgencyToken());
				siteValidation.validateLength("AgencyToken", "AgencyToken", requestDto.getAgencyToken(), 1, 50);
			}
			
			siteValidation.checkMandatoryTxtbox("AgencyId", "AgencyId", requestDto.getAgencyId());
			siteValidation.validateLength("AgencyId", "AgencyId", requestDto.getAgencyId(), 1, 50);

			Logger.log("In getTransactionLookupListV2: 555 " + requestDto.getTxnRefNo() +" getAgencyId :"+requestDto.getAgencyId() , "API_Transactions.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
			
			Logger.log("\n 7771  getTxnRefNo : " + requestDto.getTxnRefNo() +" getAgencyToken :"+requestDto.getAgencyToken() , "API_Verifications.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
		}
		String source=(requestDto.getSource() == null ? "" : requestDto.getSource());
		Logger.log("\n 7856  getSource : " + source, "API_Verifications.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		Logger.log("\n 7885  Before First TRY-CATCH : " , "API_Verifications.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
	
		
		if ("ALN".equals(requestDto.getGroupId()) && !"WEBSITE".equalsIgnoreCase(source) && source == null) {
			AlfaNowIntegrations alfanowIntegrationCntrl = new AlfaNowIntegrations();
			try {
				String availableRGTN = "";
				ArrayList resultAgencyTokan = new ArrayList();
				ArrayList resultAgencyAllowedIPListConf = new ArrayList();
				ArrayList txnRefInfo6 = new ArrayList();
				ArrayList<String[]> payoutCurrencyConfData = new ArrayList<String[]>();
				ArrayList getTxnDetailsLst = new ArrayList();
				RGUserController usrCntrl = new RGUserController();
				TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
				
				int txnStatus = 0;
				String agencyToken = "", allowedIPListConfigured = "", allowedIPListConfiguredFlag = "N", requestHeaderIPAddress = "";
				String isAnywherePayout = "", branchId = "", resBranchId = "", recvAgencyId = "", tellerBranchCountry = "", receiveModeCode = "", recvBranchId = "";
				String dateDiff = "", statusCode1 = "";
				String actPaidAgencyId = "", actPaidBranchId = "";
				String mobileCountryCode = "", recvMobileNo_verf_minLen = "", recvMobileNo_verf_maxLen = "", recvMobileNo_verf = "", txnRecvAgencyId = "", txnRecvCountryCode = "";

				availableRGTN = alfanowIntegrationCntrl.getRgtnFromTxnRefNo(requestDto.getGroupId(), requestDto.getTxnRefNo());
				Logger.log("\n 7809 getDisbursementPayoutDetails3  \n getRgtnFromTxnRefNo : isTxnAvailable - " + availableRGTN, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());

				if (availableRGTN != null && !"".equals(availableRGTN)) {
					Logger.log("\n 7812 getDisbursementPayoutDetails3  \n getRgtnFromTxnRefNo : isTxnAvailable - " + availableRGTN, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());

					try {
						resultAgencyTokan = usrCntrl.getAgencyToken(requestDto.getGroupId(), requestDto.getAgencyToken(), requestDto.getAgencyId());
						Logger.log("\n 7821 getAgencyToken :: requestDto.getAgencyToken() : " + requestDto.getAgencyToken() + " requestDto.getAgencyId(): " + requestDto.getAgencyId() + " resultAgencyTokan.size(): " + resultAgencyTokan.size(), "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
						if (resultAgencyTokan != null && resultAgencyTokan.size() > 0) {
							String[] temp = (String[]) resultAgencyTokan.get(0);
							agencyToken = temp[1] == null ? "" : temp[1];
						}
					} catch (Throwable t) {
						Logger.log("\n 9061 getAgencyTokan ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
					}

					ArrayList getTxnDetailsLst4 = new ArrayList();
					try {
						getTxnDetailsLst4 = alfanowIntegrationCntrl.getCheckReqAgencyCountryCodeAndTxnRecvCountryCode( requestDto.getTxnRefNo(), requestDto.getGroupId(), requestDto.getAgencyId());
						Logger.log("\n 7839 getCheckReqAgencyCountryCodeAndTxnRecvCountryCode  \n getTxnDetailsLst4 : " + getTxnDetailsLst4.size(), "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());

					} catch (Throwable t) {
						Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					ArrayList getTxnDetailsLst7 = new ArrayList();
					try {
						getTxnDetailsLst7 = alfanowIntegrationCntrl.getCheckReqRecvNickNameAndTxnRecvNickName( requestDto.getTxnRefNo(), requestDto.getGroupId(), requestDto.getRecvNickName());
						Logger.log("\n 7856 getCheckReqAgencyCountryCodeAndTxnRecvCountryCode  \n getTxnDetailsLst7 : " + getTxnDetailsLst7.size() + " getRecvNickName: " + requestDto.getRecvNickName() , "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());

					} catch (Throwable t) {
						Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());
					}

					/*try {
						// x-forwarded-for , X-Forwarded-For, User-Agent
						Enumeration<String> headerNames = httpServletRequest.getHeaderNames();

						while (headerNames.hasMoreElements()) {
							String key = (String) headerNames.nextElement();
							String value = httpServletRequest.getHeader(key);
							if (key.equalsIgnoreCase("x-forwarded-for")) {
								requestHeaderIPAddress = httpServletRequest.getHeader(key);
							} else if (key.equalsIgnoreCase("True-Client-IP")) {
								requestHeaderIPAddress = httpServletRequest.getHeader(key);
							}
						}
						Logger.log("\n 7860 requestHeaderIPAddress : " + requestHeaderIPAddress, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());

						if (requestHeaderIPAddress == null || requestHeaderIPAddress.isEmpty()) {
							requestHeaderIPAddress = httpServletRequest.getRemoteAddr();
						}
					} catch (Throwable t) {
						Logger.log("\n 7868 error in getting headers ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
					}*/
					requestHeaderIPAddress = ipAddress;
					Logger.log("\n 7870 requestHeaderIPAddress : " + requestHeaderIPAddress, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());

					try {
						resultAgencyAllowedIPListConf = usrCntrl.getAgencyAllowedIPListConf(requestDto.getGroupId(), requestDto.getAgencyToken(), requestDto.getAgencyId());

						if (resultAgencyAllowedIPListConf != null && resultAgencyAllowedIPListConf.size() > 0) {
							String[] temp = (String[]) resultAgencyAllowedIPListConf.get(0);
							allowedIPListConfigured = temp[3];
						}

						// if(allowedIPListConfigured != null && !"".equals(allowedIPListConfigured) && allowedIPListConfigured.indexOf(","+requestHeaderIPAddress+",") >= 0) {
						// allowedIPListConfiguredFlag = "Y";
						// }
						Logger.log("\n 7884 requestHeaderIPAddress : " + requestHeaderIPAddress + " allowedIPListConfigured: " + allowedIPListConfigured, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
						if (allowedIPListConfigured == null || allowedIPListConfigured.isEmpty() || (allowedIPListConfigured.contains(requestHeaderIPAddress))) {
							allowedIPListConfiguredFlag = "Y";
						} else {
							allowedIPListConfiguredFlag = "N";
						}

					} catch (Throwable t) {
						Logger.log("\n 7892 getAgencyAllowedIPListConf. ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
					}

					Logger.log("\n 7895 requestHeaderIPAddress : " + requestHeaderIPAddress + " allowedIPListConfigured: " + allowedIPListConfigured, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
					/*
					try {
						getTxnDetailsLst = alfanowIntegrationCntrl.getDisbursementPayoutDetails4(requestDto.getTxnRefNo(), requestDto.getGroupId());
						Logger.log("\n 7899 getDisbursementPayoutDetails3  \n getTxnDetailsLst : " + getTxnDetailsLst.size(), "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());

						if (getTxnDetailsLst != null && getTxnDetailsLst.size() > 0) {
							String[] temp3 = (String[]) getTxnDetailsLst.get(0);
							txnStatus = temp3[0] == null ? 0 : Integer.parseInt(temp3[0]);
						}
					} catch (Throwable t) {
						Logger.log("\n 7906 Error in updateDisbursementPayoutStatus", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
					}
					*/
					
					try {

						txnRefInfo6 = alfanowIntegrationCntrl.getDisbursementPayoutDetails(requestDto.getTxnRefNo(), requestDto.getGroupId(), "");
						Logger.log("\n 7912 txnRefInfo6.size : " + txnRefInfo6.size(), "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());

						if (txnRefInfo6 != null && txnRefInfo6.size() > 0) {
							String[] temp6 = (String[]) txnRefInfo6.get(0);

							dateDiff = temp6[40] == null ? "" : temp6[40];
							actPaidAgencyId = temp6[52] == null ? "" : temp6[52];
							txnRecvAgencyId = temp6[52] == null ? "" : temp6[52];
							mobileCountryCode = temp6[10] == null ? "" : temp6[10];
							// rgtn = temp[29] == null ? "" : temp[29];
							statusCode1 = temp6[31] == null ? "" : temp6[31];
							txnRecvCountryCode = temp6[24] == null ? "" : temp6[24];

						}
					} catch (Throwable t) {
						Logger.log("\n 7927 Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());
					}

					ArrayList alRecvResult = new ArrayList();
					try {						
						alRecvResult = alfanowIntegrationCntrl.getTellerBranchDtls(requestDto.getGroupId(), requestDto.getUserId());
						Logger.log("\n 7933 alRecvResult " + alRecvResult.size(), "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());

						if (null != alRecvResult && alRecvResult.size() > 0) {
							String temp1[] = (String[]) alRecvResult.get(0);
							recvAgencyId = temp1[0] == null ? "" : temp1[0];
							recvBranchId = temp1[1] == null ? "" : temp1[1];
						//	tellerBranchCountry = temp1[4] == null ? "" : temp1[4];
						//	isAnywherePayout = temp1[7] == null ? "" : temp1[7];
						}

						Logger.log("\n 7943 recvAgencyId :" + recvAgencyId + " recvBranchId : " + recvBranchId + " recvAgencyId: " + recvAgencyId , "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
					} catch (Throwable t) {
						Logger.log("\n 7945 Error while getTellerBranchDtls", "API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					try
					{
						payoutCurrencyConfData = txnQueryCntrl.getPayoutCurrencyConfigured(requestDto.getTxnRefNo(), requestDto.getGroupId());
						Logger.log( "\n 7952 rgtnData: " + payoutCurrencyConfData , "API_Verifications.java", "Verifications", null, Logger.INFO,requestDto.getGroupId());
					}
					catch(Throwable t)
					{	
						Logger.log("\n 7956 ERROR: getPayoutCurrencyConfigured By getRGTN() for rgtn : " + requestDto.getTxnRefNo(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL,requestDto.getGroupId());
					}
					
					Logger.log( "\n 7972 agencyToken: " + agencyToken + " allowedIPListConfiguredFlag: "+ allowedIPListConfiguredFlag + " getTxnDetailsLst4.size(): " + getTxnDetailsLst4.size() + " getTxnDetailsLst7.size() :" + getTxnDetailsLst7.size() + " payoutCurrencyConfData.size() : " + payoutCurrencyConfData.size() , "API_Verifications.java", "Verifications", null, Logger.INFO,requestDto.getGroupId());
					
					if (getTxnDetailsLst4 != null && getTxnDetailsLst4.size() > 0) { // isReqAgencyCountryCodeAndTxnRecvCountryCodeFlag 
					if (agencyToken != null && !agencyToken.equals("")) {
						if (allowedIPListConfiguredFlag != null && allowedIPListConfiguredFlag.equals("Y")) {
							//if (("N".equals(isAnywherePayout) && (txnRecvAgencyId).equals(recvAgencyId)) || ("Y".equals(isAnywherePayout))) {
							if (alRecvResult != null && alRecvResult.size() > 0) {	//to check userId is mapped to agencyuser
								
									if (getTxnDetailsLst7 != null && getTxnDetailsLst7.size() > 0) { // getCheckReqRecvNickNameAndTxnRecvNickName 
									//if (402 == txnStatus) {	
									if(payoutCurrencyConfData != null && payoutCurrencyConfData.size() > 0)
									{
										Logger.log("\n 7977 0000 ALL Validations Passed. ", "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
									
									}else
									{
										remitAPIRespDTO.setErrorCode("40374");
										remitAPIRespDTO.setErrorMessage("Access denied. The requested payout currency is not configured for this agent.");
										remitAPIRespDTO.setStatus("F");
										return remitAPIRespDTO;
									}
									//} else {
									//	remitAPIRespDTO.setStatus("F");
									//	if (205 == txnStatus) {
									//		remitAPIRespDTO.setErrorCode("40345");
									//		remitAPIRespDTO.setErrorMessage( "Transaction is in Stale. Contact AlfaNow Support.");
									//	} else {
									//		remitAPIRespDTO.setErrorCode("40344");
									//		remitAPIRespDTO.setErrorMessage("Transaction Not Eligible for Payout.");
									//	}
									//return remitAPIRespDTO;
									//}
								} else {
									remitAPIRespDTO.setErrorCode("40346");
									remitAPIRespDTO.setErrorMessage("You are not authorized to confirm the transaction, please contact AlfaNow Support.");
									remitAPIRespDTO.setStatus("F");
									return remitAPIRespDTO;
								}
								} else {
									remitAPIRespDTO.setErrorCode("40346");
									remitAPIRespDTO.setErrorMessage("You are not authorized to confirm the transaction, please contact AlfaNow Support.");
									remitAPIRespDTO.setStatus("F");
									return remitAPIRespDTO;
								}
							
						} else {
							remitAPIRespDTO.setStatus("F");
							remitAPIRespDTO.setErrorCode("40343");
							remitAPIRespDTO.setErrorMessage("Invalid agency IPAddress.");
							return remitAPIRespDTO;
						}
					} else {
						remitAPIRespDTO.setStatus("F");
						remitAPIRespDTO.setErrorCode("9005");
						remitAPIRespDTO.setErrorMessage("Invalid agency token");
						return remitAPIRespDTO;
					}
					} else {
						remitAPIRespDTO.setErrorCode("40346");
						remitAPIRespDTO.setErrorMessage("You are not authorized to confirm the transaction, please contact AlfaNow Support.");
						remitAPIRespDTO.setStatus("F");
						return remitAPIRespDTO;
					}	

				} else {
					Logger.log("\n 7985 getDisbursementPayoutDetails3  \n getRgtnFromTxnRefNo : isTxnAvailable - " + availableRGTN, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
					remitAPIRespDTO.setErrorCode("4003");
					remitAPIRespDTO.setErrorMessage("No records found.");
					remitAPIRespDTO.setStatus("F");
					return remitAPIRespDTO;
				}

			} catch (Throwable t) {
				Logger.log("\n 7993 Error in updateDisbursementPayoutStatus in getRgtnFromTxnRefNo", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
		}
		
		Logger.log("\n 8129  After Successfull First TRY-CATCH : " , "API_Verifications.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
		
		String mimeType = "", document = "";
		if (!"WEBSITE".equalsIgnoreCase(source) && source == null) {
			if (requestDto.getDocument().indexOf("base64") > -1) {
				mimeType = requestDto.getDocument().substring(0, requestDto.getDocument().indexOf(","));

				document = requestDto.getDocument().substring(requestDto.getDocument().indexOf(",") + 1,
						requestDto.getDocument().length());
			} else {
				document = requestDto.getDocument();
			}
		}
    	byte[] fileData = org.apache.commons.codec.binary.Base64.decodeBase64(document.trim());
    	Logger.log("\n 8144  Before IF BLOCK : " , "API_Verifications.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
		if(null == fileData && !"WEBSITE".equalsIgnoreCase(source) && source == null)
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("invalid document");
			remitAPIRespDTO.setStatus("F");			
			return remitAPIRespDTO;
		}
		//insert into sender risk doc uplaod
		Logger.log("\n 8144  AFTER IF BLOCK Success : " , "API_Verifications.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
		ArrayList addData = new ArrayList();

		addData.add(requestDto.getGroupId());//0
		addData.add(requestDto.getUserId());		//1
		
		if(!"ALN".equals(requestDto.getGroupId()))
			addData.add(requestDto.getUserId());	    //2

		if(requestDto.getAgentId()!=null && !"".equals(requestDto.getAgentId()))
		{ 
			addData.add(requestDto.getAgentId());//2
			
		}
		else {
			addData.add(requestDto.getUserId());	    //2
			
		}
		
		addData.add(requestDto.getDocType());		//3
		addData.add("U");						    //4
		addData.add("N");						    //5	- Mail to Sender
		addData.add("N");						    //6	- Mail to CS
		addData.add("document");					//7
		if(requestDto.getAgentId()!=null && !"".equals(requestDto.getAgentId()))
		{ 
			addData.add(requestDto.getAgentId());//8 - Added for same uploadBy
			
		}
		else {
			addData.add(requestDto.getUserId());		//8 - Added for same uploadBy
			
		}
		
	
		addData.add(requestDto.getRecvNickName());//9 - RecvNickName
		addData.add("");//10
		
		
		DateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmssS");
		String strFileName = df.format(new java.util.Date());
		strFileName  = strFileName + "_" + requestDto.getUserId() + "_" + requestDto.getDocType() + "."+ requestDto.getDocExtension();

		addData.add(strFileName.trim());//11
		addData.add("D");//12 save file type
		addData.add(fileData); //13 file byte array
		addData.add(mimeType); //14 mimeType
		addData.add(requestDto.getDocIssueDate()); //15 DocIssueDate
		addData.add(requestDto.getDocExpiryDate()); //16 DocExpiryDate
		addData.add(requestDto.getDocIdOrigin()); //17 DocIdOrigin
		addData.add(requestDto.getDocIdNumber()); //18 DocIdNumber
		addData.add(requestDto.getDocName()); //19 original file name
		addData.add("0"); //20  rgtn passed as hardcoded
		
		Logger.log("\n 7793 addData :" + addData, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
		
		com.api.remitGuru.web.controller.GroupCustomerRiskLimitController groupCustCntrl = new com.api.remitGuru.web.controller.GroupCustomerRiskLimitController();

		if (!"WEBSITE".equalsIgnoreCase(source) && source == null) 
		{
			try
			{
				if(true) { //Check flag from properties to enable saving to file system
				
				//String raw = requestDto.getDocument();
					byte[] decodedBytes = Base64.getDecoder().decode(document.trim().getBytes(StandardCharsets.UTF_8));
					try(OutputStream fileWriter = new FileOutputStream(
							EnvProperties.getValue("KYCDOCPATH") + "riskDocUpload/"+strFileName.trim())){				
					
						//Auto-Closable
						fileWriter.write(decodedBytes);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDocumentData storing data loginId : " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			try
			{
				Logger.log("\n 7818 recvDocUplaod inside mimeType check" +mimeType, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
				
				File file = new File(EnvProperties.getValue("KYCDOCPATH") + "riskDocUpload/"+strFileName.trim()) ;
				
				mimeType = "Undefined";
				try
				{
					mimeType = net.sf.jmimemagic.Magic.getMagicMatch(file, false).getMimeType();
				}
				catch(Throwable t)
				{
					Logger.log("Some error occured while executing getMagicMatch : "+t, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				String[] bits = mimeType.split("/");
				mimeType = bits[bits.length-1];
				
				mimeType = mimeType.toLowerCase().trim();
	
				Logger.log("\n 7837 recvDocUplaod mimeType mimeType :" +mimeType, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
				
				//if((mimeType.contains("jpeg") || mimeType.contains("png") || mimeType.contains("pdf") || mimeType.contains("jpg") ||  mimeType.contains("tif") ||  mimeType.contains("tiff") ||  mimeType.contains("msg")  ||  mimeType.contains("eml")))
				if((mimeType.contains("jpeg") || mimeType.contains("png") || mimeType.contains("pdf") || mimeType.contains("jpg")))
				{
					
				}
				else
				{
					boolean fileDelete = file.delete();
					if(fileDelete)
					{
						Logger.log("8253 file validation, file deleted successfully fileName : " + mimeType + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
					}
					else
					{
						Logger.log("8257 file validation, file not deleted fileName : " + mimeType + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					remitAPIRespDTO.setErrorCode("9013");
					//remitAPIRespDTO.setErrorMessage("file uploading failed");
					remitAPIRespDTO.setErrorMessage("Invalid File Format");
					remitAPIRespDTO.setStatus("F");
					return remitAPIRespDTO;
				}
				
				Logger.log("\n 7861 recvDocUplaod end mimeType check : " +mimeType + "\n file.length() : " + file.length() , "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
				
				final long MAX_SIZE = 5 * 1024 * 1024; // 5MB in bytes
		        if (file.length() > MAX_SIZE) {
		        	Logger.log("\n 8192 recvDocUplaod MAX_SIZE : " + MAX_SIZE + "\n file.length() : " + file.length() , "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
		            remitAPIRespDTO.setErrorCode("9013");
					remitAPIRespDTO.setErrorMessage("File size exceeds.");
					remitAPIRespDTO.setStatus("F");
					return remitAPIRespDTO;
		        }
			}
			catch(Throwable t)
			{
				Logger.log("Error in doc entention check 2 loginId : " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
		}
		Logger.log("\n 8295  AFTER SECOND TRY-CATCH Block Success : " , "API_Verifications.java","Verifications", null, Logger.INFO,requestDto.getGroupId());
		int insResult = -1;
		
		DocUploadFileResDTO docFileAPIRespDTO = new DocUploadFileResDTO();
		ArrayList<String[]> getUploadDocumentData = new ArrayList<String[]>();
		
		try
		{
			insResult = groupCustCntrl.insertRecvDocumentData(addData);	// groupCustCntrl
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDocumentData loginId : " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		Logger.log("\n 7882 addData : " + addData + " insResult: " + insResult, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
	
		if(insResult != -1 )
		{
			try
			{
				getUploadDocumentData  = groupCustCntrl.getRecvUploadDocumentData(requestDto.getGroupId(), requestDto.getUserId(), requestDto.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in getUploadDocumentData  ", "API_User.java","UserEP", t, Logger.CRITICAL, requestDto.getGroupId());
			}

			String fileName = "", createdBy = "";
			
			if (getUploadDocumentData != null && getUploadDocumentData.size() > 0)
			{	
				String [] temp	= (String [])getUploadDocumentData.get(0);
				
				fileName 	= temp[7] == null ? "" : temp[7];
				createdBy 	= temp[5] == null ? "" : temp[5];
				
				docFileAPIRespDTO.setFileName(fileName == null ? "" : fileName);
			}	
			
			if("CPP".equalsIgnoreCase(requestDto.getDocType() == null ? "" : requestDto.getDocType()) && ("IFR".equals(requestDto.getGroupId() == null ? "" :requestDto.getGroupId()) || "RRR".equals(requestDto.getGroupId() == null ? "" :requestDto.getGroupId())))
				remitAPIRespDTO.setMessage("Success~"+fileName);
			else
				remitAPIRespDTO.setMessage("Success");
			
			remitAPIRespDTO.setStatus("S");
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("file uploading failed");
			remitAPIRespDTO.setStatus("F");
		}

		return remitAPIRespDTO;
	}
	
	public RemitAPIResponseDTO updateSofortDetails(SofotDetailsRequestDTO remitAPIReqDto) throws Throwable{
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		RGUserController rgUserCntrl = new RGUserController();
	
		remitAPIRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		int updResult = -1;
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("transactionId", "label.common.transactionId", remitAPIReqDto.getTransactionId());
		
		siteValidation.checkMandatoryTxtbox("tranStatus", "label.common.tranStatus", remitAPIReqDto.getTranStatus());		
		
		siteValidation.checkMandatoryTxtbox("reason", "label.common.reason", remitAPIReqDto.getReason());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId());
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
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		  
		ArrayList sofortData = new ArrayList();
		
		sofortData.add(remitAPIReqDto.getGroupId());	//0	
		sofortData.add(remitAPIReqDto.getTranStatus());	//1	
		sofortData.add(remitAPIReqDto.getReason());	//2	
		sofortData.add(remitAPIReqDto.getTransactionId()); 	//3 
		
		try 
		{
			updResult  = rgUserCntrl.updateSofortData(sofortData);
		} 
		catch (Throwable t) {
			Logger.log("Error in upadate Sofort Data ", "User.java", "UserEP", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}
		
		if(updResult == -9)
		{
			remitAPIRespDTO.setErrorCode("4094");
			remitAPIRespDTO.setErrorMessage("Error while updating Sofort");
			remitAPIRespDTO.setStatus("F");
		}
		else
		{
			if(updResult == -1)
			{
				remitAPIRespDTO.setErrorCode("4032");
				remitAPIRespDTO.setErrorMessage("Error while updating Sofort");
				remitAPIRespDTO.setStatus("F");
			}
			else
			{
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setMessage("Sofort Data Updated Successfully");		
			}
		}
		
		return remitAPIRespDTO;
	}
	
	public RemitAPIResponseDTO invoiceDocUplaod(UserDocUploadDTO requestDto) throws Throwable{

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("docType", "docType", requestDto.getDocType());
		siteValidation.checkSpaceValueEntered("docType", "docType", requestDto.getDocType());
		
		siteValidation.checkStringValue("docType", "docType", requestDto.getDocType());
		
		siteValidation.checkMandatoryTxtbox("docName", "docName", requestDto.getDocName());
		siteValidation.checkSpaceValueEntered("docName", "docName", requestDto.getDocName());
		
		siteValidation.checkMandatoryTxtbox("docExtension", "docExtension", requestDto.getDocExtension());
		siteValidation.checkSpaceValueEntered("docExtension", "docExtension", requestDto.getDocExtension());
		siteValidation.validateNickName("docExtension", "docExtension", requestDto.getDocExtension());
		//siteValidation.checkMandatoryTxtbox("docSize", "docSize", requestDto.getDocSize());
		
		siteValidation.checkMandatoryTxtbox("document", "document", requestDto.getDocument());
		siteValidation.checkSpaceValueEntered("document", "document", requestDto.getDocument());
		
		siteValidation.checkMandatoryTxtbox("invoiceId", "invoiceId", requestDto.getInvoiceId());
		siteValidation.checkNumberValue("invoiceId", "invoiceId", requestDto.getInvoiceId());		
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
    	String mimeType = "",document = "";
		if(requestDto.getDocument().indexOf("base64") > -1)
		{
			 mimeType = requestDto.getDocument().substring(0,requestDto.getDocument().indexOf(","));
    	
			 document = requestDto.getDocument().substring(requestDto.getDocument().indexOf(",")+1, requestDto.getDocument().length());
		}
		else
		{
			document  = requestDto.getDocument();
		}
		
    	byte[] fileData = org.apache.commons.codec.binary.Base64.decodeBase64(document.trim());
    	
		if(null == fileData)
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("invalid document");
			remitAPIRespDTO.setStatus("F");
			
			return remitAPIRespDTO;
		}
		//insert into invoice doc uplaod
		
		ArrayList addData = new ArrayList();

		addData.add(requestDto.getGroupId());//0
		addData.add(requestDto.getUserId());		//1
		addData.add(requestDto.getUserId());	    //2
		addData.add(requestDto.getDocType());		//3
		addData.add("U");						    //4
		addData.add("N");						    //5	- Mail to Sender
		addData.add("N");						    //6	- Mail to CS
		addData.add("document");					//7
		addData.add(requestDto.getUserId());		//8 - Added for same uploadBy		
		addData.add("");// 9
		addData.add("");//10		
		
		DateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmssS");
		String strFileName = df.format(new java.util.Date());
		strFileName  = strFileName + "_" + requestDto.getUserId() + "_" + requestDto.getDocType() + "."+ requestDto.getDocExtension();

		addData.add(strFileName.trim());//11
		addData.add("D");//12 save file type
		addData.add(fileData); //13 file byte array
		addData.add(mimeType); //14 mimeType
		addData.add(requestDto.getDocIssueDate()); //15 DocIssueDate
		addData.add(requestDto.getDocExpiryDate()); //16 DocExpiryDate
		addData.add(requestDto.getDocIdOrigin()); //17 DocIdOrigin
		addData.add(requestDto.getDocIdNumber()); //18 DocIdNumber
		addData.add(requestDto.getDocName()); //19 original file name
		addData.add(requestDto.getInvoiceId());//20 //Invoice Id
		com.api.remitGuru.web.controller.GroupCustomerRiskLimitController groupCustCntrl = new com.api.remitGuru.web.controller.GroupCustomerRiskLimitController();

		try
		{
			if(true) { //Check flag from properties to enable saving to file system
			
//			String raw = requestDto.getDocument();
			byte[] decodedBytes = Base64.getDecoder().decode(document.trim().getBytes(StandardCharsets.UTF_8));
				try(OutputStream fileWriter = new FileOutputStream(
						EnvProperties.getValue("KYCDOCPATH") + "riskDocUpload/"+strFileName.trim())){				
				
					//Auto-Closable
					fileWriter.write(decodedBytes);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDocumentData storing data loginId : " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		try
		{
			Logger.log("invoiceDocUplaod inside mimeType check" +mimeType, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
			
			File file = new File(EnvProperties.getValue("KYCDOCPATH") + "riskDocUpload/"+strFileName.trim()) ;
			
			mimeType = "Undefined";
			try
			{
				mimeType = net.sf.jmimemagic.Magic.getMagicMatch(file, false).getMimeType();
			}
			catch(Throwable t)
			{
				Logger.log("Some error occured while executing getMagicMatch : "+t, "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			String[] bits = mimeType.split("/");
			mimeType = bits[bits.length-1];
			
			mimeType = mimeType.toLowerCase().trim();

			Logger.log("invoiceDocUplaod mimeType mimeType :" +mimeType, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
			
			if((mimeType.contains("jpeg") || mimeType.contains("png") || mimeType.contains("pdf") || mimeType.contains("jpg") ||  mimeType.contains("tif") ||  mimeType.contains("tiff") ||  mimeType.contains("msg")  ||  mimeType.contains("eml")))
			{
				
			}
			else
			{
				boolean fileDelete = file.delete();
				if(fileDelete)
				{
					Logger.log("8610 file validation, file deleted successfully fileName : " + mimeType + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
				}
				else
				{
					Logger.log("8614 file validation, file not deleted fileName : " + mimeType + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "Verifications", null, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				remitAPIRespDTO.setErrorCode("9013");
				remitAPIRespDTO.setErrorMessage("file uploading failed");
				remitAPIRespDTO.setStatus("F");
				return remitAPIRespDTO;
			}
			
			Logger.log("invoiceDocUplaod end mimeType check : " +mimeType, "API_Verifications.java", "Verifications", null, Logger.DEBUG, requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in doc entention check 3 loginId : " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		int insResult = -1;
		
		DocUploadFileResDTO docFileAPIRespDTO = new DocUploadFileResDTO();
		ArrayList<String[]> getUploadDocumentData = new ArrayList<String[]>();
		
		try
		{
			insResult = groupCustCntrl.insertInvoiceDocumentData(addData);	// groupCustCntrl
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertInvoiceDocumentData loginId : " + requestDto.getUserId(), "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
	
		if(insResult != -1 )
		{
			try
			{
				getUploadDocumentData  = groupCustCntrl.getInvoiceUploadDocumentData(requestDto.getGroupId(), requestDto.getUserId(), requestDto.getInvoiceId());
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in getInvoiceUploadDocumentData  ", "API_User.java","UserEP", t, Logger.CRITICAL, requestDto.getGroupId());
			}

			String fileName = "", createdBy = "";
			
			if (getUploadDocumentData != null && getUploadDocumentData.size() > 0)
			{	
				String [] temp	= (String [])getUploadDocumentData.get(0);
				
				fileName 	= temp[7] == null ? "" : temp[7];
				createdBy 	= temp[5] == null ? "" : temp[5];
				
				docFileAPIRespDTO.setFileName(fileName == null ? "" : fileName);
			}	
			
			if("CPP".equalsIgnoreCase(requestDto.getDocType() == null ? "" : requestDto.getDocType()) && ("IFR".equals(requestDto.getGroupId() == null ? "" :requestDto.getGroupId()) || "RRR".equals(requestDto.getGroupId() == null ? "" :requestDto.getGroupId())))
				remitAPIRespDTO.setMessage("Success~"+fileName);
			else
				remitAPIRespDTO.setMessage("Success");
			
			remitAPIRespDTO.setStatus("S");
		}
		else
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("file uploading failed");
			remitAPIRespDTO.setStatus("F");
		}

		return remitAPIRespDTO;
	}
	
	public UserDataListResponseDTO getInvoiceDocUploadLists(UserDataListRequestDTO remitAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();
		
		GroupCustomerRiskLimitController groupCustCntrl = new GroupCustomerRiskLimitController();
		
		ArrayList<Map<String,String>> uniqueDocList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		userDataListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		userDataListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		userDataListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		userDataListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");	
		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("invoiceId", "invoiceId", remitAPIReqDto.getInvoiceId());
		siteValidation.checkNumberValue("invoiceId", "invoiceId", remitAPIReqDto.getInvoiceId());
			
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId());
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
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation

		try
		{
			result = groupCustCntrl.getInvoiceUploadDocumentData(remitAPIReqDto.getGroupId(), remitAPIReqDto.getUserId(),remitAPIReqDto.getInvoiceId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getDocList", "API_User.java","UserEP", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> docListMap = new HashMap<String, String>();
				
				docListMap.put("docType", temp[3]);
				docListMap.put("fileName", temp[7]);
				docListMap.put("fileId",temp[14]);
				docListMap.put("docName",temp[15]);
				docListMap.put("docIdNumber",temp[16]);
				docListMap.put("expiryDate",temp[17]);
				docListMap.put("issueDate",temp[18]);
				docListMap.put("idDocOrigin",temp[19]);
				docListMap.put("uploadedDate",temp[8]);
				
				/*if(!"".equals(temp[14]) && !"".equals(temp[7]))
				{
					String fileNameWithPath = EnvProperties.getValue("KYCDOCPATH");
					
					String filePath = groupCustCntrl.getFileFromDBToBase64(remitAPIReqDto.getGroupId(), temp[14], fileNameWithPath);
					
					docListMap.put("document", filePath);
				}*/

				uniqueDocList.add(docListMap);				
			}
			
			userDataListRespDTO.setHasNext("0");
			userDataListRespDTO.setResponseData(uniqueDocList);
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
	
	public RemitAPIResponseDTO updateTxnDocumentData(UserDocUploadTxnRequestDTO requestDto) throws Throwable{

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("srduId", "srduId", requestDto.getSrduId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verifications.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		ArrayList<String> senderData = new ArrayList<String>();
		GroupCustomerRiskLimitController grpCntrl = new GroupCustomerRiskLimitController();
		
		int result = -1;
		
		senderData.add(requestDto.getGroupId()); // 0
		senderData.add(requestDto.getUserId()); // 1
		senderData.add(requestDto.getSrduId());//2 SrduId
		senderData.add(requestDto.getRgtn());//3 Rgtn
		senderData.add(requestDto.getUserRefIdInfo());//4 UserRefIdInfo
		 
		try
		{
			result  = grpCntrl.updateTxnDocumentData(senderData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in updateSenderTouchAndFaceIds()  ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		Logger.log( "Update result :  " + result, "API_Verifications.java", "Verifications", null, Logger.INFO, requestDto.getGroupId());
		
		if(result == -1)
		{
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("Record not updated");
			remitAPIRespDTO.setStatus("F");
		}
		else
		{
			remitAPIRespDTO.setMessage("Record Updated Successfully");
			remitAPIRespDTO.setStatus("S");
		}
		
		return remitAPIRespDTO;
	}
	
	public RemitAPIResponseDTO viaJumioInit(ViAmericaRequestDTO requestDto) throws Throwable
	{		
		RemitAPIResponseDTO viAmericaResponseDTO	= new RemitAPIResponseDTO();
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		ViAmericaIntegrations viaIntegration 		= new ViAmericaIntegrations();
		ViAmericaRequestDTO viAmericaRequestDTO 	= new ViAmericaRequestDTO();
		Map<String, String> viaResMap				= new HashMap<String, String>();
		ArrayList userData 							= new ArrayList();
		String idSenderGlobal = "", loginId = "", loginToken = "", jumioRedirectUrl = "";
			
		viAmericaResponseDTO.setRequestId(requestDto.getRequestId());
		viAmericaResponseDTO.setResponseType(requestDto.getRequestType());
		viAmericaResponseDTO.setGroupId(requestDto.getGroupId());
		viAmericaResponseDTO.setResponseId(requestDto.getRemitRequestId());		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId", requestDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId", requestDto.getUserId());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Transactions.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId().toUpperCase());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
				
		//method to get sender Details
		
		try
		{
			userData = viaQryCntrl.getSenderDetails(requestDto.getUserId(), requestDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: in calling getSenderDetails method for loginId : " + requestDto.getUserId(), "Transactions.java", "viaJumioInit_service", t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		Logger.log("\n userData.size() : " + userData.size() + "\n Request type : " + requestDto.getRequestType() + "\n UserId : " + requestDto.getUserId(), "Transactions.java", "viaJumioInit_service", null, Logger.INFO,requestDto.getGroupId());
		
		if(userData.size() > 0 && userData != null)
		{
			for(int x = 0; x < userData.size(); x++) // loop for row
			{
				String [] temp = (String [])userData.get(x);
				
				idSenderGlobal	= temp[16] == null ? "" :  temp[16];
				loginId			= temp[9] == null ? "" :  temp[9];
				loginToken		= temp[14] == null ? "" :  temp[14];
				jumioRedirectUrl	= temp[24] == null ? "" :  temp[24];
				viAmericaRequestDTO.setPassword(temp[10] == null ? "" :  temp[10]);
			}
			
			requestDto.setIdSenderGlobal(idSenderGlobal);
			requestDto.setEmailId(loginId);			
			requestDto.setLoginToken(loginToken);			
			requestDto.setSendUserId(requestDto.getUserId());
		}
		
		Logger.log("\n loginId " + requestDto.getEmailId() + "\n is Via Signup : " + idSenderGlobal, "Transactions.java", "viaJumioInit_service", null, Logger.INFO,requestDto.getGroupId());
				
		/* call via request-token-mfa-signin api for verification*/
		
		if("".equals(loginToken))
		{
			viaResMap = new HashMap<String, String>();

			viAmericaRequestDTO.setEmailId(loginId);
			viAmericaRequestDTO.setDevicekey("123456");
			viAmericaRequestDTO.setGroupId(requestDto.getGroupId());
			viAmericaRequestDTO.setUserId(requestDto.getUserId());
			
			try
			{			
				viaResMap = viaIntegration.viaLogin(viAmericaRequestDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaGetRate for loginId : " + loginId, "API_Verification.java", "viaJumioStatus_service", t, Logger.CRITICAL,requestDto.getGroupId());
			}

			Logger.log("\n Signin api response for loginId " + viAmericaRequestDTO.getEmailId() + " : " + viaResMap.toString(), "API_Verification.java", "viaJumioInit_service", null, Logger.INFO,requestDto.getGroupId());
			
			if(viaResMap != null && viaResMap.size() > 0)
			{
				if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
				{
					if("OTP Sent".equalsIgnoreCase((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message")))
					{
						viAmericaResponseDTO.setStatus("S");
						viAmericaResponseDTO.setMessage("OTP Sent");						
					}
					else
					{
						loginToken	= (String)viaResMap.get("id_token") == null ? "" : (String)viaResMap.get("id_token");
						idSenderGlobal = (String)viaResMap.get("idSenderGlobal") == null ? "" : (String)viaResMap.get("idSenderGlobal");
					}
				}
				else
				{
					viAmericaResponseDTO.setStatus("F");
					viAmericaResponseDTO.setMessage((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message"));
					viAmericaResponseDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));
					
					return viAmericaResponseDTO;
				}
			}
			else
			{
				viAmericaResponseDTO.setStatus("F");
				viAmericaResponseDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));
				
				return viAmericaResponseDTO;
			}
		}
		
		if(!"".equals(jumioRedirectUrl))
		{
			try
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				
				Map tempRespMap = new HashMap();
				ArrayList reqData = new ArrayList();
				reqData.add(jumioRedirectUrl);
				
				tempRespMap = trjsonp.readJSONRequestData(reqData);
				
				if(jumioRedirectUrl.indexOf("redirectUrl") > -1)
				{
					if(!"".equals((String)tempRespMap.get("redirectUrl") == null ? "" : (String)tempRespMap.get("redirectUrl")))
					{
						viAmericaResponseDTO.setStatus("S");
						viAmericaResponseDTO.setMessage((String)tempRespMap.get("redirectUrl") == null ? "" : (String)tempRespMap.get("redirectUrl"));
						
						return viAmericaResponseDTO;
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in parsing jumioRedirectUrl for loginId : " + loginId, "API_Verification.java", "viaJumioStatus_service", t, Logger.CRITICAL,requestDto.getGroupId());
			}
		}
		
		if(!"".equals(idSenderGlobal))
		{
			//call via sign up api
			viaIntegration = new ViAmericaIntegrations();
			
			try
			{
				viaResMap = viaIntegration.viaJumioInit(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaJumioInit for loginId : " + requestDto.getEmailId(), "Transactions.java", "viaJumioInit_service", t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			Logger.log("\n Signup api response for loginId " + requestDto.getEmailId() + " : " + viaResMap.toString(), "Transactions.java", "viaJumioInit_service", null, Logger.INFO,requestDto.getGroupId());
			
			if(viaResMap != null && viaResMap.size() > 0)
			{
				if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
				{
					viAmericaResponseDTO.setStatus("S");
					viAmericaResponseDTO.setMessage((String)viaResMap.get("redirectUrl") == null ? "" : (String)viaResMap.get("redirectUrl"));
				}					
				else
				{
					viAmericaResponseDTO.setStatus("F");
					viAmericaResponseDTO.setErrorMessage((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message"));
				}				
			}
			else
			{
				viAmericaResponseDTO.setStatus("F");
				viAmericaResponseDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaTechnicalError_"+requestDto.getGroupId(),language));
			}
		}
		else
		{
			viAmericaResponseDTO.setStatus("F");
			viAmericaResponseDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaTechnicalError_"+requestDto.getGroupId(),language));
		}
				
		return viAmericaResponseDTO;
	}
	
	public RemitAPIResponseDTO viaJumioStatus(ViAmericaRequestDTO requestDto) throws Throwable
	{		
		RemitAPIResponseDTO viAmericaResponseDTO	= new RemitAPIResponseDTO();
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		ViAmericaIntegrations viaIntegration 		= new ViAmericaIntegrations();
		ViAmericaRequestDTO viAmericaRequestDTO 	= new ViAmericaRequestDTO();
		Map<String, String> viaResMap				= new HashMap<String, String>();
		ArrayList userData 							= new ArrayList();
		String idSenderGlobal = "", loginId = "", loginToken = "";
			
		viAmericaResponseDTO.setRequestId(requestDto.getRequestId());
		viAmericaResponseDTO.setResponseType(requestDto.getRequestType());
		viAmericaResponseDTO.setGroupId(requestDto.getGroupId());
		viAmericaResponseDTO.setResponseId(requestDto.getRemitRequestId());		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId", requestDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId", requestDto.getUserId());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Transactions.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId().toUpperCase());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
				
		//method to get sender Details
		
		try
		{
			userData = viaQryCntrl.getSenderDetails(requestDto.getUserId(), requestDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: in calling getSenderDetails method for loginId : " + requestDto.getUserId(), "Transactions.java", "viaJumioStatus_service", t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		Logger.log("\n userData.size() : " + userData.size() + "\n Request type : " + requestDto.getRequestType() + "\n UserId : " + requestDto.getUserId(), "Transactions.java", "viaJumioStatus_service", null, Logger.INFO,requestDto.getGroupId());
		
		if(userData.size() > 0 && userData != null)
		{
			for(int x = 0; x < userData.size(); x++) // loop for row
			{
				String [] temp = (String [])userData.get(x);
				
				idSenderGlobal	= temp[16] == null ? "" :  temp[16];
				loginId			= temp[9] == null ? "" :  temp[9];
				loginToken		= temp[14] == null ? "" :  temp[14];
				viAmericaRequestDTO.setPassword(temp[10] == null ? "" :  temp[10]);
			}
			
			requestDto.setIdSenderGlobal(idSenderGlobal);
			requestDto.setEmailId(loginId);			
			requestDto.setLoginToken(loginToken);			
			requestDto.setSendUserId(requestDto.getUserId());
		}
		
		Logger.log("\n loginId " + requestDto.getEmailId() + "\n is Via Signup : " + idSenderGlobal, "Transactions.java", "viaJumioStatus_service", null, Logger.INFO,requestDto.getGroupId());
				
		/* call via request-token-mfa-signin api for verification*/
		
		if("".equals(loginToken))
		{
			viaResMap = new HashMap<String, String>();

			viAmericaRequestDTO.setEmailId(loginId);
			viAmericaRequestDTO.setDevicekey("123456");
			viAmericaRequestDTO.setGroupId(requestDto.getGroupId());
			viAmericaRequestDTO.setUserId(requestDto.getUserId());
			
			try
			{			
				viaResMap = viaIntegration.viaLogin(viAmericaRequestDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaGetRate for loginId : " + loginId, "API_Verification.java", "Verification", t, Logger.CRITICAL,requestDto.getGroupId());
			}

			Logger.log("\n Signin api response for loginId " + viAmericaRequestDTO.getEmailId() + " : " + viaResMap.toString(), "API_Verification.java", "viaJumioStatus_service", null, Logger.INFO,requestDto.getGroupId());
			
			if(viaResMap != null && viaResMap.size() > 0)
			{
				if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
				{
					if("OTP Sent".equalsIgnoreCase((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message")))
					{
						viAmericaResponseDTO.setStatus("S");
						viAmericaResponseDTO.setMessage("OTP Sent");						
					}
					else
					{
						loginToken	= (String)viaResMap.get("id_token") == null ? "" : (String)viaResMap.get("id_token");
						idSenderGlobal = (String)viaResMap.get("idSenderGlobal") == null ? "" : (String)viaResMap.get("idSenderGlobal");
					}
				}
				else
				{
					viAmericaResponseDTO.setStatus("F");
					viAmericaResponseDTO.setMessage((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message"));
					viAmericaResponseDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));
					
					return viAmericaResponseDTO;
				}
			}
			else
			{
				viAmericaResponseDTO.setStatus("F");
				viAmericaResponseDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));
				
				return viAmericaResponseDTO;
			}
		}
							
		if(!"".equals(idSenderGlobal))
		{
			//call via sign up api
			viaIntegration = new ViAmericaIntegrations();
			
			try
			{
				viaResMap = viaIntegration.viaJumioStatus(requestDto);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaJumioStatus for loginId : " + requestDto.getEmailId(), "Transactions.java", "viaJumioStatus_service", t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			Logger.log("\n Signup api response for loginId " + requestDto.getEmailId() + " : " + viaResMap.toString(), "Transactions.java", "viaJumioStatus_service", null, Logger.INFO,requestDto.getGroupId());
			
			if(viaResMap != null && viaResMap.size() > 0)
			{
				if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
				{
					viAmericaResponseDTO.setStatus("S");
					viAmericaResponseDTO.setMessage((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message"));
					viAmericaResponseDTO.setToken((String)viaResMap.get("shouldInitSession") == null ? "" : (String)viaResMap.get("shouldInitSession"));
					viAmericaResponseDTO.setUserRefIdInfo((String)viaResMap.get("apiStatus") == null ? "" : (String)viaResMap.get("apiStatus"));
				}					
				else
				{
					viAmericaResponseDTO.setStatus("F");
					viAmericaResponseDTO.setErrorMessage((String)viaResMap.get("message") == null ? "" : (String)viaResMap.get("message"));
				}				
			}
			else
			{
				viAmericaResponseDTO.setStatus("F");
				viAmericaResponseDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaTechnicalError_"+requestDto.getGroupId(),language));
			}
		}
		else
		{
			viAmericaResponseDTO.setStatus("F");
			viAmericaResponseDTO.setErrorMessage(EnvProperties.getMessage("message.user.viaTechnicalError_"+requestDto.getGroupId(),language));
		}
				
		return viAmericaResponseDTO;
	}
	
	public UserDataListResponseDTO getUserDocRequestList(UserDataListRequestDTO remitAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();
		
		GroupCustomerRiskLimitController groupCustCntrl = new GroupCustomerRiskLimitController();
		
		ArrayList<Map<String,String>> uniqueDocList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		userDataListRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		userDataListRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		userDataListRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		userDataListRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");	
		
		siteValidationRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId",remitAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", remitAPIReqDto.getUserId());
		siteValidation.validateLength("userId", "userId", remitAPIReqDto.getUserId(), 10, 10);

			
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verfications.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation

		try
		{
			result = groupCustCntrl.alertLinkData(remitAPIReqDto.getUserId(),"",remitAPIReqDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in alertLinkData", "API_Verfications.java","verifications", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> docListMap = new HashMap<String, String>();
				
				docListMap.put("docType", temp[0]);
				docListMap.put("typeOfDocument", temp[1]);

				uniqueDocList.add(docListMap);				
			}
			
			userDataListRespDTO.setHasNext("0");
			userDataListRespDTO.setResponseData(uniqueDocList);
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
	
	public RemitAPIResponseDTO wiseAddressRequirements(WiseIntegrationRequestDTO wiseIntegrationRequestDTO) throws Throwable
	{		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		CountryController countryCntrl = new CountryController();
		
		remitAPIResDTO.setRequestId(wiseIntegrationRequestDTO.getRequestId());
		remitAPIResDTO.setResponseType(wiseIntegrationRequestDTO.getRequestType());
		remitAPIResDTO.setGroupId(wiseIntegrationRequestDTO.getGroupId());
		remitAPIResDTO.setResponseId(wiseIntegrationRequestDTO.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");	
		
		siteValidationRespDTO.setRequestId(wiseIntegrationRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(wiseIntegrationRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(wiseIntegrationRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(wiseIntegrationRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId",wiseIntegrationRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "userId", wiseIntegrationRequestDTO.getUserId());
		siteValidation.validateLength("userId", "userId", wiseIntegrationRequestDTO.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry",wiseIntegrationRequestDTO.getSendCountry());
		siteValidation.checkSpaceValueEntered("sendCountry", "sendCountry",wiseIntegrationRequestDTO.getSendCountry());
		siteValidation.validateLength("sendCountry", "sendCountry",wiseIntegrationRequestDTO.getSendCountry(),2,2);
			
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(wiseIntegrationRequestDTO.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verfications.java", "SiteValidation", null, Logger.WARNING, wiseIntegrationRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+wiseIntegrationRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation

		WiseIntegrationsController wiseIntgCntrl	= new WiseIntegrationsController();
		WiseIntegrations wiseIntegrations 			= new WiseIntegrations();
		
		ArrayList getWiseData = new ArrayList();
		
		try
		{
			getWiseData = wiseIntgCntrl.getWiseDetails(wiseIntegrationRequestDTO.getGroupId(),wiseIntegrationRequestDTO.getUserId());
		}
		catch(Throwable t)
		{
			Logger.log("ERROR in calling getWiseDetails: ", "API_Verfications.java", "wiseAddressRequirements_Service", t, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());
		}
		
		if(getWiseData != null && getWiseData.size() > 0) 
		{			
			String [] tempData = (String [])getWiseData.get(0);
			
			wiseIntegrationRequestDTO.setLoginId(tempData[0] == null ? "" : tempData[0]);			
		}
		
		Logger.log(" getWiseData.size() : " + getWiseData.size() + "\n loginId : " + wiseIntegrationRequestDTO.getLoginId() , "API_Verfications.java", "wiseAddressRequirements_Service", null, Logger.INFO);

		String error = "", client_access_token = "";
		Map<String,String> addressRequiredMap = new HashMap<String,String>();
		Boolean existOcc = false;
		
		if(!"".equals(wiseIntegrationRequestDTO.getLoginId() == null ? "" : wiseIntegrationRequestDTO.getLoginId()))
		{
			ArrayList genToken = new ArrayList();
	
			genToken.add(wiseIntegrationRequestDTO.getGroupId());
			genToken.add(wiseIntegrationRequestDTO.getUserId());
			genToken.add(wiseIntegrationRequestDTO.getLoginId());
			
			try
			{		
				HashMap<String,String> getClientToken = (HashMap<String,String>)wiseIntegrations.getClientToken(genToken);
				
				client_access_token = (String)getClientToken.get("client_access_token") == null ? "" : (String)getClientToken.get("client_access_token");
				error = (String)getClientToken.get("error") == null ? "" : (String)getClientToken.get("error");
					
				Logger.log("getClientToken : " + getClientToken + "\n error :: "+error, "API_Verfications.java", "wiseAddressRequirements_Service", null, Logger.INFO);
								
				if(null != error && !"".equals(error))
				{
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorMessage("Access token not found");
				}
				else
				{
					wiseIntegrationRequestDTO.setAccessToken(client_access_token);
					
					try
					{
						addressRequiredMap = (HashMap<String,String>)wiseIntegrations.addressRequired(wiseIntegrationRequestDTO);
						
						if(null != addressRequiredMap && addressRequiredMap.size() > -1 && "S".equalsIgnoreCase(addressRequiredMap.get("status") == null ? "" : addressRequiredMap.get("status")))
						{
							ArrayList occList = new ArrayList();
							
							try
					        {
								occList = countryCntrl.getOccupationList(wiseIntegrationRequestDTO.getGroupId(),"");
						    }
							catch(Throwable t)
							{
								Logger.log("ERROR in calling getOccupationList : " + wiseIntegrationRequestDTO.getUserId(), "API_Verfications.java", "wiseAddressRequirements_Service", t, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());
							}
							
							if(null != occList && occList.size() > 0)
							{
								for(int i=0;i<occList.size();i++)
								{
									String [] temp	= (String [])occList.get(i);	
									
									if(wiseIntegrationRequestDTO.getSendCountry().equalsIgnoreCase(temp[4] == null ? "" : temp[4]))
									{
										existOcc = true;
										break;
									}
								}
							}
							
							if(!existOcc)
							{
								String occupationList = (String)addressRequiredMap.get("occupationList") == null ? "" : (String)addressRequiredMap.get("occupationList");
															
								org.json.JSONObject jsonObject = new org.json.JSONObject(occupationList.trim());
								
								Iterator<String> keys = jsonObject.keys();
	
							    while (keys.hasNext()) 
							    {
							        String key		= keys.next();
							        String value	= (String) jsonObject.get(key);
							        
							        ArrayList insData = new ArrayList();
							        int result	= -1;
	
							        insData.add(wiseIntegrationRequestDTO.getGroupId());//0
							        insData.add(value.trim());//1
							        insData.add("WISE");//2
							        insData.add("Y");//3
							        insData.add(key.trim());//4
							        insData.add(wiseIntegrationRequestDTO.getSendCountry());//5
							        insData.add(wiseIntegrationRequestDTO.getLoginId());	//6
							        insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));	//7
							        
							        try
							        {
							        	result = countryCntrl.addOccupation(insData);
								    }
									catch(Throwable t)
									{
										Logger.log("ERROR in calling addOccupation : " + wiseIntegrationRequestDTO.getUserId(), "API_Verfications.java", "wiseAddressRequirements_Service", t, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());
									}
							    }
							}
							
							remitAPIResDTO.setStatus("S");
							remitAPIResDTO.setMessage("Occupation required");
						}
						else
						{
							remitAPIResDTO.setStatus("F");
							remitAPIResDTO.setErrorMessage("Occupation not required");
						}
					}
					catch(Throwable t)
					{
						Logger.log("ERROR in calling addressRequired : " + wiseIntegrationRequestDTO, "API_Verfications.java", "wiseAddressRequirements_Service", t, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("ERROR in calling generateAccessToken: ", "API_Verfications.java", "wiseAddressRequirements_Service", t, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());
			}
		} 
		else 
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("User not found");
		}
		
		return remitAPIResDTO;
	}
	
	
	public NetVerifyInitiateResponseDTO userKycRedirect(NetVerifyInitiateRequestDTO netVerifyReqDto) throws Throwable {
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		
		NetVerifyInitiateResponseDTO remitAPIRespDTO = new NetVerifyInitiateResponseDTO();
	
		remitAPIRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(netVerifyReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(netVerifyReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(netVerifyReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(netVerifyReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", netVerifyReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", netVerifyReqDto.getUserId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(netVerifyReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verifications.java", "SiteValidation", null, Logger.WARNING,netVerifyReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+netVerifyReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation	
		
		Map<String, String> respResult = new HashMap<String, String>();
		YesBankIntegrations integrations = new YesBankIntegrations();
		
		ArrayList<String>  reqData = new ArrayList<String>();
		reqData.add(netVerifyReqDto.getGroupId());
		reqData.add(netVerifyReqDto.getUserId());
		
		respResult = integrations.saveRemitter(reqData);			
		
		String apiStatus = "", redirectUrl = "", errorMessage = "", statusCode = "", errorCode ="", subStatus = "", subStatusCode = "";
		
		if(respResult != null && respResult.size() > 0)
		{
			errorMessage = respResult.get("errormessage") == null ? ""  : respResult.get("errormessage");
			statusCode = respResult.get("statuscode") == null ? ""  : respResult.get("statuscode");
			apiStatus = respResult.get("status") == null ? ""  : respResult.get("status");
			subStatus = respResult.get("substatus") == null ? ""  : respResult.get("substatus");
			subStatusCode = respResult.get("substatuscode") == null ? ""  : respResult.get("substatuscode");
			redirectUrl	 = respResult.get("micrositeurl") == null ? ""  : respResult.get("micrositeurl");
			
			if("".equals(errorCode) && !redirectUrl.equals(""))
			{
				//remitAPIRespDTO.setTransactionReference(transactionReference);
				remitAPIRespDTO.setRedirectUrl(redirectUrl);
				remitAPIRespDTO.setMessage("Success");
				remitAPIRespDTO.setStatus("S");
				//remitAPIRespDTO.setNoofAttempts("" + jumioInsertId);
			}
			else
			{
				//remitAPIRespDTO.setTransactionReference("");
				remitAPIRespDTO.setRedirectUrl("");
				remitAPIRespDTO.setErrorCode(errorCode);
				remitAPIRespDTO.setErrorMessage(errorMessage);
				remitAPIRespDTO.setStatus("F");
				//remitAPIRespDTO.setNoofAttempts("" + jumioInsertId);
			}
			
			Logger.log("userKycRedirect  redirectUrl: "+redirectUrl + " apiStatus: "+apiStatus, "API_Verifications.java", "Verifications",null, Logger.INFO,netVerifyReqDto.getGroupId());
		}			
		else
		{
			remitAPIRespDTO.setErrorCode("9013");
			remitAPIRespDTO.setErrorMessage("Error in User KYC");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}
	
	public UserDocUploadResponseDTO userDocSendMail(UserDocUploadDTO requestDto) throws Throwable
	{
		UserDocUploadResponseDTO remitAPIRespDTO = new UserDocUploadResponseDTO();
		
		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());
		
		//SiteValidation
		UserDocUploadResponseDTO siteValidationRespDTO = new UserDocUploadResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);
		
		siteValidation.checkMandatoryTxtbox("docExtension", "docExtension", requestDto.getDocExtension());
		siteValidation.checkSpaceValueEntered("docExtension", "docExtension", requestDto.getDocExtension());
		siteValidation.validateNickName("docExtension", "docExtension", requestDto.getDocExtension());
		
		if("AU".equals(requestDto.getGroupId()) || "OEQ".equals(requestDto.getGroupId()))
		{
			if(!("pdf".equalsIgnoreCase(requestDto.getDocExtension()) || "img".equalsIgnoreCase(requestDto.getDocExtension()) || "png".equalsIgnoreCase(requestDto.getDocExtension()) || "jpeg".equalsIgnoreCase(requestDto.getDocExtension()) || "eml".equalsIgnoreCase(requestDto.getDocExtension()) || "msg".equalsIgnoreCase(requestDto.getDocExtension()) || "xls".equalsIgnoreCase(requestDto.getDocExtension()) || "xlsx".equalsIgnoreCase(requestDto.getDocExtension()) || "zip".equalsIgnoreCase(requestDto.getDocExtension()) || "txt".equalsIgnoreCase(requestDto.getDocExtension()) || "html".equalsIgnoreCase(requestDto.getDocExtension()) || "doc".equalsIgnoreCase(requestDto.getDocExtension()) || "docx".equalsIgnoreCase(requestDto.getDocExtension()) || "jpg".equalsIgnoreCase(requestDto.getDocExtension())))
			{
				siteValidation.addErrorMessage("DocExtension", "Only pdf,img,png,jpg,jpeg,jpg,eml,msg,xls,xlsx,zip,html,doc,docx,txt extension allowed", "context", "DocExtension", requestDto.getDocExtension());
			}
		}
		else
		{
			if(!("pdf".equalsIgnoreCase(requestDto.getDocExtension()) || "img".equalsIgnoreCase(requestDto.getDocExtension()) || "png".equalsIgnoreCase(requestDto.getDocExtension()) || "jpeg".equalsIgnoreCase(requestDto.getDocExtension()) || "jpg".equalsIgnoreCase(requestDto.getDocExtension()) || "eml".equalsIgnoreCase(requestDto.getDocExtension())  || "msg".equalsIgnoreCase(requestDto.getDocExtension()) || (("IFR".equals(requestDto.getGroupId()) || "RRR".equals(requestDto.getGroupId()) || "C2R".equals(requestDto.getGroupId())) && "jpg".equalsIgnoreCase(requestDto.getDocExtension())) ||("ALN".equals(requestDto.getGroupId()) && "jpg".equalsIgnoreCase(requestDto.getDocExtension())) ))
			{
				siteValidation.addErrorMessage("DocExtension", "Only pdf,img,jpeg,jpg,png extension allowed", "context", "DocExtension", requestDto.getDocExtension());
			}
		}
		
		//siteValidation.checkMandatoryTxtbox("docSize", "docSize", requestDto.getDocSize());
		
		siteValidation.checkMandatoryTxtbox("document", "document", requestDto.getDocument());
		siteValidation.checkSpaceValueEntered("document", "document", requestDto.getDocument());
		
		if(null != requestDto.getTxnRefNo() && !("").equals(requestDto.getTxnRefNo()))
		{
			siteValidation.checkMandatoryTxtbox("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());
			siteValidation.checkTxnRefNo("txnRefNo", "txnRefNo", requestDto.getTxnRefNo());
		}

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING,requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
				
    	String mimeType = "",document = "";
		if(requestDto.getDocument().indexOf("base64") > -1)
		{
			 mimeType = requestDto.getDocument().substring(0,requestDto.getDocument().indexOf(","));
    	
			 document = requestDto.getDocument().substring(requestDto.getDocument().indexOf(",")+1, requestDto.getDocument().length());
		}
		else
		{
			document  = requestDto.getDocument();
		}
		
    	 byte[] fileData = org.apache.commons.codec.binary.Base64.decodeBase64(document.trim());
 
		if(null == fileData)
		{
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("invalid document");
			remitAPIRespDTO.setStatus("F");
			
			return remitAPIRespDTO;
		}
		//insert into sender risk doc uplaod
		
		DateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmssS");
		String strFileName = df.format(new java.util.Date());
		strFileName  = strFileName + "_" + requestDto.getUserId() + "."+ requestDto.getDocExtension();
				
		com.api.remitGuru.web.controller.GroupCustomerRiskLimitController groupCustCntrl = new com.api.remitGuru.web.controller.GroupCustomerRiskLimitController();

		try
		{
			if(true) { //Check flag from properties to enable saving to file system
			
//			String raw = requestDto.getDocument();
			byte[] decodedBytes = Base64.getDecoder().decode(document.trim().getBytes(StandardCharsets.UTF_8));
				try(OutputStream fileWriter = new FileOutputStream(
						EnvProperties.getValue("KYCDOCPATH") + "SCB_MAIL_DOC/"+strFileName.trim())){				
				
					//Auto-Closable
					fileWriter.write(decodedBytes);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDocumentData storing data loginId : " + requestDto.getUserId(), "API_Verifications.java", "userDocSendMail_service", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		try
		{
			Logger.log("userDocUplaod inside mimeType check" +mimeType, "API_Verifications.java", "userDocSendMail_service", null, Logger.DEBUG, requestDto.getGroupId());
			
			File file = new File(EnvProperties.getValue("KYCDOCPATH") + "SCB_MAIL_DOC/"+strFileName.trim()) ;
			
			mimeType = "Undefined";
			try
			{
				mimeType = net.sf.jmimemagic.Magic.getMagicMatch(file, false).getMimeType();
			}
			catch(Throwable t)
			{
				Logger.log("Some error occured while executing getMagicMatch : "+t, "API_Verifications.java", "userDocSendMail_service", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			String[] bits = mimeType.split("/");
			mimeType = bits[bits.length-1];
			
			mimeType = mimeType.toLowerCase().trim();
			
			String fileExtension = strFileName.substring(strFileName.lastIndexOf(".") + 1).trim();

			Logger.log("userDocUplaod mimeType mimeType :" +mimeType, "API_Verifications.java", "userDocSendMail_service", null, Logger.DEBUG, requestDto.getGroupId());
			
			if("AU".equals(requestDto.getGroupId()) || "OEQ".equals(requestDto.getGroupId()))
			{
				if((mimeType.contains("jpeg") || mimeType.contains("png") || mimeType.contains("pdf") || mimeType.contains("jpg") ||  mimeType.contains("tif") ||  mimeType.contains("tiff")  ||  fileExtension.contains("msg")  ||  fileExtension.contains("eml") ||  fileExtension.contains("xls") ||  fileExtension.contains("xlsx") ||  fileExtension.contains("zip") ||  fileExtension.contains("html") ||  fileExtension.contains("doc") ||  fileExtension.contains("docx")  ||  fileExtension.contains("txt")))
				{
					
				}
				else
				{
					boolean fileDelete = file.delete();
					if(fileDelete)
					{
						Logger.log("5802 file validation, file deleted successfully fileName : " + mimeType + " fileExtension : " + fileExtension + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "userDocSendMail_service", null, Logger.CRITICAL, requestDto.getGroupId());
					}
					else
					{
						Logger.log("5806 file validation, file not deleted fileName : " + mimeType + " fileExtension : " + fileExtension + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "userDocSendMail_service", null, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					remitAPIRespDTO.setErrorCode("2038");
					remitAPIRespDTO.setErrorMessage("file uploading failed");
					remitAPIRespDTO.setStatus("F");
					return remitAPIRespDTO;
				}
			}
			else
			{
				if((mimeType.contains("jpeg") || mimeType.contains("png") || mimeType.contains("pdf") || mimeType.contains("jpg") ||  mimeType.contains("tif") ||  mimeType.contains("tiff")  ||  mimeType.contains("msg")  ||  mimeType.contains("eml")))
				{
					
				}
				else
				{
					boolean fileDelete = file.delete();
					if(fileDelete)
					{
						Logger.log("5826 file validation, file deleted successfully fileName : " + mimeType + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "userDocSendMail_service", null, Logger.CRITICAL, requestDto.getGroupId());
					}
					else
					{
						Logger.log("5830 file validation, file not deleted fileName : " + mimeType + " getUserId : " + requestDto.getUserId() + " IP : " , "API_Verifications.java", "userDocSendMail_service", null, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					remitAPIRespDTO.setErrorCode("2038");
					remitAPIRespDTO.setErrorMessage("file uploading failed");
					remitAPIRespDTO.setStatus("F");
					
					return remitAPIRespDTO;
				}
			}
			
			Logger.log("userDocUplaod end mimeType check : " +mimeType, "API_Verifications.java", "userDocSendMail_service", null, Logger.DEBUG, requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in doc entention check 1 loginId : " + requestDto.getUserId(), "API_Verifications.java", "userDocSendMail_service", t, Logger.CRITICAL, requestDto.getGroupId());
		}		
		
		String emailId = "";
		
		try
		{
			RGUserController rgUserCntrl = new RGUserController();
			
			ArrayList userData = rgUserCntrl.getUserDetailsFromUserId(requestDto.getGroupId(), requestDto.getUserId());
			
			if(userData != null && userData.size() > 0)
			{	
				String [] temp	= (String [])userData.get(0);	
				
				emailId = (temp[5] == null ? "" : temp[5]).trim();
				
				if(!"".equals(emailId))
				{
					EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
					emailId = encDec.decryptString(emailId);
				}				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserDetailsFromUserId loginId : " + requestDto.getUserId(), "API_Verifications.java", "userDocSendMail_service", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		Logger.log("userId : " + requestDto.getUserId() + " :: emailId :: " + emailId, "API_Verifications.java", "userDocSendMail_service", null, Logger.INFO, requestDto.getGroupId());
		
		int successMail = -1;
		
		if(!"".equals(emailId))
		{
			String fileName = EnvProperties.getValue("KYCDOCPATH") + "SCB_MAIL_DOC/"+strFileName.trim();
			
			Logger.log("userId : " + requestDto.getUserId() + " :: fileName :: " + fileName, "API_Verifications.java", "userDocSendMail_service", null, Logger.INFO, requestDto.getGroupId());
			
			EventHandler eh = new EventHandler();
	
			eh.setGroupId(requestDto.getGroupId());
			eh.setMailBody2(emailId.trim());
			eh.setUserId(requestDto.getUserId());
			eh.setAttachmentFilePath(fileName);	
			eh.setEventName("TXN_SEND_MAIL_DOC");
			
			successMail = eh.raiseEvent();
		}
		else
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setMessage("Invalid user.");
			
			return remitAPIRespDTO;
		}
		
		if(successMail == 1)
		{
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setMessage("Mail sent successfully.");
		}
		else
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setMessage("Send mail failed.");
		}
		
		return remitAPIRespDTO;
	}
	
	private String detectFileTypeFromBytes(byte[] fileBytes) {
	    if(fileBytes == null || fileBytes.length < 8) {
	        return "UNKNOWN";
	    }
	    // Read first 8 bytes becoz it has file signature(FiLE TYYPE)
	    byte[] header = new byte[8];
	    System.arraycopy(fileBytes, 0, header, 0, Math.min(8, fileBytes.length));
	    
	    // Conv to hex string
	    StringBuilder hexString = new StringBuilder();
	    for (byte b : header) {
	        hexString.append(String.format("%02X", b));
	    }
	    String hex = hexString.toString();
	    
	    // Check magic bytes signatures
	    if (hex.startsWith("25504446")) return "PDF";     
	    if (hex.startsWith("FFD8"))     return "JPG";     
	    if (hex.startsWith("89504E47")) return "PNG";     
	    if (hex.startsWith("504B"))     return "ZIP";     
	    if (hex.startsWith("D0CF11E0")) return "OLE";     
	    if (hex.startsWith("4D5A"))     return "EXE";   
	    
	    return "TEXT";  // Default
	}

	/**
	 * Check if PDF is safe (encryption, JavaScript, or embedded files)
	 */
	private boolean isPdfSafeFromBytes(byte[] pdfBytes) {
	    org.apache.pdfbox.pdmodel.PDDocument document = null;
	    java.io.ByteArrayInputStream bais = null;
	    
	    try {
	        // Load PDF from byte array
	        bais = new java.io.ByteArrayInputStream(pdfBytes);
	        document = org.apache.pdfbox.pdmodel.PDDocument.load(bais);
	        
	        //  Encrypted PDF
	        if (document.isEncrypted()) {
	            Logger.log("PDF is encrypted - rejecting (memory check)", "API_Verifications.java", "Verifications", null, Logger.WARNING, "");
	            return false;
	        }
	        
	        // JavaScript in PDF
	        if (document.getDocumentCatalog().getOpenAction() instanceof org.apache.pdfbox.pdmodel.interactive.action.PDActionJavaScript) {
	            Logger.log("PDF contains JavaScript - rejecting (memory check)", "API_Verifications.java", "Verifications", null, Logger.WARNING, "");
	            return false;
	        }
	        
	        // Embedded files in PDF
	        if (document.getDocumentCatalog().getNames() != null &&
	            document.getDocumentCatalog().getNames().getEmbeddedFiles() != null) {
	            Logger.log("PDF contains embedded files - rejecting (memory check)", "API_Verifications.java", "Verifications", null, Logger.WARNING, "");
	            return false;
	        }
	        return true;  // PDF is safe
	        
	    } catch (org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException e) {
	        Logger.log("PDF is password protected - rejecting (memory check)", "API_Verifications.java", "Verifications", e, Logger.WARNING, "");
	        return false;
	    } catch (Exception e) {
	        Logger.log("Error reading PDF from memory", "API_Verifications.java", "Verifications", e, Logger.ERROR, "");
	        return false;
	    } finally {
	        try {
	            if (document != null) {
	                document.close();
	            }
	            if (bais != null) {
	                bais.close();
	            }
	        } catch (Exception ignore) {}
	    }
	}
}

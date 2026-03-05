package com.api.remitGuru.webapi.service;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.APIHandler;
import com.api.remitGuru.component.util.C2RIntegrations;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Integrations;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.NameMatch;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransFastIntegrations;
import com.api.remitGuru.component.util.ViAmericaIntegrations;
import com.api.remitGuru.component.util.YodleeIntegration;
import com.api.remitGuru.component.util.YodleeUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AccountController;
import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.web.controller.YodleeIntegrationsController;
import com.api.remitGuru.webapi.entity.ACHAccountDataRequestDTO;
import com.api.remitGuru.webapi.entity.ACHAccountDataResponseDTO;
import com.api.remitGuru.webapi.entity.ACHAccountDeleteRequestDTO;
import com.api.remitGuru.webapi.entity.ACHAccountListRequestDTO;
import com.api.remitGuru.webapi.entity.ACHAccountNickNameRequestDTO;
import com.api.remitGuru.webapi.entity.BankNameRequestDTO;
import com.api.remitGuru.webapi.entity.C2RCRNDataRequestDTO;
import com.api.remitGuru.webapi.entity.CheckDuplicateRemitterRequestDTO;
import com.api.remitGuru.webapi.entity.EquitasIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.FaviorateAccRequestDTO;
import com.api.remitGuru.webapi.entity.OneTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.OneTransactionResponseDTO;
import com.api.remitGuru.webapi.entity.PaymentOptionRequestDTO;
import com.api.remitGuru.webapi.entity.PlaidAccountRequestDTO;
import com.api.remitGuru.webapi.entity.RIBBankExistResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RoutingNumberRequestDTO;
import com.api.remitGuru.webapi.entity.RoutingNumberResponseDTO;
import com.api.remitGuru.webapi.entity.SenderACHAccountAddRequestDTO;
import com.api.remitGuru.webapi.entity.SenderACHAccountAddResponseDTO;
import com.api.remitGuru.webapi.entity.SenderAccountAddRequestDTO;
import com.api.remitGuru.webapi.entity.SenderAccountAddResponseDTO;
import com.api.remitGuru.webapi.entity.SenderAccountDataRequestDTO;
import com.api.remitGuru.webapi.entity.SenderAccountDataResponseDTO;
import com.api.remitGuru.webapi.entity.SenderAccountDeleteRequestDTO;
import com.api.remitGuru.webapi.entity.SenderAccountListRequestDTO;
import com.api.remitGuru.webapi.entity.SenderAccountNumberReqDTO;
import com.api.remitGuru.webapi.entity.SenderAccountNumberRespDTO;
import com.api.remitGuru.webapi.entity.SenderBankAccNickNameRequestDTO;
import com.api.remitGuru.webapi.entity.SenderCountResponse;
import com.api.remitGuru.webapi.entity.SubDollarTransferRequestDTO;
import com.api.remitGuru.webapi.entity.TransfastCatalogRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.ValidateSwiftRequestDTO;
import com.api.remitGuru.webapi.entity.ValidateSwiftResponseDTO;
import com.api.remitGuru.webapi.entity.ViAmericaRequestDTO;
import com.api.remitGuru.webapi.entity.VirtualAccountRequestDTO;
import com.api.remitGuru.webapi.entity.VirtualAccountResponseDTO;
import com.api.remitGuru.webapi.entity.VirtualPaabookRequestDTO;
import com.api.remitGuru.webapi.entity.YodleeAccountStatusRequestDTO;
import com.api.remitGuru.webapi.entity.YodleeAccountStatusResponseDTO;
import com.api.remitGuru.webapi.entity.YodleeCallbackRequestDTO;
import com.api.remitGuru.webapi.entity.YodleeRequestDTO;
import com.api.remitGuru.webapi.entity.YodleeResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class Account {

	public SenderAccountAddResponseDTO addSenderAccount(SenderAccountAddRequestDTO addSenderAccountAPIReqDto) throws Throwable {
		
		SenderAccountAddResponseDTO addSenderAccountRespDTO = new SenderAccountAddResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		RGUserController usrCntrl = new RGUserController();
		GroupController grpCntrl 	= new GroupController();
		BankController bankCntrl  = new BankController();
		ArrayList<String> reqData = new ArrayList<String>();
		String sendAccId = "", loginid = "";
		
		//****************** Verify Data in requestHandlerDataObject ******************
		/* Hard Coded below values need to make changes as per UI*/
		addSenderAccountAPIReqDto.setIsSwiftCodeValid("N");
		addSenderAccountAPIReqDto.setIsDefaultAcc("N");
		addSenderAccountAPIReqDto.setTncAgree("Y");
		
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(addSenderAccountAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(addSenderAccountAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(addSenderAccountAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(addSenderAccountAPIReqDto.getRemitRequestId());
		
		ArrayList accData = new ArrayList();
		ArrayList bankResult = new ArrayList();
		
		accData.add(addSenderAccountAPIReqDto.getGroupId());
		accData.add(addSenderAccountAPIReqDto.getCountryCode());
		accData.add(addSenderAccountAPIReqDto.getBankName());
		
		int minAccNo = 5, maxAccNo = 30;
		
		String accNoType = "", strMinAccNo = "", strMaxAccNo = "";
		
		try
		{
			bankResult  = bankCntrl.getMinMaxAccountNo(accData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getMinMaxAccountNo()  ", "Account.java","AccountEP", t, Logger.CRITICAL,addSenderAccountAPIReqDto.getGroupId());
		}

		if(bankResult != null && bankResult.size() > 0)
		{	
			String [] temp	= (String [])bankResult.get(0);	
			
				strMinAccNo = temp[0] == null ? "" : temp[0];
				strMaxAccNo = temp[1] == null ? "" : temp[1];
				accNoType 	= temp[2] == null ? "" : temp[2];
			
			if(!"".equals(strMinAccNo))
				minAccNo=Integer.parseInt(strMinAccNo);
			
			if(!"".equals(strMaxAccNo))
				maxAccNo=Integer.parseInt(strMaxAccNo);
		}
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", addSenderAccountAPIReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", addSenderAccountAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", addSenderAccountAPIReqDto.getUserId());	
				
		//siteValidation.checkMandatoryTxtbox("nickName", "label.common.nickName", addSenderAccountAPIReqDto.getNickname());
		siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", addSenderAccountAPIReqDto.getNickname());
		siteValidation.validateNickName("nickName", "label.common.nickName", addSenderAccountAPIReqDto.getNickname());
		siteValidation.validateLength("nickName", "label.common.nickName", addSenderAccountAPIReqDto.getNickname(),2,30);
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", addSenderAccountAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", addSenderAccountAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", addSenderAccountAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", addSenderAccountAPIReqDto.getCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("currencyCode", "label.common.currencyCode", addSenderAccountAPIReqDto.getCurrencyCode());
		siteValidation.checkSpaceValueEntered("currencyCode", "label.common.currencyCode", addSenderAccountAPIReqDto.getCurrencyCode());
		siteValidation.checkStringValue("currencyCode", "label.common.currencyCode", addSenderAccountAPIReqDto.getCurrencyCode());
		siteValidation.validateLength("currencyCode", "label.common.currencyCode", addSenderAccountAPIReqDto.getCurrencyCode(), 3 ,3);
		
		siteValidation.checkMandatoryTxtbox("accountHolder", "label.common.accountHolderName", addSenderAccountAPIReqDto.getAccountHolder());
		siteValidation.checkSpaceValueEntered("accountHolder", "label.common.accountHolderName", addSenderAccountAPIReqDto.getAccountHolder());
		siteValidation.validateName("accountHolder", "label.common.accountHolderName", addSenderAccountAPIReqDto.getAccountHolder());
		
		siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", addSenderAccountAPIReqDto.getBankName());
		siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", addSenderAccountAPIReqDto.getBankName());
		siteValidation.validateBankName("bankName", "label.common.bankName", addSenderAccountAPIReqDto.getBankName());
		siteValidation.validateLength("bankName", "label.common.bankName", addSenderAccountAPIReqDto.getBankName(),1,100);
		
		siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", addSenderAccountAPIReqDto.getAccountNo());
		siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", addSenderAccountAPIReqDto.getAccountNo());
		siteValidation.validateNumericOrAlphaNumeric("accountNo", "label.common.accountNo",addSenderAccountAPIReqDto.getAccountNo(),minAccNo,maxAccNo);
		siteValidation.validateLength("accountNo", "label.common.accountNo", addSenderAccountAPIReqDto.getAccountNo(),minAccNo,maxAccNo);
		
		siteValidation.checkMandatoryTxtbox("accountType", "label.common.accountType", addSenderAccountAPIReqDto.getAccountType());
		siteValidation.checkSpaceValueEntered("accountType", "label.common.accountType", addSenderAccountAPIReqDto.getAccountType());
		siteValidation.checkStringValue("accountType", "label.common.accountType", addSenderAccountAPIReqDto.getAccountType());
		siteValidation.validateLength("accountType", "label.common.accountType", addSenderAccountAPIReqDto.getAccountType(),1,2);
		
		if(!"".equals(addSenderAccountAPIReqDto.getProcessType())) {
			siteValidation.checkMandatoryTxtbox("processType", "label.common.processType", addSenderAccountAPIReqDto.getProcessType());
			siteValidation.checkSpaceValueEntered("processType", "label.common.processType", addSenderAccountAPIReqDto.getProcessType());
		}
		
		siteValidation.checkMandatoryTxtbox("accCurrencyCode", "label.common.accCurrencyCode", addSenderAccountAPIReqDto.getAccCurrencyCode());
		siteValidation.checkSpaceValueEntered("accCurrencyCode", "label.common.accCurrencyCode", addSenderAccountAPIReqDto.getAccCurrencyCode());
		siteValidation.checkStringValue("accCurrencyCode", "label.common.accCurrencyCode", addSenderAccountAPIReqDto.getAccCurrencyCode());
		siteValidation.validateLength("accCurrencyCode", "label.common.accCurrencyCode", addSenderAccountAPIReqDto.getAccCurrencyCode(), 3 ,3);
		
		if("CA".equals(addSenderAccountAPIReqDto.getCountryCode()) && !("IFR".equals(addSenderAccountAPIReqDto.getGroupId()) || "RRR".equals(addSenderAccountAPIReqDto.getGroupId()))) {
			siteValidation.checkMandatoryTxtbox("routingNumber", "label.common.routingNumber", addSenderAccountAPIReqDto.getRoutingNumber());
			siteValidation.checkSpaceValueEntered("routingNumber", "label.common.routingNumber", addSenderAccountAPIReqDto.getRoutingNumber());
			siteValidation.checkNumericValue("routingNumber", "label.common.routingNumber", addSenderAccountAPIReqDto.getRoutingNumber());
			siteValidation.validateLength("routingNumber", "label.common.routingNumber", addSenderAccountAPIReqDto.getRoutingNumber(),9,9);
		}
		
		if("ICA".equals(addSenderAccountAPIReqDto.getGroupId()) || ("CA".equals(addSenderAccountAPIReqDto.getCountryCode()) && ("IFR".equals(addSenderAccountAPIReqDto.getGroupId()) || "RRR".equals(addSenderAccountAPIReqDto.getGroupId())))) {
			siteValidation.checkMandatoryTxtbox("transitNumber", "label.common.transitNumber", addSenderAccountAPIReqDto.getTransitNumber());
			siteValidation.checkSpaceValueEntered("transitNumber", "label.common.transitNumber", addSenderAccountAPIReqDto.getTransitNumber());
			siteValidation.checkNumericValue("transitNumber", "label.common.transitNumber", addSenderAccountAPIReqDto.getTransitNumber());
			siteValidation.validateLength("transitNumber", "label.common.transitNumber", addSenderAccountAPIReqDto.getTransitNumber(),5,10);
		}
		
		if("AU".equals(addSenderAccountAPIReqDto.getCountryCode()))
		{
			if(!"".equals(addSenderAccountAPIReqDto.getSwiftCode())) {
				siteValidation.checkMandatoryTxtbox("swiftCode", "label.common.swiftCode", addSenderAccountAPIReqDto.getSwiftCode());
				siteValidation.checkSpaceValueEntered("swiftCode", "label.common.swiftCode", addSenderAccountAPIReqDto.getSwiftCode());
				siteValidation.checkAlphaNumeric("swiftCode", "label.common.swiftCode", addSenderAccountAPIReqDto.getSwiftCode());
				siteValidation.validateLength("swiftCode", "label.common.swiftCode", addSenderAccountAPIReqDto.getSwiftCode(),8,11);
			}
			
			if(!"".equals(addSenderAccountAPIReqDto.getBsbCode())) {
				siteValidation.checkMandatoryTxtbox("bsbCode", "label.common.bsbCode", addSenderAccountAPIReqDto.getBsbCode());
				siteValidation.checkSpaceValueEntered("bsbCode", "label.common.bsbCode", addSenderAccountAPIReqDto.getBsbCode());
				siteValidation.validateLength("bsbCode", "label.common.bsbCode", addSenderAccountAPIReqDto.getBsbCode(),6,6);
			}
		}
		
		if("GB".equals(addSenderAccountAPIReqDto.getCountryCode())) 
		{
			//siteValidation.checkMandatoryTxtbox("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban());
			
			if("AO".equals(accNoType))
			{
				siteValidation.checkStringValue("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban());
				siteValidation.validateLength("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban(),minAccNo,maxAccNo);
			}
			else if("AN".equals(accNoType))
			{
				siteValidation.checkAlphaNumeric("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban());
				siteValidation.validateLength("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban(),minAccNo,maxAccNo);
			}
			else if("NO".equals(accNoType))
			{
				siteValidation.checkNumberValue("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban());
				siteValidation.validateLength("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban(),minAccNo,maxAccNo);
			}
			else
			{
				siteValidation.validateNumericOrAlphaNumeric("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban(),minAccNo,maxAccNo);
			}
		}
		
		if("GB".equals(addSenderAccountAPIReqDto.getCountryCode())) {
			siteValidation.checkMandatoryTxtbox("sortCode", "label.common.sortCode", addSenderAccountAPIReqDto.getSortCode());
			siteValidation.checkSpaceValueEntered("sortCode", "label.common.sortCode", addSenderAccountAPIReqDto.getSortCode());
			siteValidation.checkNumberValue("sortCode", "label.common.sortCode", addSenderAccountAPIReqDto.getSortCode());
			siteValidation.validateLength("sortCode", "label.common.sortCode", addSenderAccountAPIReqDto.getSortCode(),3,20);
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getIfsc())) {
			siteValidation.checkMandatoryTxtbox("ifsc", "label.common.ifscCode", addSenderAccountAPIReqDto.getIfsc());
			siteValidation.checkSpaceValueEntered("ifsc", "label.common.ifscCode", addSenderAccountAPIReqDto.getIfsc());
			
			if("RXM".equals(addSenderAccountAPIReqDto.getGroupId()))		
				SiteValidations.validateAplhaOrAlphaNumeric("ifsc", "label.common.ifscCode", addSenderAccountAPIReqDto.getIfsc(), 3, 20);
			else
				siteValidation.checkAlphaNumeric("ifsc", "label.common.ifscCode", addSenderAccountAPIReqDto.getIfsc());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getBankNumber())) {
			siteValidation.checkMandatoryTxtbox("bankNumber", "label.common.bankNumber", addSenderAccountAPIReqDto.getBankNumber());
			siteValidation.checkSpaceValueEntered("bankNumber", "label.common.bankNumber", addSenderAccountAPIReqDto.getBankNumber());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getBranchCode())) {
			siteValidation.checkMandatoryTxtbox("branchCode", "label.common.branchCode", addSenderAccountAPIReqDto.getBranchCode());
			siteValidation.checkSpaceValueEntered("branchCode", "label.common.branchCode", addSenderAccountAPIReqDto.getBranchCode());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getBankBranch())) {
			siteValidation.checkMandatoryTxtbox("bankBranch", "label.common.bankBranchName", addSenderAccountAPIReqDto.getBankBranch());
			siteValidation.checkSpaceValueEntered("bankBranch", "label.common.bankBranchName", addSenderAccountAPIReqDto.getBankBranch());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getBankCity())) {
			siteValidation.checkMandatoryTxtbox("bankCity", "label.common.city", addSenderAccountAPIReqDto.getBankCity());
			siteValidation.checkSpaceValueEntered("bankCity", "label.common.city", addSenderAccountAPIReqDto.getBankCity());
			siteValidation.validateCityState("bankCity", "label.common.city", addSenderAccountAPIReqDto.getBankCity());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getBankState())) {
			siteValidation.checkMandatoryTxtbox("bankState", "label.common.state", addSenderAccountAPIReqDto.getBankState());
			siteValidation.checkSpaceValueEntered("bankState", "label.common.state", addSenderAccountAPIReqDto.getBankState());
			siteValidation.validateCityState("bankState", "label.common.state", addSenderAccountAPIReqDto.getBankState());
		}
		
		siteValidation.checkMandatoryTxtbox("bankCountry", "label.common.country", addSenderAccountAPIReqDto.getBankCountry());
		siteValidation.checkSpaceValueEntered("bankCountry", "label.common.country", addSenderAccountAPIReqDto.getBankCountry());
		siteValidation.checkStringValue("bankCountry", "label.common.country", addSenderAccountAPIReqDto.getBankCountry());
		siteValidation.validateLength("bankCountry", "label.common.country", addSenderAccountAPIReqDto.getBankCountry(),2,2);
		
		if(!"".equals(addSenderAccountAPIReqDto.getIsSwiftCodeValid())) {
			siteValidation.checkMandatoryTxtbox("isSwiftCodeValid", "label.common.isSwiftCodeValid", addSenderAccountAPIReqDto.getIsSwiftCodeValid());
			siteValidation.checkSpaceValueEntered("isSwiftCodeValid", "label.common.isSwiftCodeValid", addSenderAccountAPIReqDto.getIsSwiftCodeValid());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getIsDefaultAcc())) {
			siteValidation.checkMandatoryTxtbox("isDefaultAcc", "label.common.isDefaultAcc", addSenderAccountAPIReqDto.getIsDefaultAcc());
			siteValidation.checkSpaceValueEntered("isDefaultAcc", "label.common.isDefaultAcc", addSenderAccountAPIReqDto.getIsDefaultAcc());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getTncAgree())) {
			siteValidation.checkMandatoryTxtbox("tncAgree", "label.common.tncAgree", addSenderAccountAPIReqDto.getTncAgree());
			siteValidation.checkSpaceValueEntered("tncAgree", "label.common.tncAgree", addSenderAccountAPIReqDto.getTncAgree());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getRemark())) {
			siteValidation.checkMandatoryTxtbox("remark", "label.common.remark", addSenderAccountAPIReqDto.getRemark());
			siteValidation.checkSpaceValueEntered("remark", "label.common.remark", addSenderAccountAPIReqDto.getRemark());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getProcessingPartner())) {
			siteValidation.checkMandatoryTxtbox("processingPartner", "label.common.processingPartner", addSenderAccountAPIReqDto.getProcessingPartner());
			siteValidation.checkSpaceValueEntered("processingPartner", "label.common.processingPartner", addSenderAccountAPIReqDto.getProcessingPartner());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getProcessingMode())) {
			siteValidation.checkMandatoryTxtbox("processingMode", "label.common.processingMode", addSenderAccountAPIReqDto.getProcessingMode());
			siteValidation.checkSpaceValueEntered("processingMode", "label.common.processingMode", addSenderAccountAPIReqDto.getProcessingMode());
		}
		if("OEQ".equals(addSenderAccountAPIReqDto.getGroupId())) {
			siteValidation.checkMandatoryTxtbox("customerAccType", "customer Account Type", addSenderAccountAPIReqDto.getCustomerAccType());

		}

			
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		                             
		String language = SQLRepository.getDBLanguage(addSenderAccountAPIReqDto.getGroupId());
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, addSenderAccountAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+addSenderAccountAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		addSenderAccountRespDTO.setRequestId(addSenderAccountAPIReqDto.getRequestId());
		addSenderAccountRespDTO.setResponseType(addSenderAccountAPIReqDto.getRequestType());
		addSenderAccountRespDTO.setGroupId(addSenderAccountAPIReqDto.getGroupId());
		addSenderAccountRespDTO.setResponseId(addSenderAccountAPIReqDto.getRemitRequestId());

		try
		{
			loginid = usrCntrl.getLoginId(addSenderAccountAPIReqDto.getGroupId(), addSenderAccountAPIReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in Account addSenderAccount getLoginId()  ", "Account.java","AccountEP", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}
		
		int roleId = 2;
		//get userDetails
		ArrayList userData1 = new ArrayList<>();
		try
		{
			userData1 = usrCntrl.getUserDetailsFromUserId(addSenderAccountAPIReqDto.getGroupId(), addSenderAccountAPIReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getUserDetailsFromUserId()  ", "Account.java","AccountEP", t, Logger.CRITICAL,addSenderAccountAPIReqDto.getGroupId());
		}	
				
		if(userData1 != null && userData1.size() > 0)
		{
			String[] senderData = (String[])userData1.get(0);
			
			roleId = Integer.parseInt(senderData[2] == null ? "2" : senderData[2]);
		}
		
		if(roleId != 3)
		{
			ArrayList resultAccessFlags = new ArrayList();
			String accAddFlag = "N";
	
			try
			{
				resultAccessFlags = usrCntrl.getAccessFlagsForSender(addSenderAccountAPIReqDto.getGroupId(), addSenderAccountAPIReqDto.getUserId(),"");
	
				if(resultAccessFlags != null && resultAccessFlags.size() > 0)
				{
					String [] temp	= (String [])resultAccessFlags.get(0);
					accAddFlag		= temp[2];
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in Account addSenderAccount getAccessFlagsForSender()  ", "Account.java","AccountEP", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
			}
	
			if(!accAddFlag.equalsIgnoreCase("Y"))
			{
				addSenderAccountRespDTO.setErrorCode("4101");
				//addSenderAccountRespDTO.setErrorMessage("User is not allowed to add bank account");
				addSenderAccountRespDTO.setErrorMessage(EnvProperties.getMessage("message.cipaccountAdd.blocked",language));
				addSenderAccountRespDTO.setStatus("F");
				
				return addSenderAccountRespDTO;
			}
	
			ArrayList groupServiceData = new ArrayList<>();
			ArrayList usrResult = new ArrayList<>();
			
			try
			{
				groupServiceData = grpCntrl.getGroupServiceList(addSenderAccountAPIReqDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getGroupServiceList()  ",  "API_Account.java","AccountEP", t, Logger.CRITICAL,addSenderAccountAPIReqDto.getGroupId());
			}
			
			int profileUpdateAccDiff = -1; 
					
			if(groupServiceData != null && groupServiceData.size() > 0)
			{
				String[] temp = (String[])groupServiceData.get(0);
				
				profileUpdateAccDiff = Integer.parseInt(temp[13] == null ? "-1" : temp[13]);
			}
			
			if(profileUpdateAccDiff != -1 && profileUpdateAccDiff >0)
			{
				ArrayList senderData = new ArrayList();
				
				senderData.add(addSenderAccountAPIReqDto.getGroupId());
				senderData.add(addSenderAccountAPIReqDto.getUserId());
				senderData.add(""+profileUpdateAccDiff);
	
				try 
				{
					usrResult = usrCntrl.getSenderProfileUpdateDetails(senderData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling getSenderProfileUpdateDetails",  "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
				}
	
				if(null != usrResult && usrResult.size() > 0)
				{
					addSenderAccountRespDTO.setErrorCode("4109");
					addSenderAccountRespDTO.setErrorMessage("You are not allowed to add account for next "+profileUpdateAccDiff+" hours");
					addSenderAccountRespDTO.setStatus("F");
					return addSenderAccountRespDTO;
				}
				
			}
		}
		
		if(null  == addSenderAccountAPIReqDto.getNickname() || "".equals(addSenderAccountAPIReqDto.getNickname()))
		{
			com.api.remitGuru.component.util.RGUtil rgUtil = new com.api.remitGuru.component.util.RGUtil();
			addSenderAccountAPIReqDto.setNickname(""+rgUtil.generateOtp(6));
		}
		
		ArrayList<String> nickNameData = new ArrayList<String>();
		ArrayList<String> result = new ArrayList<String>();	
		
		nickNameData.add(addSenderAccountAPIReqDto.getGroupId());
		nickNameData.add(addSenderAccountAPIReqDto.getUserId());
		nickNameData.add(addSenderAccountAPIReqDto.getNickname());
		
		try
		{
			result  = accCntrl.checkBankAccNickname(nickNameData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in checkBankAccNickname ", "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}
		
		if (result != null && result.size() > 0)
		{
			addSenderAccountRespDTO.setErrorCode("4109");
			//senderBankAccNicknameRespDTO.setErrorMessage("Nick Name Already Exists");
			addSenderAccountRespDTO.setErrorMessage(EnvProperties.getMessage("message.cipaccountAddcount.nickNameAlreadyExists",language));
			addSenderAccountRespDTO.setStatus("F");
			
			return addSenderAccountRespDTO;
		}
		

		ArrayList<String> bankData = new ArrayList<String>();
		ArrayList<String> accResult = new ArrayList<String>();	
		
		bankData.add(addSenderAccountAPIReqDto.getGroupId());
		bankData.add(addSenderAccountAPIReqDto.getUserId());
		bankData.add(addSenderAccountAPIReqDto.getBankName());
		bankData.add(addSenderAccountAPIReqDto.getAccountNo());
		bankData.add(addSenderAccountAPIReqDto.getNickname());
		
		try
		{
			accResult  = accCntrl.checkDuplicateSenderAccount(bankData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in checkDuplicateSenderAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}
		
		if (accResult != null && accResult.size() > 0)
		{
			addSenderAccountRespDTO.setErrorCode("4109");
			//addSenderAccountRespDTO.setErrorMessage("Bank Details Already Added.");
			addSenderAccountRespDTO.setErrorMessage(EnvProperties.getMessage("message.cipaccountAddcount.AccountAlreadyExists",language));
			addSenderAccountRespDTO.setStatus("F");
			
			return addSenderAccountRespDTO;
		}
		
		String accountId = "";
		
		if("WISE".equalsIgnoreCase(addSenderAccountAPIReqDto.getClientId() == null ? "" : addSenderAccountAPIReqDto.getClientId()))
		{
			IntegrationService intgServ = new IntegrationService();
			
			RemitAPIResponseDTO remitDto = intgServ.refundAccounts(addSenderAccountAPIReqDto);
			
			if(null != remitDto && "S".equals(remitDto.getStatus() == null ? "" : remitDto.getStatus()))
			{
				addSenderAccountAPIReqDto.setProcessingPartner("WISE");
				accountId = (remitDto.getMessage() == null ? "" : remitDto.getMessage()).trim();
			}
			else
			{
				addSenderAccountRespDTO.setErrorCode("4109");
				addSenderAccountRespDTO.setErrorMessage((remitDto.getErrorMessage() == null ? "Something went wrong, Please try again later." : remitDto.getErrorMessage()).trim());
				addSenderAccountRespDTO.setStatus("F");
				
				return addSenderAccountRespDTO;
			}
		}
		
		reqData.add(addSenderAccountAPIReqDto.getGroupId());
		reqData.add(addSenderAccountAPIReqDto.getUserId());
		reqData.add(loginid); // loginId
		reqData.add(addSenderAccountAPIReqDto.getNickname());
		reqData.add(""+roleId); // roleId
		reqData.add(addSenderAccountAPIReqDto.getCountryCode());
		reqData.add(addSenderAccountAPIReqDto.getCurrencyCode());
		reqData.add("N"); // outwardFlag
		reqData.add(addSenderAccountAPIReqDto.getAccountHolder());
		reqData.add(addSenderAccountAPIReqDto.getBankName()); // 10
		reqData.add(addSenderAccountAPIReqDto.getAccountNo());
		reqData.add(addSenderAccountAPIReqDto.getAccountType());
		reqData.add(addSenderAccountAPIReqDto.getProcessType());
		reqData.add(addSenderAccountAPIReqDto.getAccCurrencyCode());
		reqData.add(addSenderAccountAPIReqDto.getRoutingNumber());
		reqData.add(addSenderAccountAPIReqDto.getTransitNumber());
		reqData.add(addSenderAccountAPIReqDto.getSwiftCode());
		reqData.add(addSenderAccountAPIReqDto.getIban());
		reqData.add(addSenderAccountAPIReqDto.getBsbCode());
		reqData.add(addSenderAccountAPIReqDto.getSortCode()); // 20
		reqData.add(addSenderAccountAPIReqDto.getIfsc());
		reqData.add(addSenderAccountAPIReqDto.getBankNumber());
		reqData.add(addSenderAccountAPIReqDto.getBranchCode());
		reqData.add(addSenderAccountAPIReqDto.getBankBranch());
		reqData.add(addSenderAccountAPIReqDto.getBankCity());
		reqData.add(addSenderAccountAPIReqDto.getBankState());
		reqData.add(addSenderAccountAPIReqDto.getBankCountry());
		reqData.add(""); // creditValue
		reqData.add(""); // creditValue2
		reqData.add(""); // creditValue3   // 30
		reqData.add(""); // debitValue
		reqData.add("0"); // noOfAttempts
		reqData.add(addSenderAccountAPIReqDto.getIsSwiftCodeValid());
		reqData.add("N"); // isSameBank
		reqData.add(addSenderAccountAPIReqDto.getIsDefaultAcc());
		reqData.add(""); // txnPurpose
		reqData.add(addSenderAccountAPIReqDto.getTncAgree());
		reqData.add("A"); // authStatus
		reqData.add("R"); // recordStatus
		reqData.add(addSenderAccountAPIReqDto.getRemark()); // 40
		reqData.add("Y"); // isActive
		reqData.add(addSenderAccountAPIReqDto.getUserId());
		reqData.add(""); // updatedBy
		reqData.add(""); // authorizedBy
		reqData.add(""); // userRole
		reqData.add(addSenderAccountAPIReqDto.getProcessingPartner());
		reqData.add(addSenderAccountAPIReqDto.getProcessingMode());
		reqData.add(""); // verifiedBy
		reqData.add(accountId == null ? "" : accountId); // field1
		reqData.add((addSenderAccountAPIReqDto.getBankAddress() == null ? "" : addSenderAccountAPIReqDto.getBankAddress()).trim()); // field2  // 50
		if("OEQ".equals(addSenderAccountAPIReqDto.getGroupId())) {
			reqData.add((addSenderAccountAPIReqDto.getCustomerAccType() == null ? "" : addSenderAccountAPIReqDto.getCustomerAccType()).trim()); // CustomerAccType  // 51
	
		}

			
		int addResult = -1;
		try {
		   
		    addResult = accCntrl.addSenderAccount(reqData);
		} catch (Throwable t) {
		    Logger.log("4003 Error in addSenderAccount","API_Account.java","AccountEP",t,Logger.CRITICAL,addSenderAccountAPIReqDto.getGroupId()   );
		}

		if(addResult > 0)
		{			
			addSenderAccountRespDTO.setSendAccId( ""+addResult);
			addSenderAccountRespDTO.setStatus("S");
			//addSenderAccountRespDTO.setMessage("Record Added Successfully");
			addSenderAccountRespDTO.setMessage(EnvProperties.getMessage("message.cipaccountAdd.success_"+addSenderAccountAPIReqDto.getGroupId(),language));
		}
		else
		{
			addSenderAccountRespDTO.setErrorCode("4004");
			addSenderAccountRespDTO.setErrorMessage(EnvProperties.getMessage("message.recordAdd.Fail_"+addSenderAccountAPIReqDto.getGroupId(), language));
			addSenderAccountRespDTO.setStatus("F");
		}
		
		return addSenderAccountRespDTO;
	}

	public UserDataListResponseDTO getSenderAccountList(SenderAccountListRequestDTO senderAccountListAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO senderAccountListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		ArrayList<Map<String,String>> senderAccList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(senderAccountListAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(senderAccountListAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(senderAccountListAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(senderAccountListAPIReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", senderAccountListAPIReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", senderAccountListAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", senderAccountListAPIReqDto.getUserId());	
		
		//siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", senderAccountListAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", senderAccountListAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", senderAccountListAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", senderAccountListAPIReqDto.getCountryCode(), 2 ,2);
		
		if(!"".equals(senderAccountListAPIReqDto.getFavouriteFlag())) {
			siteValidation.checkSpaceValueEntered("favouriteFlag", "label.common.favouriteFlag", senderAccountListAPIReqDto.getFavouriteFlag());
			siteValidation.checkNumericValue("favouriteFlag", "label.common.favouriteFlag", senderAccountListAPIReqDto.getFavouriteFlag());
		}
		
		if(!"".equals(senderAccountListAPIReqDto.getStartIndex())) {
			siteValidation.checkMandatoryTxtbox("startIndex", "label.common.startIndex", senderAccountListAPIReqDto.getStartIndex());
			siteValidation.checkSpaceValueEntered("startIndex", "label.common.startIndex", senderAccountListAPIReqDto.getStartIndex());
			siteValidation.checkNumericValue("startIndex", "label.common.startIndex", senderAccountListAPIReqDto.getStartIndex());
		}
		
		if(!"".equals(senderAccountListAPIReqDto.getRecordsPerRequest())) {
			siteValidation.checkMandatoryTxtbox("recordsPerRequest", "label.common.startIndex", senderAccountListAPIReqDto.getRecordsPerRequest());
			siteValidation.checkSpaceValueEntered("recordsPerRequest", "label.common.startIndex", senderAccountListAPIReqDto.getRecordsPerRequest());
			siteValidation.checkNumericValue("recordsPerRequest", "label.common.recordsPerRequest", senderAccountListAPIReqDto.getRecordsPerRequest());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(senderAccountListAPIReqDto.getGroupId());
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, senderAccountListAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+senderAccountListAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		senderAccountListRespDTO.setRequestId(senderAccountListAPIReqDto.getRequestId());
		senderAccountListRespDTO.setResponseType(senderAccountListAPIReqDto.getRequestType());
		senderAccountListRespDTO.setGroupId(senderAccountListAPIReqDto.getGroupId());
		senderAccountListRespDTO.setResponseId(senderAccountListAPIReqDto.getRemitRequestId());
		
		try
		{
			result  = accCntrl.getSenderAccountList(senderAccountListAPIReqDto.getGroupId(), senderAccountListAPIReqDto.getUserId(), senderAccountListAPIReqDto.getCountryCode());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getSenderAccountList ", "API_Account.java","AccountEP", t, Logger.CRITICAL, senderAccountListAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			//Code For Pagenation
			int vRecSize = 0;
			int startIndex = 0;
			int recPos = 0;
			int limit = 0;
			String sIndex = (senderAccountListAPIReqDto.getStartIndex() == null || "".equals(senderAccountListAPIReqDto.getStartIndex())) ? "0" : senderAccountListAPIReqDto.getStartIndex(); 
			
			int recPerPg = Integer.parseInt(""+ ((senderAccountListAPIReqDto.getRecordsPerRequest() == null ||  "".equals(senderAccountListAPIReqDto.getRecordsPerRequest())) ? "5" : senderAccountListAPIReqDto.getRecordsPerRequest())) ;
			if(!sIndex.equals("-1"))
			{
				if(sIndex == null)
					startIndex = 0;			
				else{
					startIndex = Integer.parseInt(sIndex);
				}
				if(result != null){
					vRecSize = result.size();
				}
				limit = startIndex + recPerPg;
	
				if ((startIndex + recPerPg) >= vRecSize){
					limit = vRecSize;
					senderAccountListRespDTO.setHasNext("0");
				}
				else
					senderAccountListRespDTO.setHasNext(""+vRecSize);
			}
			else
			{
				startIndex = 0 ;
				limit = result.size();
				senderAccountListRespDTO.setHasNext("0");
			}
			//Code End For Pagenation
			
			if(startIndex < limit)
			{
				if(result != null && result.size() > 0)
				{
					for(int i=startIndex;i<limit;i++)
					//for(int i=0;i<result.size();i++)
					{
						String [] temp	= (String [])result.get(i);	
						
						String accNo 	 = temp[10] == null ? "" : temp[10];
						String routingNo = temp[16] == null ? "" : temp[16];
							
						Map<String, String> senderAccMap = new HashMap<String, String>();
						
						senderAccMap.put("sendAccId", temp[0] == null ? "" : temp[0]);
						senderAccMap.put("sendCountry", temp[4] == null ? "" : temp[4] + "-" + temp[5]);
						senderAccMap.put("accountHolderName", temp[8] == null ? "" : temp[8]);
						senderAccMap.put("nickName", temp[7] == null ? "" : temp[7]);
						senderAccMap.put("bankName", temp[9] == null ? "" : temp[9]);
						//senderAccMap.put("accountNo", temp[10] == null ? "" : temp[10]);
						
						if(accNo.length() > 4)
							senderAccMap.put("accountNo", "********" + accNo.substring(accNo.length()-4, accNo.length()));
						else
							senderAccMap.put("accountNo", "********" + accNo);
						
						senderAccMap.put("unMaskedAccountNo",accNo);
						
						senderAccMap.put("accountStatus", temp[12] == null ? "" : temp[12]);
						senderAccMap.put("processingPartner", temp[13] == null ? "" : temp[13]);
						senderAccMap.put("createdDate", temp[14] == null ? "" : temp[14]);
						senderAccMap.put("sortCode", temp[15] == null ? "" : temp[15]);
						
						if(routingNo.length() > 4)
							senderAccMap.put("routingNumber", "********" + routingNo.substring(routingNo.length()-4, routingNo.length()));
						else
							senderAccMap.put("routingNumber", "********" + routingNo);
						
						String recordToken = "";
						try
						{	
							EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //userDataListReqDto.getGroupId());
							recordToken = encDec.encryptString(temp[2] + "~" + temp[0]);
						}
						catch(Throwable t)
						{
							recordToken = "";
							Logger.log("Error while encrypting decrypting data", "API_Account.java", "AccountEP", t, Logger.CRITICAL,senderAccountListAPIReqDto.getGroupId());
						}
						
						if("OEQ".equals(senderAccountListAPIReqDto.getGroupId()))
						{
							RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
							EquitasIntegrationRequestDTO remitAPIReqDTO = new EquitasIntegrationRequestDTO();
							remitAPIReqDTO.setGroupId(senderAccountListAPIReqDto.getGroupId());
							remitAPIReqDTO.setAccountId(accNo);
							EquitasIntegrationService equitService = new EquitasIntegrationService();
							remitAPIResDTO = equitService.fetchBalance(remitAPIReqDTO);
							String field1Data = "0";
							
							try
							{
								field1Data  = accCntrl.getUpdatedAccountBalance(senderAccountListAPIReqDto.getGroupId(), senderAccountListAPIReqDto.getUserId(), accNo);
							}
							catch(Throwable t)
							{	
								Logger.log("4003 Error in getSenderAccountList ", "API_Account.java","AccountEP", t, Logger.CRITICAL, senderAccountListAPIReqDto.getGroupId());
							}
							senderAccMap.put("field1",field1Data);
							senderAccMap.put("customerAccType",temp[26] == null ? "" : temp[26]);
						}
						else
						{
							senderAccMap.put("field1",temp[18] == null ? "" : temp[18]);
						}
						
						senderAccMap.put("recordToken",recordToken);
						senderAccMap.put("processType",temp[17] == null ? "" : temp[17]);
						senderAccMap.put("branchCode",temp[19] == null ? "" : temp[19]);
						senderAccMap.put("bankBranch",temp[20] == null ? "" : temp[20]);
						senderAccMap.put("bankCity",temp[22] == null ? "" : temp[22]);
						senderAccMap.put("bankState",temp[23] == null ? "" : temp[23]);
						senderAccMap.put("bankCountry",temp[24] == null ? "" : temp[24]);
						senderAccMap.put("bankAddress",temp[25] == null ? "" : temp[25]);
						senderAccMap.put("bankNumber",temp[27] == null ? "" : temp[27]);
						
						senderAccList.add(senderAccMap);				
					}
			
					senderAccountListRespDTO.setHasNext("0");
					senderAccountListRespDTO.setResponseData(senderAccList);
					senderAccountListRespDTO.setStatus("S");
					senderAccountListRespDTO.setMessage("Success");
				}
				else
				{
					senderAccountListRespDTO.setErrorCode("4003");
					senderAccountListRespDTO.setErrorMessage(EnvProperties.getMessage("message.cipaccount.NoRecordFound_"+senderAccountListAPIReqDto.getGroupId(),language));
					senderAccountListRespDTO.setStatus("F");
				}
			}
			else
			{
				senderAccountListRespDTO.setErrorCode("4003");
				senderAccountListRespDTO.setErrorMessage(EnvProperties.getMessage("message.cipaccount.NoRecordFound_"+senderAccountListAPIReqDto.getGroupId(),language));
				senderAccountListRespDTO.setStatus("F");
			}
		}
		else
		{
			senderAccountListRespDTO.setErrorCode("4003");
			senderAccountListRespDTO.setErrorMessage(EnvProperties.getMessage("message.cipaccount.NoRecordFound_"+senderAccountListAPIReqDto.getGroupId(),language));
			senderAccountListRespDTO.setStatus("F");
		}
		
		return senderAccountListRespDTO;
	}

	public SenderAccountDataResponseDTO getSenderAccountData(SenderAccountDataRequestDTO senderAccountDataAPIReqDto) throws Throwable{
		
		SenderAccountDataResponseDTO senderAccountDataRespDTO = new SenderAccountDataResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		ArrayList<Map<String,String>> senderAccListDtls = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(senderAccountDataAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(senderAccountDataAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(senderAccountDataAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(senderAccountDataAPIReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", senderAccountDataAPIReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", senderAccountDataAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", senderAccountDataAPIReqDto.getUserId());			

		siteValidation.checkMandatoryTxtbox("sendAccId", "sendAccId", senderAccountDataAPIReqDto.getSendAccId());
		siteValidation.checkSpaceValueEntered("sendAccId", "sendAccId", senderAccountDataAPIReqDto.getSendAccId());
		siteValidation.checkNumberValue("sendAccId", "sendAccId", senderAccountDataAPIReqDto.getSendAccId());
		siteValidation.validateLength("sendAccId", "sendAccId", senderAccountDataAPIReqDto.getSendAccId(),1,10);
		
		siteValidation.checkMandatoryTxtbox("recordToken", "recordToken",senderAccountDataAPIReqDto.getRecordToken());
		siteValidation.checkSpaceValueEntered("recordToken", "recordToken",senderAccountDataAPIReqDto.getRecordToken());
	
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(senderAccountDataAPIReqDto.getGroupId());                      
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, senderAccountDataAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+senderAccountDataAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		senderAccountDataRespDTO.setRequestId(senderAccountDataAPIReqDto.getRequestId());
		senderAccountDataRespDTO.setResponseType(senderAccountDataAPIReqDto.getRequestType());
		senderAccountDataRespDTO.setGroupId(senderAccountDataAPIReqDto.getGroupId());
		senderAccountDataRespDTO.setResponseId(senderAccountDataAPIReqDto.getRemitRequestId());
		
		String recordToken = "";
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			recordToken = encDec.decryptString(senderAccountDataAPIReqDto.getRecordToken());
		}
		catch(Throwable t)
		{
			recordToken = "";
			Logger.log("Error while decrypting data senderAccountDataAPIReqDto getRecordToken ", "API_Account.java", "AccountEP", t, Logger.CRITICAL,senderAccountDataAPIReqDto.getGroupId());
		}				
		
		if(recordToken == null || recordToken.equals("") || !((recordToken.split("~")[1]).equals(senderAccountDataAPIReqDto.getSendAccId()) && (recordToken.split("~")[0]).equals(senderAccountDataAPIReqDto.getUserId())))
		{
			senderAccountDataRespDTO.setErrorCode("4101");
			senderAccountDataRespDTO.setErrorMessage("Invalid Record Token");
			senderAccountDataRespDTO.setStatus("F");
			
			return senderAccountDataRespDTO;
		}
		
		try
		{
			result  = accCntrl.getSenderAccountData(senderAccountDataAPIReqDto.getGroupId(), senderAccountDataAPIReqDto.getUserId(), senderAccountDataAPIReqDto.getSendAccId());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getSenderAccountData ", "API_Account.java","AccountEP", t, Logger.CRITICAL, senderAccountDataAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{
				String [] temp	= (String [])result.get(0);
				
				String accNo 		= temp[11] == null ? "" : temp[11];
				String routingNo 	= temp[15] == null ? "" : temp[15];
				
				senderAccountDataRespDTO.setNickName(temp[8] == null ? "" : temp[8]);
				senderAccountDataRespDTO.setCountryCode(temp[4] == null ? "" : temp[4]);
				senderAccountDataRespDTO.setCurrencyCode(temp[5] == null ? "" : temp[5]);
				senderAccountDataRespDTO.setAccountHolder(temp[9] == null ? "" : temp[9]);
				senderAccountDataRespDTO.setBankCode(temp[21] == null ? "" : temp[21]);
				senderAccountDataRespDTO.setBankName(temp[10] == null ? "" : temp[10]);
				
				/*if(accNo.length() > 4)
					senderAccountDataRespDTO.setAccountNo("********" + accNo.substring(accNo.length()-4, accNo.length()));
				else
					senderAccountDataRespDTO.setAccountNo("********" + accNo);*/
				if("ICA".equals(senderAccountDataAPIReqDto.getGroupId()))
				{
					if(accNo.length() > 4)
						senderAccountDataRespDTO.setAccountNo("********" + accNo.substring(accNo.length()-4, accNo.length()));
					else
						senderAccountDataRespDTO.setAccountNo("********" + accNo);
				}
				else
					senderAccountDataRespDTO.setAccountNo(accNo);
				
				senderAccountDataRespDTO.setAccountType(temp[12] == null ? "" : temp[12]);
				senderAccountDataRespDTO.setAccCurrencyCode(temp[6] == null ? "" : temp[6]);
				
				if(routingNo.length() > 4)
					senderAccountDataRespDTO.setRoutingNumber("********" + routingNo.substring(routingNo.length()-4, routingNo.length()));
				else
					senderAccountDataRespDTO.setRoutingNumber("********" + routingNo);
				
				senderAccountDataRespDTO.setTransitNumber(temp[16] == null ? "" : temp[16]);
				senderAccountDataRespDTO.setSwiftCode(temp[17] == null ? "" : temp[17]);
				senderAccountDataRespDTO.setIban(temp[18] == null ? "" : temp[18]);
				senderAccountDataRespDTO.setBsbCode(temp[19] == null ? "" : temp[19]);
				senderAccountDataRespDTO.setSortCode(temp[20] == null ? "" : temp[20]);
				senderAccountDataRespDTO.setIfsc(temp[21] == null ? "" : temp[21]);
				senderAccountDataRespDTO.setBranchCode(temp[23] == null ? "" : temp[23]);
				senderAccountDataRespDTO.setBankBranch(temp[24] == null ? "" : temp[24]);
				senderAccountDataRespDTO.setBankCity(temp[25] == null ? "" : temp[25]);
				senderAccountDataRespDTO.setBankState(temp[26] == null ? "" : temp[26]);
				senderAccountDataRespDTO.setBankCountry(temp[27] == null ? "" : temp[27]);
				senderAccountDataRespDTO.setIsDefaultAcc(temp[30] == null ? "" : temp[30]);
				senderAccountDataRespDTO.setTncagree(temp[32] == null ? "" : temp[32]);				
				senderAccountDataRespDTO.setProcessType(temp[34] == null ? "" : temp[34]);				
				senderAccountDataRespDTO.setProcessingPartner(temp[35] == null ? "" : temp[35]);				
				senderAccountDataRespDTO.setRemark(temp[33] == null ? "" : temp[33]);				
				senderAccountDataRespDTO.setRecordStatus(temp[13] == null ? "" : temp[13]);	
				senderAccountDataRespDTO.setCreatedDate(temp[42] == null ? "" : temp[42]);	
				
				if("SCB".equals(senderAccountDataAPIReqDto.getGroupId()))
					senderAccountDataRespDTO.setRoutingNumber(routingNo.trim());
				
				senderAccountDataRespDTO.setStatus("S");
				senderAccountDataRespDTO.setMessage("Success");
		}
		else
		{
			senderAccountDataRespDTO.setErrorCode("4003");
			senderAccountDataRespDTO.setErrorMessage("No Records Found");
			senderAccountDataRespDTO.setStatus("F");
		}
		
		return senderAccountDataRespDTO;
	}

	public RemitAPIResponseDTO deleteSenderAccount(SenderAccountDeleteRequestDTO senderAccountDeleteAPIReqDto) throws Throwable{
		
		RemitAPIResponseDTO senderAccountDeleteRespDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		int result = -1;
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(senderAccountDeleteAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(senderAccountDeleteAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(senderAccountDeleteAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(senderAccountDeleteAPIReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", senderAccountDeleteAPIReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", senderAccountDeleteAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", senderAccountDeleteAPIReqDto.getUserId());			

		siteValidation.checkMandatoryTxtbox("recordToken", "recordToken",senderAccountDeleteAPIReqDto.getRecordToken());
		siteValidation.checkSpaceValueEntered("recordToken", "recordToken",senderAccountDeleteAPIReqDto.getRecordToken());
	
		siteValidation.checkMandatoryTxtbox("sendAccId", "sendAccId", senderAccountDeleteAPIReqDto.getSendAccId());
		siteValidation.checkSpaceValueEntered("sendAccId", "sendAccId", senderAccountDeleteAPIReqDto.getSendAccId());
		siteValidation.checkNumberValue("sendAccId", "sendAccId", senderAccountDeleteAPIReqDto.getSendAccId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(senderAccountDeleteAPIReqDto.getGroupId());                           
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, senderAccountDeleteAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+senderAccountDeleteAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		senderAccountDeleteRespDTO.setRequestId(senderAccountDeleteAPIReqDto.getRequestId());
		senderAccountDeleteRespDTO.setResponseType(senderAccountDeleteAPIReqDto.getRequestType());
		senderAccountDeleteRespDTO.setGroupId(senderAccountDeleteAPIReqDto.getGroupId());
		senderAccountDeleteRespDTO.setResponseId(senderAccountDeleteAPIReqDto.getRemitRequestId());
		
		String recordToken = "";
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			recordToken = encDec.decryptString(senderAccountDeleteAPIReqDto.getRecordToken());
		}
		catch(Throwable t)
		{
			recordToken = "";
			Logger.log("Error while decrypting data", "API_Account.java", "AccountEP", t, Logger.CRITICAL,senderAccountDeleteAPIReqDto.getGroupId());
		}				
		
		if(recordToken == null || recordToken.equals("") || !((recordToken.split("~")[1]).equals(senderAccountDeleteAPIReqDto.getSendAccId()) && (recordToken.split("~")[0]).equals(senderAccountDeleteAPIReqDto.getUserId())))
		{
			senderAccountDeleteRespDTO.setErrorCode("4101");
			senderAccountDeleteRespDTO.setErrorMessage("Invalid Record Token");
			senderAccountDeleteRespDTO.setStatus("F");
			
			return senderAccountDeleteRespDTO;
		}
		
		try
		{
			result  = accCntrl.deleteSenderAccount(senderAccountDeleteAPIReqDto.getGroupId(), senderAccountDeleteAPIReqDto.getUserId(), senderAccountDeleteAPIReqDto.getSendAccId());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getSenderAccountData ", "API_Account.java","AccountEP", t, Logger.CRITICAL, senderAccountDeleteAPIReqDto.getGroupId());
		}
		
		if(result != -1)
		{
			senderAccountDeleteRespDTO.setStatus("S");
			senderAccountDeleteRespDTO.setMessage("Record Deleted Successfully");
		}
		else
		{
			senderAccountDeleteRespDTO.setErrorCode("4006");
			senderAccountDeleteRespDTO.setErrorMessage("Record Deletion Failed");
			senderAccountDeleteRespDTO.setStatus("F");
		}
		
		return senderAccountDeleteRespDTO;
	}

	public ValidateSwiftResponseDTO validateBankCode(ValidateSwiftRequestDTO validateSwiftAPIReqDto) throws Throwable {
		
		ValidateSwiftResponseDTO validateSwiftRespDTO = new ValidateSwiftResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String bankName = "";
		
		validateSwiftRespDTO.setRequestId(validateSwiftAPIReqDto.getRequestId());
		validateSwiftRespDTO.setResponseType(validateSwiftAPIReqDto.getRequestType());
		validateSwiftRespDTO.setGroupId(validateSwiftAPIReqDto.getGroupId());
		validateSwiftRespDTO.setResponseId(validateSwiftAPIReqDto.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(validateSwiftAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(validateSwiftAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(validateSwiftAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(validateSwiftAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", validateSwiftAPIReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", validateSwiftAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", validateSwiftAPIReqDto.getUserId());	
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", validateSwiftAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", validateSwiftAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", validateSwiftAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", validateSwiftAPIReqDto.getCountryCode(), 2 ,2);
				
		siteValidation.checkMandatoryTxtbox("bankCode", "bankCode", validateSwiftAPIReqDto.getBankCode());
		siteValidation.checkSpaceValueEntered("bankCode", "bankCode", validateSwiftAPIReqDto.getBankCode());
		siteValidation.checkIDValue("bankCode", "bankCode",validateSwiftAPIReqDto.getBankCode());
		siteValidation.validateLength("bankCode", "bankCode", validateSwiftAPIReqDto.getBankCode(), 3, 20);
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(validateSwiftAPIReqDto.getGroupId());       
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING, validateSwiftAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+validateSwiftAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		ArrayList swiftData = new ArrayList();
		
		swiftData.add(validateSwiftAPIReqDto.getGroupId());
		swiftData.add(validateSwiftAPIReqDto.getBankCode());
		swiftData.add(validateSwiftAPIReqDto.getCountryCode());
		
		try
		{
			result  = accCntrl.validateBankCode(swiftData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in validateBankCode ", "API_Account.java","AccountEP", t, Logger.CRITICAL, validateSwiftAPIReqDto.getGroupId());
		}

		String res = "F";
		
		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				bankName = temp[0] == null ? "" : temp[0];
				
				if(!"".equals(validateSwiftAPIReqDto.getBankName() == null ? "" : validateSwiftAPIReqDto.getBankName()) && bankName.equalsIgnoreCase(validateSwiftAPIReqDto.getBankName() == null ? "" : validateSwiftAPIReqDto.getBankName()))
				{
					res = "S";
					break;
				}
			}
			
			if(!"".equals(validateSwiftAPIReqDto.getBankName() == null ? "" : validateSwiftAPIReqDto.getBankName()) && "S".equalsIgnoreCase(res))
			{
				validateSwiftRespDTO.setBankName(bankName);
				//validateSwiftRespDTO.setSwiftCodeValidToken(swiftCodeValidToken);
				validateSwiftRespDTO.setStatus("S");
				validateSwiftRespDTO.setMessage("Valid Bank Code");
			}
			else if(!"".equals(validateSwiftAPIReqDto.getBankName() == null ? "" : validateSwiftAPIReqDto.getBankName()) && "F".equalsIgnoreCase(res))
			{
				validateSwiftRespDTO.setErrorCode("4170");
				//validateSwiftRespDTO.setErrorMessage("Invalid Bank Code");
				validateSwiftRespDTO.setErrorMessage(EnvProperties.getMessage("message.user.invalidSortCode",language));
				validateSwiftRespDTO.setStatus("F");
			}
			else
			{
				validateSwiftRespDTO.setBankName(bankName);
				//validateSwiftRespDTO.setSwiftCodeValidToken(swiftCodeValidToken);
				validateSwiftRespDTO.setStatus("S");
				validateSwiftRespDTO.setMessage("Valid Bank Code");
			}
		}
		else
		{
			validateSwiftRespDTO.setErrorCode("4170");
			//validateSwiftRespDTO.setErrorMessage("Invalid Bank Code");
			validateSwiftRespDTO.setErrorMessage(EnvProperties.getMessage("message.user.invalidSortCode",language));
			validateSwiftRespDTO.setStatus("F");
		}
		
		return validateSwiftRespDTO;
	}

	public RemitAPIResponseDTO checkBankAccNickname(SenderBankAccNickNameRequestDTO checkNickNameReqDto) throws Throwable {
		RemitAPIResponseDTO senderBankAccNicknameRespDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		ArrayList<String> reqData = new ArrayList<String>();
		ArrayList<String> result = new ArrayList<String>();	
		
		//****************** Verify Data in requestHandlerDataObject ******************
				
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		senderBankAccNicknameRespDTO.setRequestId(checkNickNameReqDto.getRequestId());
		senderBankAccNicknameRespDTO.setResponseType(checkNickNameReqDto.getRequestType());
		senderBankAccNicknameRespDTO.setGroupId(checkNickNameReqDto.getGroupId());
		senderBankAccNicknameRespDTO.setResponseId(checkNickNameReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", checkNickNameReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",checkNickNameReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",checkNickNameReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("nickName", "label.common.nickName", checkNickNameReqDto.getNickName());
		siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", checkNickNameReqDto.getNickName());
		siteValidation.validateNickName("nickName", "label.common.nickName", checkNickNameReqDto.getNickName());
		siteValidation.validateLength("nickName", "label.common.nickName", checkNickNameReqDto.getNickName(),2,30);
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(checkNickNameReqDto.getGroupId());                        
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, checkNickNameReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+checkNickNameReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
				
		reqData.add(checkNickNameReqDto.getGroupId());
		reqData.add(checkNickNameReqDto.getUserId());
		reqData.add(checkNickNameReqDto.getNickName());
		
		try
		{
			result  = accCntrl.checkBankAccNickname(reqData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in checkBankAccNickname ", "API_Account.java","AccountEP", t, Logger.CRITICAL, checkNickNameReqDto.getGroupId());
		}
		
		if (result != null && result.size() > 0)
		{
			senderBankAccNicknameRespDTO.setErrorCode("4109");
			//senderBankAccNicknameRespDTO.setErrorMessage("Nick Name Already Exists");
			senderBankAccNicknameRespDTO.setErrorMessage(EnvProperties.getMessage("message.cipaccountAddcount.nickNameAlreadyExists",language));
			senderBankAccNicknameRespDTO.setStatus("F");
		}
		else
		{
			senderBankAccNicknameRespDTO.setMessage("Chosen Nick Name is available");
			senderBankAccNicknameRespDTO.setStatus("S");
		}
				
		return senderBankAccNicknameRespDTO;
	}
	
	public RemitAPIResponseDTO addACHAccount(SenderACHAccountAddRequestDTO addSenderACHAccountAPIReqDto) throws SiteValidationException {
		
		SenderACHAccountAddResponseDTO addSenderACHAccountAPIResDto = new SenderACHAccountAddResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		RGUserController usrCntrl 		= new RGUserController();
		ArrayList<String> reqData	 	= new ArrayList<String>();
		ArrayList<String> sendeAccData  = new ArrayList<String>();
		String  loginid = "";
		
		//****************** Verify Data in requestHandlerDataObject ******************
		/* Hard Coded below values need to make changes as per UI*/
		
		addSenderACHAccountAPIReqDto.setTncAgree("Y");
		
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(addSenderACHAccountAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(addSenderACHAccountAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(addSenderACHAccountAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(addSenderACHAccountAPIReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", addSenderACHAccountAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",addSenderACHAccountAPIReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",addSenderACHAccountAPIReqDto.getUserId());
		
		if(!"IUS".equals(addSenderACHAccountAPIReqDto.getGroupId()))
		{
			siteValidation.checkMandatoryTxtbox("nickName", "label.common.nickName", addSenderACHAccountAPIReqDto.getNickname());
			siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", addSenderACHAccountAPIReqDto.getNickname());
			siteValidation.validateNickName("nickName", "label.common.nickName", addSenderACHAccountAPIReqDto.getNickname());
			siteValidation.validateLength("nickName", "label.common.nickName", addSenderACHAccountAPIReqDto.getNickname(),2,30);
			
			siteValidation.checkMandatoryTxtbox("accountHolder", "label.common.accountHolderName", addSenderACHAccountAPIReqDto.getAccountHolder());
			siteValidation.checkSpaceValueEntered("accountHolder", "label.common.accountHolderName", addSenderACHAccountAPIReqDto.getAccountHolder());
			siteValidation.validateName("accountHolder", "label.common.accountHolderName", addSenderACHAccountAPIReqDto.getAccountHolder());
			
		}
		
		siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", addSenderACHAccountAPIReqDto.getBankName());
		siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", addSenderACHAccountAPIReqDto.getBankName());
		siteValidation.validateBankName("bankName", "label.common.bankName", addSenderACHAccountAPIReqDto.getBankName());
		siteValidation.validateLength("bankName", "label.common.bankName", addSenderACHAccountAPIReqDto.getBankName(),1,100);
		
		siteValidation.checkMandatoryTxtbox("routingNumber", "label.common.routingNumber", addSenderACHAccountAPIReqDto.getRoutingNumber());
		siteValidation.checkSpaceValueEntered("routingNumber", "label.common.routingNumber", addSenderACHAccountAPIReqDto.getRoutingNumber());
		siteValidation.checkNumericValue("routingNumber", "label.common.routingNumber", addSenderACHAccountAPIReqDto.getRoutingNumber());
		siteValidation.validateLength("routingNumber", "label.common.routingNumber", addSenderACHAccountAPIReqDto.getRoutingNumber(),9,9);
	
		if(!"".equals(addSenderACHAccountAPIReqDto.getRoutingNumber()))
		{
			if(((addSenderACHAccountAPIReqDto.getRoutingNumber()).length()) != 9)
			{
				Map<String, String> map = new HashMap<String, String>();
				map.put("context","label.common.routingNumber");
				map.put("length","9");
				siteValidation.addErrorMessage("routingNumber", "constraint.ExactLength.violated", map, addSenderACHAccountAPIReqDto.getRoutingNumber());
			}
			else
			{
				/* 
				 * to check validity of the ABA routing no entered for US accounts.
				 * logic is -
				 * The first digit should be multiplied by 3, the second by 7, the third by 1, 
				 * the fourth by 3, the fifth by 7, the sixth by 1, 
				 * the seventh by 3, the eighth by 7 and the ninth digit by 1. 
				 * All these products should then be added up. 
				 * If this sum is a multiple of 10, the number should be accepted as a valid ABA routing number
				 *
				 * 
				 */
				if("CA".equals(addSenderACHAccountAPIReqDto.getCountryCode()))
				{
					if( siteValidation.checkNumericValue("routingNumber", "Routing Number", addSenderACHAccountAPIReqDto.getRoutingNumber()))
					{
						if((!(Character.getNumericValue((addSenderACHAccountAPIReqDto.getRoutingNumber()).charAt(0) ) == 0 || Character.getNumericValue((addSenderACHAccountAPIReqDto.getRoutingNumber()).charAt(0)) == 2 || Character.getNumericValue( (addSenderACHAccountAPIReqDto.getRoutingNumber()).charAt(0) ) ==3 || Character.getNumericValue((addSenderACHAccountAPIReqDto.getRoutingNumber()).charAt(0) )==6 || Character.getNumericValue((addSenderACHAccountAPIReqDto.getRoutingNumber()).charAt(0) )== 8 || Character.getNumericValue((addSenderACHAccountAPIReqDto.getRoutingNumber()).charAt(0) )== 5)))
						{
							siteValidation.addErrorMessage("routingNumber", "constraint.AssertValid.violated", "context", "label.common.routingNumber",addSenderACHAccountAPIReqDto.getRoutingNumber());
						}
					}

				}
			}
		}
		
		siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", addSenderACHAccountAPIReqDto.getAccountNo());
		siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", addSenderACHAccountAPIReqDto.getAccountNo());
		siteValidation.checkNumericValue("accountNo", "label.common.accountNo", addSenderACHAccountAPIReqDto.getAccountNo());
		
		siteValidation.checkMandatoryTxtbox("accountType", "label.common.accountType", addSenderACHAccountAPIReqDto.getAccountType());
		siteValidation.checkSpaceValueEntered("accountType", "label.common.accountType", addSenderACHAccountAPIReqDto.getAccountType());
		siteValidation.checkStringValue("accountType", "label.common.accountType", addSenderACHAccountAPIReqDto.getAccountType());
		siteValidation.validateLength("accountType", "label.common.accountType", addSenderACHAccountAPIReqDto.getAccountType(),1,2);
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", addSenderACHAccountAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", addSenderACHAccountAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", addSenderACHAccountAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", addSenderACHAccountAPIReqDto.getCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("currencyCode", "label.common.currencyCode", addSenderACHAccountAPIReqDto.getCurrencyCode());
		siteValidation.checkSpaceValueEntered("currencyCode", "label.common.currencyCode", addSenderACHAccountAPIReqDto.getCurrencyCode());
		siteValidation.checkStringValue("currencyCode", "label.common.currencyCode", addSenderACHAccountAPIReqDto.getCurrencyCode());
		siteValidation.validateLength("currencyCode", "label.common.currencyCode", addSenderACHAccountAPIReqDto.getCurrencyCode(), 3 ,3);
		
		siteValidation.checkMandatoryTxtbox("tncAgree", "label.common.tncAgree", addSenderACHAccountAPIReqDto.getTncAgree());
		siteValidation.checkSpaceValueEntered("tncAgree", "label.common.tncAgree", addSenderACHAccountAPIReqDto.getTncAgree());	
		
		if(null != addSenderACHAccountAPIReqDto.getProcessType() && !"".equals(addSenderACHAccountAPIReqDto.getProcessType())) {
			siteValidation.checkMandatoryTxtbox("processType", "label.common.processType", addSenderACHAccountAPIReqDto.getProcessType());
			siteValidation.checkSpaceValueEntered("processType", "label.common.processType", addSenderACHAccountAPIReqDto.getProcessType());
			siteValidation.checkStringValue("processType", "label.common.processType", addSenderACHAccountAPIReqDto.getProcessType());
		}
		
		if("IFR".equals(addSenderACHAccountAPIReqDto.getGroupId()) || "RRR".equals(addSenderACHAccountAPIReqDto.getGroupId()) || "C2R".equals(addSenderACHAccountAPIReqDto.getGroupId()))
		{
			siteValidation.checkMandatoryTxtbox("idPayment", "idPayment", addSenderACHAccountAPIReqDto.getIdPayment());
			siteValidation.checkSpaceValueEntered("idPayment", "idPayment", addSenderACHAccountAPIReqDto.getIdPayment());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(addSenderACHAccountAPIReqDto.getGroupId());       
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, addSenderACHAccountAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+addSenderACHAccountAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		addSenderACHAccountAPIResDto.setRequestId(addSenderACHAccountAPIReqDto.getRequestId());
		addSenderACHAccountAPIResDto.setResponseType(addSenderACHAccountAPIReqDto.getRequestType());
		addSenderACHAccountAPIResDto.setGroupId(addSenderACHAccountAPIReqDto.getGroupId());
		addSenderACHAccountAPIResDto.setResponseId(addSenderACHAccountAPIReqDto.getRemitRequestId());

		if(!("CA".equals(addSenderACHAccountAPIReqDto.getCountryCode()) || "US".equals(addSenderACHAccountAPIReqDto.getCountryCode())))
		{
			addSenderACHAccountAPIResDto.setErrorCode("4004");
			addSenderACHAccountAPIResDto.setErrorMessage("ACH account addition is not available.");
			addSenderACHAccountAPIResDto.setStatus("F");
			
			return  addSenderACHAccountAPIResDto;
		}
		
		if("IUS".equals(addSenderACHAccountAPIReqDto.getGroupId()))
		{
			ArrayList senderData = new ArrayList(); 
			
			try
			{
				senderData  = usrCntrl.getSenderDetails(addSenderACHAccountAPIReqDto.getGroupId(), "", addSenderACHAccountAPIReqDto.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getSenderDetails()  ", "API_User.java","UserEP", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
			}
	
			if(senderData != null && senderData.size() > 0)
			{	
				String [] temp	= (String [])senderData.get(0);	
				
				Integrations intg = new Integrations();
				
				String fullName = intg.getFullName(temp[0] == null ? "" : temp[0], temp[1] == null ? "" : temp[1], temp[2] == null ? "" : temp[2], " ");
				
				addSenderACHAccountAPIReqDto.setAccountHolder(fullName.trim());
				loginid = temp[65] == null ? "" : temp[65];
			}
			
			com.api.remitGuru.component.util.RGUtil rgUtil = new com.api.remitGuru.component.util.RGUtil();
			addSenderACHAccountAPIReqDto.setNickname(""+rgUtil.generateOtp(6));
		}
		else
		{
			try
			{
				loginid = usrCntrl.getLoginId(addSenderACHAccountAPIReqDto.getGroupId(), addSenderACHAccountAPIReqDto.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in Account getLoginId()  ", "Account.java","AccountEP", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
			}
			
			ArrayList<String> nickNameData 	 = new ArrayList<String>();
			ArrayList<String> resultNickName = new ArrayList<String>();	
			
			nickNameData.add(addSenderACHAccountAPIReqDto.getGroupId());
			nickNameData.add(addSenderACHAccountAPIReqDto.getUserId());
			nickNameData.add(addSenderACHAccountAPIReqDto.getNickname());
			nickNameData.add("");
			
			try
			{
				resultNickName  = accCntrl.checkAchAccNickname(nickNameData);
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in checkAchAccNickname ", "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
			}
			
			if (resultNickName != null && resultNickName.size() > 0)
			{
				addSenderACHAccountAPIResDto.setErrorCode("4109");
				//addSenderACHAccountAPIResDto.setErrorMessage("Nick Name Already Exists");
				addSenderACHAccountAPIResDto.setErrorMessage(EnvProperties.getMessage("message.achaccountAddcount.nickNameAlreadyExists",language));
				addSenderACHAccountAPIResDto.setStatus("F");
				
				return addSenderACHAccountAPIResDto;
			}
		}
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		String processType = "";
		
		/*ArrayList routData = new ArrayList();
		routData.add(addSenderACHAccountAPIReqDto.getGroupId());
		routData.add(addSenderACHAccountAPIReqDto.getCountryCode());
		routData.add(addSenderACHAccountAPIReqDto.getRoutingNumber());*/
		
		try
		{
			result  = accCntrl.getRoutingNumberData(addSenderACHAccountAPIReqDto.getGroupId(), addSenderACHAccountAPIReqDto.getCountryCode(), addSenderACHAccountAPIReqDto.getRoutingNumber()); //getRoutingList(routData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getRoutingNumberData ", "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
		}
		
		if(result != null && result.size() > 0)
		{	
			String isYodleeSupported = "N";
			String [] temp	= (String [])result.get(0);
				
			isYodleeSupported = (temp[2] == null ? "" : temp[2]);
			
			if(isYodleeSupported.equals("Y"))
				processType = "YODLEE";			
			else
				processType = "ACH";
		}		
		else
		{
			processType = "ACH" ;
			
			if("IUS".equals(addSenderACHAccountAPIReqDto.getGroupId()))
			{
				addSenderACHAccountAPIResDto.setErrorCode("4110");
				addSenderACHAccountAPIResDto.setErrorMessage("Invalid Routing Number. Account cannot be added.");
				addSenderACHAccountAPIResDto.setStatus("F");
				
				return addSenderACHAccountAPIResDto;
			}
		}
		
		reqData.add(addSenderACHAccountAPIReqDto.getGroupId());//0
		reqData.add(addSenderACHAccountAPIReqDto.getUserId());//1
		reqData.add(loginid); // 2
		reqData.add("2"); // 3
		reqData.add("SEND"); // 4
		reqData.add(addSenderACHAccountAPIReqDto.getAccountHolder());//5
		reqData.add(addSenderACHAccountAPIReqDto.getBankName()); // 6
		reqData.add(addSenderACHAccountAPIReqDto.getRoutingNumber());//7
		reqData.add(addSenderACHAccountAPIReqDto.getAccountNo().trim());//8
		reqData.add(addSenderACHAccountAPIReqDto.getAccountType());//9
		reqData.add(addSenderACHAccountAPIReqDto.getCountryCode());//10
		reqData.add(addSenderACHAccountAPIReqDto.getCurrencyCode());//11
		reqData.add(addSenderACHAccountAPIReqDto.getTncAgree());//12
		reqData.add(addSenderACHAccountAPIReqDto.getSSN() == null ? "" : addSenderACHAccountAPIReqDto.getSSN() );//13
		reqData.add(processType);//14
		reqData.add(addSenderACHAccountAPIReqDto.getSin() == null ? "" : addSenderACHAccountAPIReqDto.getSin());//15
		reqData.add(addSenderACHAccountAPIReqDto.getNickname());//16
		reqData.add(addSenderACHAccountAPIReqDto.getPublic_token());//17 ViAmerica Token
		reqData.add(addSenderACHAccountAPIReqDto.getAccountid());//18 ViAmercia Account Id
		reqData.add(addSenderACHAccountAPIReqDto.getIdPayment());//19 ViAmercia Id Payment
		reqData.add("");//20

		int[] addResult = new int[2];
		
		addResult[0] = -1;
		addResult[1] = -1;
				
		try
		{
			addResult  = accCntrl.addAccount(reqData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in addAchAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
		}
				
		Logger.log("addSenderACHAccount  addResult[0]:"+addResult[0] +" addResult[1] : " +addResult[1], "API_Account.java","AccountEP", null, Logger.INFO, addSenderACHAccountAPIReqDto.getGroupId());
		
		if(addResult[1] > 0)
		{
			addSenderACHAccountAPIResDto.setACHAccId( ""+addResult[1]);
			addSenderACHAccountAPIResDto.setStatus("S");
			addSenderACHAccountAPIResDto.setProcessType(processType);
			//addSenderACHAccountAPIResDto.setMessage("Record Added Successfully");
			addSenderACHAccountAPIResDto.setMessage(EnvProperties.getMessage("message.achaccountAddcount.Success",language));
		}
		else if(addResult[0] == -9)
		{
			addSenderACHAccountAPIResDto.setErrorCode("4004");
			//addSenderACHAccountAPIResDto.setErrorMessage("Account Already Exists");
			addSenderACHAccountAPIResDto.setErrorMessage(EnvProperties.getMessage("message.achaccountAddcount.AccountAlreadyExists",language));			
			addSenderACHAccountAPIResDto.setStatus("F");
		}
		else
		{
			addSenderACHAccountAPIResDto.setErrorCode("4004");
			addSenderACHAccountAPIResDto.setErrorMessage("Record Addition Failed");
			addSenderACHAccountAPIResDto.setStatus("F");
		}
		
		/*YodleeIntegrations yodIntegrations = new YodleeIntegrations();
		
		String yodLoginRes = "";
		String achAccId = ""+addResult[1];
		
		if(addResult[1] > 0 && "YODLEE".equals(processType))
		{
			try
			{
				yodLoginRes = yodIntegrations.YodleeCobLoginIntegration(achAccId,addSenderACHAccountAPIReqDto.getGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in calling YodleeCobLoginIntegration ", "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
			}
		}
		Logger.log("COB Login response :"+ yodLoginRes, "API_Account.java", "AccountEP", null, Logger.INFO, addSenderACHAccountAPIReqDto.getGroupId());
		
		String cobrandId = "",cobSessionToken = "",integrationFlag = "";
		
		if(yodLoginRes.indexOf("~") > -1)
		{
			String temp[] = yodLoginRes.split("~", -1);
			
			integrationFlag = temp[0] == null ? "" : temp[0];
			yodLoginRes 	= temp[1] == null ? "" : temp[1];
			cobrandId 		= temp[2] == null ? "" : temp[2];
			cobSessionToken = temp[3] == null ? "" : temp[3];				
		}
		
		Logger.log("after split Yodlee COB response : " + yodLoginRes + "\n integrationFlag : " +integrationFlag + "\n cobrandId : " + cobrandId + "\n cobSessionToken : " + cobSessionToken , "API_Account.jsp", "AccountEP", null, Logger.INFO, addSenderACHAccountAPIReqDto.getGroupId());
		*/
		return addSenderACHAccountAPIResDto;
	}
		
	public UserDataListResponseDTO getACHAccountList(ACHAccountListRequestDTO achAccountListRequestDTO) throws Throwable {
		
		UserDataListResponseDTO achAccountListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		ArrayList<Map<String,String>> achAccList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(achAccountListRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(achAccountListRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(achAccountListRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(achAccountListRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", achAccountListRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",achAccountListRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",achAccountListRequestDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", achAccountListRequestDTO.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", achAccountListRequestDTO.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", achAccountListRequestDTO.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", achAccountListRequestDTO.getCountryCode(), 2 ,2);
		
		if(!"".equals(achAccountListRequestDTO.getStartIndex())) {
			siteValidation.checkMandatoryTxtbox("startIndex", "label.common.startIndex", achAccountListRequestDTO.getStartIndex());
			siteValidation.checkSpaceValueEntered("startIndex", "label.common.startIndex", achAccountListRequestDTO.getStartIndex());
			siteValidation.checkNumericValue("startIndex", "label.common.startIndex", achAccountListRequestDTO.getStartIndex());
		}
		
		if(!"".equals(achAccountListRequestDTO.getRecordsPerRequest())) {
			siteValidation.checkMandatoryTxtbox("recordsPerRequest", "label.common.startIndex", achAccountListRequestDTO.getRecordsPerRequest());
			siteValidation.checkSpaceValueEntered("recordsPerRequest", "label.common.startIndex", achAccountListRequestDTO.getRecordsPerRequest());
			siteValidation.checkNumericValue("recordsPerRequest", "label.common.recordsPerRequest", achAccountListRequestDTO.getRecordsPerRequest());
		}
		
		if(!"".equals(achAccountListRequestDTO.getRecvNickName())) {
			siteValidation.checkSpaceValueEntered("recvNickName", "recvNickName", achAccountListRequestDTO.getRecvNickName());
			siteValidation.validateNickName("recvNickName", "recvNickName", achAccountListRequestDTO.getRecvNickName());
		}
		
		if(!"".equals(achAccountListRequestDTO.getIsSameBank())) {
			siteValidation.checkSpaceValueEntered("isSameBank", "isSameBank", achAccountListRequestDTO.getIsSameBank());
			siteValidation.checkStringValue("isSameBank", "isSameBank", achAccountListRequestDTO.getIsSameBank());
			siteValidation.validateLength("isSameBank", "isSameBank", achAccountListRequestDTO.getIsSameBank(),1,1);
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(achAccountListRequestDTO.getGroupId());   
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, achAccountListRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+achAccountListRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		achAccountListRespDTO.setRequestId(achAccountListRequestDTO.getRequestId());
		achAccountListRespDTO.setResponseType(achAccountListRequestDTO.getRequestType());
		achAccountListRespDTO.setGroupId(achAccountListRequestDTO.getGroupId());
		achAccountListRespDTO.setResponseId(achAccountListRequestDTO.getRemitRequestId());
		
		try
		{
			result  = accCntrl.getAccountList(achAccountListRequestDTO.getGroupId(), achAccountListRequestDTO.getUserId(), achAccountListRequestDTO.getCountryCode(),achAccountListRequestDTO.getRecvNickName() == null ? "" : achAccountListRequestDTO.getRecvNickName(),achAccountListRequestDTO.getStatusFlag() == null ? "" : achAccountListRequestDTO.getStatusFlag(),achAccountListRequestDTO.getIsSameBank() == null ? "" : achAccountListRequestDTO.getIsSameBank());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getAccountList ", "API_Account.java","AccountEP", t, Logger.CRITICAL, achAccountListRequestDTO.getGroupId());
		}
		
		if(!(null != result && result.size() > -1) && null != achAccountListRequestDTO.getClientId() && "VIAMERICAS".equalsIgnoreCase(achAccountListRequestDTO.getClientId()) && "RXM".equals(achAccountListRequestDTO.getGroupId()))
		{
			SenderACHAccountAddRequestDTO addSenderACHAccountAPIReqDto = new SenderACHAccountAddRequestDTO();
			
			addSenderACHAccountAPIReqDto.setGroupId(achAccountListRequestDTO.getGroupId());
			addSenderACHAccountAPIReqDto.setUserId(achAccountListRequestDTO.getUserId());
			addSenderACHAccountAPIReqDto.setClientId("VIAMERICAS");
			addSenderACHAccountAPIReqDto.setCountryCode("US");
			addSenderACHAccountAPIReqDto.setCurrencyCode("USD");
		
			RemitAPIResponseDTO remitResDto = addViaACHAccount(addSenderACHAccountAPIReqDto);
			
			if("S".equalsIgnoreCase(remitResDto.getStatus() == null ? "" : remitResDto.getStatus()))
			{
				try
				{
					result  = accCntrl.getAccountList(achAccountListRequestDTO.getGroupId(), achAccountListRequestDTO.getUserId(), achAccountListRequestDTO.getCountryCode(),achAccountListRequestDTO.getRecvNickName() == null ? "" : achAccountListRequestDTO.getRecvNickName(),achAccountListRequestDTO.getStatusFlag() == null ? "" : achAccountListRequestDTO.getStatusFlag(),achAccountListRequestDTO.getIsSameBank() == null ? "" : achAccountListRequestDTO.getIsSameBank());
				}
				catch(Throwable t)
				{	
					Logger.log("4003 Error in getAccountList ", "API_Account.java","AccountEP", t, Logger.CRITICAL, achAccountListRequestDTO.getGroupId());
				}
			}
		}
		if(result != null && result.size() > 0)
		{	
			//Code For Pagenation
			int vRecSize = 0;
			int startIndex = 0;
			int recPos = 0;
			int limit = 0;
			String sIndex = (achAccountListRequestDTO.getStartIndex() == null || "".equals(achAccountListRequestDTO.getStartIndex())) ? "0" : achAccountListRequestDTO.getStartIndex(); 
			
			int recPerPg = Integer.parseInt(""+ ((achAccountListRequestDTO.getRecordsPerRequest() == null ||  "".equals(achAccountListRequestDTO.getRecordsPerRequest())) ? "5" : achAccountListRequestDTO.getRecordsPerRequest())) ;
			if(!sIndex.equals("-1"))
			{
				if(sIndex == null)
					startIndex = 0;			
				else{
					startIndex = Integer.parseInt(sIndex);
				}
				if(result != null){
					vRecSize = result.size();
				}
				limit = startIndex + recPerPg;
	
				if ((startIndex + recPerPg) >= vRecSize){
					limit = vRecSize;
					achAccountListRespDTO.setHasNext("0");
				}
				else
					achAccountListRespDTO.setHasNext(""+vRecSize);
			}
			else
			{
				startIndex = 0 ;
				limit = result.size();
				achAccountListRespDTO.setHasNext("0");
			}
			//Code End For Pagenation
			String idPayment = "";
			Map<String, String> isLoginRequiredMap = new HashMap<String, String>();
			
			if(startIndex < limit)
			{
				if(result != null && result.size() > 0)
				{
					if(null != achAccountListRequestDTO.getClientId() && "VIAMERICAS".equalsIgnoreCase(achAccountListRequestDTO.getClientId()))
					{
						ViAmericaIntegrations viaIntegration 		= new ViAmericaIntegrations();
						ViAmericaRequestDTO requestDto				= new ViAmericaRequestDTO();
						Map<String, String> viaResMap				= new HashMap<String, String>();
						
						requestDto.setGroupId(achAccountListRequestDTO.getGroupId());
						requestDto.setUserId(achAccountListRequestDTO.getUserId());
												
						try
						{			
							viaResMap = viaIntegration.viAmericaGetFundingAccounts(requestDto);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling viAmericaGetFundingAccounts for loginId : " + requestDto.getEmailId(), "Accounts.java", "viAmericaGetFundingAccounts_ACH_Service", t, Logger.CRITICAL,requestDto.getGroupId());
						}

						Logger.log("\n Signin api response for loginId " + requestDto.getEmailId() + " : " + viaResMap.toString(), "Accounts.java", "viAmericaGetFundingAccounts_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
						
						if(viaResMap != null && viaResMap.size() > 0)
						{
							if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
							{
								String bankResponse = (String)viaResMap.get("actualResponse") == null ? "" : (String)viaResMap.get("actualResponse");
								
								if(!"".equals(bankResponse) && bankResponse.startsWith("["))
								{
									org.json.JSONArray arrJson = new org.json.JSONArray(bankResponse);
																		
									for(int i=0; i<arrJson.length(); i++)
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

										idPayment += (String.valueOf(jsonProductObject.get("idPayment")) == null ? "" : String.valueOf(jsonProductObject.get("idPayment")))+"~".trim();
										
										isLoginRequiredMap.put((String.valueOf(jsonProductObject.get("idPayment")) == null ? "" : String.valueOf(jsonProductObject.get("idPayment"))).trim(), (String.valueOf(jsonProductObject.get("LoginRequired")) == null ? "" : String.valueOf(jsonProductObject.get("LoginRequired"))).trim());											
									}
								}
							}
						}						
					}

					//add new bank acc details from viamericas for migrated customer RXM
					for(int i=0;i<result.size();i++)
					{
						String [] temp	= (String [])result.get(i);	
						
						if(null != achAccountListRequestDTO.getClientId() && "VIAMERICAS".equalsIgnoreCase(achAccountListRequestDTO.getClientId()) && "RXM".equals(achAccountListRequestDTO.getGroupId()))
						{
							Boolean newAcc = false;
							
							if("VERIFIED".equals((temp[24] == null ? "" : temp[24]).trim()))
							{
								newAcc = true;
								break;
							}
							
							if(!(!"".equals(idPayment) && !"".equals((temp[23] == null ? "" : temp[23]).trim()) && idPayment.indexOf((temp[23] == null ? "" : temp[23])+"~".trim()) > -1) && !newAcc)
							{
								try
								{
									SenderACHAccountAddRequestDTO addSenderACHAccountAPIReqDto = new SenderACHAccountAddRequestDTO();
									
									addSenderACHAccountAPIReqDto.setGroupId(achAccountListRequestDTO.getGroupId());
									addSenderACHAccountAPIReqDto.setUserId(achAccountListRequestDTO.getUserId());
									addSenderACHAccountAPIReqDto.setClientId("VIAMERICAS");
									addSenderACHAccountAPIReqDto.setCountryCode("US");
									addSenderACHAccountAPIReqDto.setCurrencyCode("USD");
								
									RemitAPIResponseDTO remitResDto = addViaACHAccount(addSenderACHAccountAPIReqDto);
									
									if("S".equalsIgnoreCase(remitResDto.getStatus() == null ? "" : remitResDto.getStatus()))
									{
										try
										{
											result  = accCntrl.getAccountList(achAccountListRequestDTO.getGroupId(), achAccountListRequestDTO.getUserId(), achAccountListRequestDTO.getCountryCode(),achAccountListRequestDTO.getRecvNickName() == null ? "" : achAccountListRequestDTO.getRecvNickName(),achAccountListRequestDTO.getStatusFlag() == null ? "" : achAccountListRequestDTO.getStatusFlag(),achAccountListRequestDTO.getIsSameBank() == null ? "" : achAccountListRequestDTO.getIsSameBank());
										}
										catch(Throwable t)
										{	
											Logger.log("4003 Error in getAccountList inner ", "API_Account.java","AccountEP", t, Logger.CRITICAL, achAccountListRequestDTO.getGroupId());
										}
										
										if(null != result && result.size() > -1)
										{
											startIndex = 0 ;
											limit = result.size();
											achAccountListRespDTO.setHasNext("0");
											
											ViAmericaIntegrations viaIntegration 		= new ViAmericaIntegrations();
											ViAmericaRequestDTO requestDto				= new ViAmericaRequestDTO();
											Map<String, String> viaResMap				= new HashMap<String, String>();
											
											requestDto.setGroupId(achAccountListRequestDTO.getGroupId());
											requestDto.setUserId(achAccountListRequestDTO.getUserId());
												
											idPayment = "";
											isLoginRequiredMap = new HashMap<String, String>();
											
											try
											{			
												viaResMap = viaIntegration.viAmericaGetFundingAccounts(requestDto);
											}
											catch(Throwable t)
											{
												Logger.log("Error while calling viAmericaGetFundingAccounts for loginId : " + requestDto.getEmailId(), "Accounts.java", "viAmericaGetFundingAccounts_ACH_Service", t, Logger.CRITICAL,requestDto.getGroupId());
											}

											Logger.log("\n Signin api response for loginId " + requestDto.getEmailId() + " : " + viaResMap.toString(), "Accounts.java", "viAmericaGetFundingAccounts_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
											
											if(viaResMap != null && viaResMap.size() > 0)
											{
												if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
												{
													String bankResponse = (String)viaResMap.get("actualResponse") == null ? "" : (String)viaResMap.get("actualResponse");
													
													if(!"".equals(bankResponse) && bankResponse.startsWith("["))
													{
														org.json.JSONArray arrJson = new org.json.JSONArray(bankResponse);
																							
														for(int j=0; j<arrJson.length(); j++)
														{
															org.json.JSONObject jsonProductObject = arrJson.getJSONObject(j);

															idPayment += (String.valueOf(jsonProductObject.get("idPayment")) == null ? "" : String.valueOf(jsonProductObject.get("idPayment")))+"~".trim();
															
															isLoginRequiredMap.put((String.valueOf(jsonProductObject.get("idPayment")) == null ? "" : String.valueOf(jsonProductObject.get("idPayment"))).trim(), (String.valueOf(jsonProductObject.get("LoginRequired")) == null ? "" : String.valueOf(jsonProductObject.get("LoginRequired"))).trim());											
														}
													}
												}
											}
										}
									}
								}
								catch(Throwable t)
								{
									Logger.log("Error while calling addViaACHAccount", "Accounts.java", "viAmericaGetFundingAccounts_ACH_Service", t, Logger.CRITICAL,achAccountListRequestDTO.getGroupId());
								}
							}
						}
					}
					
					for(int i=startIndex;i<limit;i++)
						//for(int i=0;i<result.size();i++)
					{
						String [] temp	= (String [])result.get(i);	
				
						String accNo = temp[12] == null ? "" : temp[12];
						String routingNumber = temp[13] == null ? "" : temp[13];
							
						Map<String, String> achAccMap = new HashMap<String, String>();
						
						String bankName = temp[8] == null ? "" : temp[8];
						String isSameBank = "N";
						
						if(bankName.contains("ICICI BANK"))
							isSameBank = "Y";
						
						achAccMap.put("aCHAccId", temp[0] == null ? "" : temp[0]);
						achAccMap.put("sendCountry", temp[5] == null ? "" : temp[5] + "-" + temp[6]);
						achAccMap.put("accountHolderName", temp[7] == null ? "" : temp[7]);
						achAccMap.put("bankName", temp[8] == null ? "" : temp[8]);
						achAccMap.put("accountType", temp[9] == null ? "" : temp[9]);
						achAccMap.put("recordStatus", temp[10] == null ? "" : temp[10]);
						achAccMap.put("nickName", temp[15] == null ? "" : temp[15]);
						achAccMap.put("createdDate", temp[14] == null ? "" : temp[14]);	
						achAccMap.put("createdDateTZ", temp[20] == null ? "" : temp[20]);	
						achAccMap.put("instaTransfer", temp[19] == null ? "N" : temp[19]);	
				
						if(accNo.length() > 4)
							achAccMap.put("accountNo", "********" + accNo.substring(accNo.length()-4, accNo.length()));
						else
							achAccMap.put("accountNo", "********" + accNo);
						
						achAccMap.put("unMaskedAccountNo", accNo);
						
						if(achAccountListRequestDTO.getChannelId() != null && achAccountListRequestDTO.getChannelId().equals("BRANCH"))
							achAccMap.put("accountNo", accNo);
						
						if(routingNumber.length() > 4)
							achAccMap.put("routingNumber", "********" + routingNumber.substring(routingNumber.length()-4, routingNumber.length()));
						else
							achAccMap.put("routingNumber", "********" + routingNumber);
						
						achAccMap.put("instaReceiver", (temp[18] == null ? "N" : temp[18]));
						achAccMap.put("isSameBank", isSameBank);
						achAccMap.put("vendorAccountId", temp[21] == null ? "" : temp[21]);
						achAccMap.put("vendorAccessToken", temp[22] == null ? "" : temp[22]);
						achAccMap.put("viaIdPayment", temp[23] == null ? "" : temp[23]);
						
						String viaIdPayment = temp[23] == null ? "" : temp[23];
						achAccMap.put("isLoginRequired",(isLoginRequiredMap.get(viaIdPayment) == null ? "" : isLoginRequiredMap.get(viaIdPayment)));
						
						String recordToken = "";
						try
						{	
							EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
							recordToken = encDec.encryptString(temp[2] + "~" + temp[0]);
						}
						catch(Throwable t)
						{
							recordToken = "";
							Logger.log("Error while decrypting data", "API_Account.java", "AccountEP", t, Logger.CRITICAL,achAccountListRequestDTO.getGroupId());
						}
						
						achAccMap.put("recordToken", recordToken);
						
						if(null != achAccountListRequestDTO.getClientId() && "VIAMERICAS".equalsIgnoreCase(achAccountListRequestDTO.getClientId()))
						{
							if(!"".equals(idPayment) && !"".equals((temp[23] == null ? "" : temp[23]).trim()) && idPayment.indexOf((temp[23] == null ? "" : temp[23])+"~".trim()) > -1)
							{
								achAccList.add(achAccMap);	
							}
						}
						else
						{						
							achAccList.add(achAccMap);	
						}
					}
										
					if(null != achAccountListRequestDTO.getClientId() && "VIAMERICAS".equalsIgnoreCase(achAccountListRequestDTO.getClientId()))
					{
						if(null != achAccList && achAccList.size() > 0)
						{					
							achAccountListRespDTO.setHasNext("0");
							achAccountListRespDTO.setResponseData(achAccList);
							achAccountListRespDTO.setStatus("S");
							achAccountListRespDTO.setMessage("Success");
						}
						else
						{
							achAccountListRespDTO.setErrorCode("4003");
							achAccountListRespDTO.setErrorMessage("No Funding Accounts Found");
							achAccountListRespDTO.setStatus("F");
						}
					}
					else
					{
						achAccountListRespDTO.setHasNext("0");
						achAccountListRespDTO.setResponseData(achAccList);
						achAccountListRespDTO.setStatus("S");
						achAccountListRespDTO.setMessage("Success");
					}
				}
				else
				{
					achAccountListRespDTO.setErrorCode("4003");
					achAccountListRespDTO.setErrorMessage("No Records Found");
					achAccountListRespDTO.setStatus("F");
				}
			}
			else
			{
				achAccountListRespDTO.setErrorCode("4003");
				achAccountListRespDTO.setErrorMessage("No Records Found");
				achAccountListRespDTO.setStatus("F");
			}
		}
		else
		{
			achAccountListRespDTO.setErrorCode("4003");
			achAccountListRespDTO.setErrorMessage("No Records Found");
			achAccountListRespDTO.setStatus("F");
		}
		return achAccountListRespDTO;
	}
	
	
	public ACHAccountDataResponseDTO getACHAccountData(ACHAccountDataRequestDTO achAccountDataRequestDTO) throws Throwable {
		
		ACHAccountDataResponseDTO achAccountDataResponseDTO = new ACHAccountDataResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		ArrayList<Map<String,String>> achAccDtls = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(achAccountDataRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(achAccountDataRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(achAccountDataRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(achAccountDataRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", achAccountDataRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",achAccountDataRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",achAccountDataRequestDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", achAccountDataRequestDTO.getAchAccId());
		siteValidation.checkSpaceValueEntered("achAccId", "achAccId", achAccountDataRequestDTO.getAchAccId());
		siteValidation.checkNumberValue("achAccId", "achAccId", achAccountDataRequestDTO.getAchAccId());
		siteValidation.validateLength("achAccId", "achAccId", achAccountDataRequestDTO.getAchAccId(), 1 ,10);
		
		siteValidation.checkMandatoryTxtbox("recordToken", "recordToken",achAccountDataRequestDTO.getRecordToken());
		siteValidation.checkSpaceValueEntered("recordToken", "recordToken",achAccountDataRequestDTO.getRecordToken());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(achAccountDataRequestDTO.getGroupId());                         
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, achAccountDataRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+achAccountDataRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		achAccountDataResponseDTO.setRequestId(achAccountDataRequestDTO.getRequestId());
		achAccountDataResponseDTO.setResponseType(achAccountDataRequestDTO.getRequestType());
		achAccountDataResponseDTO.setGroupId(achAccountDataRequestDTO.getGroupId());
		achAccountDataResponseDTO.setResponseId(achAccountDataRequestDTO.getRemitRequestId());
		
		String recordToken = "";
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			recordToken = encDec.decryptString(achAccountDataRequestDTO.getRecordToken());
		}
		catch(Throwable t)
		{
			recordToken = "";
			Logger.log("Error while decrypting data", "API_Account.java", "AccountEP", t, Logger.CRITICAL,achAccountDataRequestDTO.getGroupId());
		}				
		
		if(recordToken == null || recordToken.equals("") || !((recordToken.split("~")[1]).equals(achAccountDataRequestDTO.getAchAccId()) && (recordToken.split("~")[0]).equals(achAccountDataRequestDTO.getUserId())))
		{
			achAccountDataResponseDTO.setErrorCode("4101");
			achAccountDataResponseDTO.setErrorMessage("Invalid Record Token");
			achAccountDataResponseDTO.setStatus("F");
			
			return achAccountDataResponseDTO;
		}
		
		try
		{
			result  = accCntrl.getACHAccountDetail(achAccountDataRequestDTO.getGroupId(), achAccountDataRequestDTO.getUserId(), achAccountDataRequestDTO.getAchAccId());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getACHAccountDetail ", "API_Account.java","AccountEP", t, Logger.CRITICAL, achAccountDataRequestDTO.getGroupId());
		}

		if(result != null && result.size() > 0)
		{
			String [] temp	= (String [])result.get(0);
			
			String routingNo = temp[4] == null ? "" : temp[4];
			String accNo 	 = temp[5] == null ? "" : temp[5];
			
			achAccountDataResponseDTO.setCountryCode(temp[0] == null ? "" : temp[0]);
			achAccountDataResponseDTO.setCurrencyCode(temp[1] == null ? "" : temp[1]);
			achAccountDataResponseDTO.setAccountHolderName(temp[2] == null ? "" : temp[2]);
			achAccountDataResponseDTO.setBankName(temp[3] == null ? "" : temp[3]);
			
			if(accNo.length() > 4)
				achAccountDataResponseDTO.setAccountNo("********" + accNo.substring(accNo.length()-4, accNo.length()));
			else
				achAccountDataResponseDTO.setAccountNo("********" + accNo);
			
			achAccountDataResponseDTO.setAccountType(temp[6] == null ? "" : temp[6]);
			
			if(routingNo.length() > 4)
				achAccountDataResponseDTO.setRoutingNumber("********" + routingNo.substring(routingNo.length()-4, routingNo.length()));
			else
				achAccountDataResponseDTO.setRoutingNumber("********" + routingNo);
			
			achAccountDataResponseDTO.setRecordStatus(temp[8] == null ? "" : temp[8]);
			achAccountDataResponseDTO.setCreatedDate(temp[10] == null ? "" : temp[10]);
			achAccountDataResponseDTO.setNickName(temp[11] == null ? "" : temp[11]);
			achAccountDataResponseDTO.setVendorAccountId(temp[12] == null ? "" : temp[12]);
			achAccountDataResponseDTO.setVendorAccessToken(temp[13] == null ? "" : temp[13]);
			achAccountDataResponseDTO.setUnMaskedAccountNo(temp[5] == null ? "" : temp[5]);
			achAccountDataResponseDTO.setUnMaskedRoutingNumber(temp[4] == null ? "" : temp[4]);
			achAccountDataResponseDTO.setStatus("S");
			achAccountDataResponseDTO.setMessage("Success");
		}
		else
		{
			achAccountDataResponseDTO.setErrorCode("4003");
			achAccountDataResponseDTO.setErrorMessage("No Records Found");
			achAccountDataResponseDTO.setStatus("F");
		}
		
		return achAccountDataResponseDTO;
	}
		
	public RemitAPIResponseDTO modifySenderAccount(SenderAccountAddRequestDTO addSenderAccountAPIReqDto) throws SiteValidationException {
		SenderAccountAddResponseDTO addSenderAccountRespDTO = new SenderAccountAddResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		BankController bankCntrl  = new BankController();
		RGUserController usrCntrl = new RGUserController();
		ArrayList<String> reqData = new ArrayList<String>();
		String loginid = "";
		//****************** Verify Data in requestHandlerDataObject ******************
				
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(addSenderAccountAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(addSenderAccountAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(addSenderAccountAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(addSenderAccountAPIReqDto.getRemitRequestId());
		
		ArrayList accData = new ArrayList();
		ArrayList bankResult = new ArrayList();
		
		accData.add(addSenderAccountAPIReqDto.getGroupId());
		accData.add(addSenderAccountAPIReqDto.getCountryCode());
		accData.add(addSenderAccountAPIReqDto.getBankName());
		
		int minAccNo = 5, maxAccNo = 30;
		
		String accNoType = "", strMinAccNo = "", strMaxAccNo = "";
		
		try
		{
			bankResult  = bankCntrl.getMinMaxAccountNo(accData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getMinMaxAccountNo()  ", "Account.java","AccountEP", t, Logger.CRITICAL,addSenderAccountAPIReqDto.getGroupId());
		}

		if(bankResult != null && bankResult.size() > 0)
		{	
			String [] temp	= (String [])bankResult.get(0);	
			
				strMinAccNo = temp[0] == null ? "" : temp[0];
				strMaxAccNo = temp[1] == null ? "" : temp[1];
				accNoType 	= temp[2] == null ? "" : temp[2];
			
			if(!"".equals(strMinAccNo))
				minAccNo=Integer.parseInt(strMinAccNo);
			
			if(!"".equals(strMaxAccNo))
				maxAccNo=Integer.parseInt(strMaxAccNo);
		}
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", addSenderAccountAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",addSenderAccountAPIReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",addSenderAccountAPIReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("recordToken", "recordToken",addSenderAccountAPIReqDto.getRecordToken());
		siteValidation.checkSpaceValueEntered("recordToken", "recordToken",addSenderAccountAPIReqDto.getRecordToken());
	
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", addSenderAccountAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", addSenderAccountAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", addSenderAccountAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", addSenderAccountAPIReqDto.getCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("nickName", "label.common.nickName", addSenderAccountAPIReqDto.getNickname());
		siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", addSenderAccountAPIReqDto.getNickname());
		siteValidation.validateNickName("nickName", "label.common.nickName", addSenderAccountAPIReqDto.getNickname());
		siteValidation.validateLength("nickName", "label.common.nickName", addSenderAccountAPIReqDto.getNickname(),2,30);
				
		siteValidation.checkMandatoryTxtbox("accountHolder", "label.common.accountHolderName", addSenderAccountAPIReqDto.getAccountHolder());
		siteValidation.checkSpaceValueEntered("accountHolder", "label.common.accountHolderName", addSenderAccountAPIReqDto.getAccountHolder());
		siteValidation.validateName("accountHolder", "label.common.accountHolderName", addSenderAccountAPIReqDto.getAccountHolder());
		
		siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", addSenderAccountAPIReqDto.getBankName());
		siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", addSenderAccountAPIReqDto.getBankName());
		siteValidation.validateBankName("bankName", "label.common.bankName", addSenderAccountAPIReqDto.getBankName());
		
		siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", addSenderAccountAPIReqDto.getAccountNo());
		siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", addSenderAccountAPIReqDto.getAccountNo());
		siteValidation.validateNumericOrAlphaNumeric("accountNo", "label.common.accountNo",addSenderAccountAPIReqDto.getAccountNo(),minAccNo,maxAccNo);
		siteValidation.validateLength("accountNo", "label.common.accountNo", addSenderAccountAPIReqDto.getAccountNo(),minAccNo,maxAccNo);
				
		siteValidation.checkMandatoryTxtbox("accountType", "label.common.accountType", addSenderAccountAPIReqDto.getAccountType());
		siteValidation.checkSpaceValueEntered("accountType", "label.common.accountType", addSenderAccountAPIReqDto.getAccountType());
		siteValidation.checkStringValue("accountType", "label.common.accountType", addSenderAccountAPIReqDto.getAccountType());
		siteValidation.validateLength("accountType", "label.common.accountType", addSenderAccountAPIReqDto.getAccountType(),1,2);
		
		if(!"".equals(addSenderAccountAPIReqDto.getProcessType())) {
			siteValidation.checkMandatoryTxtbox("processType", "label.common.processType", addSenderAccountAPIReqDto.getProcessType());
			siteValidation.checkSpaceValueEntered("processType", "label.common.processType", addSenderAccountAPIReqDto.getProcessType());
			siteValidation.checkStringValue("processType", "label.common.processType", addSenderAccountAPIReqDto.getProcessType());
		}
		
		if("US".equals(addSenderAccountAPIReqDto.getCountryCode()) || "BD".equals(addSenderAccountAPIReqDto.getCountryCode()))
		{
			if(!"".equals(addSenderAccountAPIReqDto.getRoutingNumber())) {
				siteValidation.checkMandatoryTxtbox("routingNumber", "label.common.routingNumber", addSenderAccountAPIReqDto.getRoutingNumber());
				siteValidation.checkSpaceValueEntered("routingNumber", "label.common.routingNumber", addSenderAccountAPIReqDto.getRoutingNumber());
				siteValidation.checkNumericValue("routingNumber", "label.common.routingNumber", addSenderAccountAPIReqDto.getRoutingNumber());
				siteValidation.validateLength("routingNumber", "label.common.routingNumber", addSenderAccountAPIReqDto.getRoutingNumber(),9,9);
			}
		}
		
		if("CA".equals(addSenderAccountAPIReqDto.getCountryCode())) 
		{
			if(!"".equals(addSenderAccountAPIReqDto.getTransitNumber())) {
				siteValidation.checkMandatoryTxtbox("transitNumber", "label.common.transitNumber", addSenderAccountAPIReqDto.getTransitNumber());
				siteValidation.checkSpaceValueEntered("transitNumber", "label.common.transitNumber", addSenderAccountAPIReqDto.getTransitNumber());
				siteValidation.checkNumericValue("transitNumber", "label.common.transitNumber", addSenderAccountAPIReqDto.getTransitNumber());
				siteValidation.validateLength("transitNumber", "label.common.transitNumber", addSenderAccountAPIReqDto.getTransitNumber(),5,10);
			}
		}
		
		if("AU".equals(addSenderAccountAPIReqDto.getCountryCode()))
		{
			if(!"".equals(addSenderAccountAPIReqDto.getSwiftCode())) {
				siteValidation.checkMandatoryTxtbox("swiftCode", "label.common.swiftCode", addSenderAccountAPIReqDto.getSwiftCode());
				siteValidation.checkSpaceValueEntered("swiftCode", "label.common.swiftCode", addSenderAccountAPIReqDto.getSwiftCode());
				siteValidation.checkAlphaNumeric("swiftCode", "label.common.swiftCode", addSenderAccountAPIReqDto.getSwiftCode());
				siteValidation.validateLength("swiftCode", "label.common.swiftCode", addSenderAccountAPIReqDto.getSwiftCode(),8,11);
			}	
		}
		
		if("AU".equals(addSenderAccountAPIReqDto.getCountryCode()) || "NZ".equals(addSenderAccountAPIReqDto.getCountryCode()))
		{
			if(!"".equals(addSenderAccountAPIReqDto.getBsbCode())) {
				siteValidation.checkMandatoryTxtbox("bsbCode", "label.common.bsbCode", addSenderAccountAPIReqDto.getBsbCode());
				siteValidation.checkSpaceValueEntered("bsbCode", "label.common.bsbCode", addSenderAccountAPIReqDto.getBsbCode());
				siteValidation.validateLength("bsbCode", "label.common.bsbCode", addSenderAccountAPIReqDto.getBsbCode(),6,6);
			}
		}
		
		if("GB".equals(addSenderAccountAPIReqDto.getCountryCode())) 
		{
			//siteValidation.checkMandatoryTxtbox("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban());
			
			if("AO".equals(accNoType))
			{
				siteValidation.checkStringValue("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban());
				siteValidation.validateLength("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban(),minAccNo,maxAccNo);
			}
			else if("AN".equals(accNoType))
			{
				siteValidation.checkAlphaNumeric("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban());
				siteValidation.validateLength("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban(),minAccNo,maxAccNo);
			}
			else if("NO".equals(accNoType))
			{
				siteValidation.checkNumberValue("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban());
				siteValidation.validateLength("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban(),minAccNo,maxAccNo);
			}
			else
			{
				siteValidation.validateNumericOrAlphaNumeric("iban", "label.common.iban", addSenderAccountAPIReqDto.getIban(),minAccNo,maxAccNo);
			}
		}
		
		if("GB".equals(addSenderAccountAPIReqDto.getCountryCode())) {
			siteValidation.checkMandatoryTxtbox("sortCode", "label.common.sortCode", addSenderAccountAPIReqDto.getSortCode());
			siteValidation.checkSpaceValueEntered("sortCode", "label.common.sortCode", addSenderAccountAPIReqDto.getSortCode());
			siteValidation.checkNumberValue("sortCode", "label.common.sortCode", addSenderAccountAPIReqDto.getSortCode());
			siteValidation.validateLength("sortCode", "label.common.sortCode", addSenderAccountAPIReqDto.getSortCode(),6,6);
		}
		
		if("IN".equals(addSenderAccountAPIReqDto.getCountryCode()))
		{
			if(!"".equals(addSenderAccountAPIReqDto.getIfsc())) {
				siteValidation.checkMandatoryTxtbox("ifsc", "label.common.ifscCode", addSenderAccountAPIReqDto.getIfsc());
				siteValidation.checkSpaceValueEntered("ifsc", "label.common.ifscCode", addSenderAccountAPIReqDto.getIfsc());
				siteValidation.checkAlphaNumeric("ifsc", "label.common.ifscCode", addSenderAccountAPIReqDto.getIfsc());
			}
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getBankNumber()) && !"RXM".equals(addSenderAccountAPIReqDto.getGroupId())) {
			siteValidation.checkMandatoryTxtbox("bankNumber", "label.common.bankNumber", addSenderAccountAPIReqDto.getBankNumber());
			siteValidation.checkSpaceValueEntered("bankNumber", "label.common.bankNumber", addSenderAccountAPIReqDto.getBankNumber());
		}
		
		if("ZA".equals(addSenderAccountAPIReqDto.getCountryCode()) || "SG".equals(addSenderAccountAPIReqDto.getCountryCode()))
		{
			if("".equals(addSenderAccountAPIReqDto.getBranchCode()) && "ZA".equals(addSenderAccountAPIReqDto.getCountryCode())) {
				siteValidation.checkMandatoryTxtbox("branchCode", "label.common.branchCode", addSenderAccountAPIReqDto.getBranchCode());
			}
			else if(!"".equals(addSenderAccountAPIReqDto.getBranchCode())){
				siteValidation.checkSpaceValueEntered("branchCode", "label.common.branchCode", addSenderAccountAPIReqDto.getBranchCode());
				siteValidation.checkNumericValue("branchCode", "label.common.branchCode", addSenderAccountAPIReqDto.getTransitNumber());
				siteValidation.validateLength("branchCode", "label.common.branchCode", addSenderAccountAPIReqDto.getTransitNumber(),3,6);
			}
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getBankBranch())  && !"RXM".equals(addSenderAccountAPIReqDto.getGroupId())) {
			siteValidation.checkMandatoryTxtbox("bankBranch", "label.common.bankBranchName", addSenderAccountAPIReqDto.getBankBranch());
			siteValidation.checkSpaceValueEntered("bankBranch", "label.common.bankBranchName", addSenderAccountAPIReqDto.getBankBranch());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getBankCity()) && !"RXM".equals(addSenderAccountAPIReqDto.getGroupId())) {
			siteValidation.checkMandatoryTxtbox("bankCity", "label.common.city", addSenderAccountAPIReqDto.getBankCity());
			siteValidation.checkSpaceValueEntered("bankCity", "label.common.city", addSenderAccountAPIReqDto.getBankCity());
			siteValidation.validateCityState("bankCity", "label.common.city", addSenderAccountAPIReqDto.getBankCity());
		}
		
		if(!"".equals(addSenderAccountAPIReqDto.getBankState()) && !"RXM".equals(addSenderAccountAPIReqDto.getGroupId())) {
			siteValidation.checkMandatoryTxtbox("bankState", "label.common.state", addSenderAccountAPIReqDto.getBankState());
			siteValidation.checkSpaceValueEntered("bankState", "label.common.state", addSenderAccountAPIReqDto.getBankState());
			siteValidation.validateCityState("bankState", "label.common.state", addSenderAccountAPIReqDto.getBankState());
		}
		
		siteValidation.checkMandatoryTxtbox("sendAccId", "sendAccId", addSenderAccountAPIReqDto.getSendAccId());
		siteValidation.checkSpaceValueEntered("sendAccId", "sendAccId", addSenderAccountAPIReqDto.getSendAccId());
		siteValidation.checkNumericValue("sendAccId", "sendAccId", addSenderAccountAPIReqDto.getSendAccId());
		siteValidation.validateLength("sendAccId", "sendAccId", addSenderAccountAPIReqDto.getSendAccId(),1,10);
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(addSenderAccountAPIReqDto.getGroupId());                  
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, addSenderAccountAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+addSenderAccountAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		addSenderAccountRespDTO.setRequestId(addSenderAccountAPIReqDto.getRequestId());
		addSenderAccountRespDTO.setResponseType(addSenderAccountAPIReqDto.getRequestType());
		addSenderAccountRespDTO.setGroupId(addSenderAccountAPIReqDto.getGroupId());
		addSenderAccountRespDTO.setResponseId(addSenderAccountAPIReqDto.getRemitRequestId());
		

		String recordToken = "";
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			recordToken = encDec.decryptString(addSenderAccountAPIReqDto.getRecordToken());
		}
		catch(Throwable t)
		{
			recordToken = "";
			Logger.log("Error while decrypting data", "API_Receiver.java", "API_Receiver", t, Logger.CRITICAL,addSenderAccountAPIReqDto.getGroupId());
		}				
		
		if(recordToken == null || recordToken.equals("") || !((recordToken.split("~")[1]).equals(addSenderAccountAPIReqDto.getSendAccId()) && (recordToken.split("~")[0]).equals(addSenderAccountAPIReqDto.getUserId())))
		{
			addSenderAccountRespDTO.setErrorCode("4101");
			addSenderAccountRespDTO.setErrorMessage("Invalid Record Token");
			addSenderAccountRespDTO.setStatus("F");
			
			return addSenderAccountRespDTO;
		}
		
		try
		{
			loginid = usrCntrl.getLoginId(addSenderAccountAPIReqDto.getGroupId(), addSenderAccountAPIReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getLoginId getLoginId()  ", "Account.java","AccountEP", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}
		
		ArrayList resultAccessFlags = new ArrayList();
		String accAddFlag = "N";

		try
		{
			resultAccessFlags = usrCntrl.getAccessFlagsForSender(addSenderAccountAPIReqDto.getGroupId(), addSenderAccountAPIReqDto.getUserId(),"");

			if(resultAccessFlags != null && resultAccessFlags.size() > 0)
			{
				String [] temp	= (String [])resultAccessFlags.get(0);
				accAddFlag		= temp[2];
			}
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getAccessFlagsForSender getAccessFlagsForSender()  ", "Account.java","AccountEP", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}

		if(!accAddFlag.equalsIgnoreCase("Y"))
		{
			addSenderAccountRespDTO.setErrorCode("4101");
			addSenderAccountRespDTO.setErrorMessage("User is not allowed to edit bank account");
			addSenderAccountRespDTO.setStatus("F");
			
			return addSenderAccountRespDTO;
		}
		
		reqData.add(addSenderAccountAPIReqDto.getGroupId() == null ? "" : addSenderAccountAPIReqDto.getGroupId());				//0
		reqData.add(addSenderAccountAPIReqDto.getUserId() == null ? "" : addSenderAccountAPIReqDto.getUserId());				//1
		reqData.add(loginid == null ? "" : loginid);																			//loginId 2
		reqData.add(addSenderAccountAPIReqDto.getNickname() == null ? "" : addSenderAccountAPIReqDto.getNickname());			//3		
		reqData.add(addSenderAccountAPIReqDto.getAccountHolder() == null ? "" : addSenderAccountAPIReqDto.getAccountHolder());	//4
		reqData.add(addSenderAccountAPIReqDto.getBankName() == null ? "" : addSenderAccountAPIReqDto.getBankName()); 			//5
		reqData.add(addSenderAccountAPIReqDto.getAccountNo() == null ? "" : addSenderAccountAPIReqDto.getAccountNo());			//6
		reqData.add(addSenderAccountAPIReqDto.getRoutingNumber() == null ? "" : addSenderAccountAPIReqDto.getRoutingNumber());	//7
		reqData.add(addSenderAccountAPIReqDto.getAccountType() == null ? "" : addSenderAccountAPIReqDto.getAccountType());		//8	
		reqData.add(addSenderAccountAPIReqDto.getProcessType() == null ? "" : addSenderAccountAPIReqDto.getProcessType());		//9	
		reqData.add(addSenderAccountAPIReqDto.getTransitNumber() == null ? "" : addSenderAccountAPIReqDto.getTransitNumber());	//10	
		reqData.add(addSenderAccountAPIReqDto.getSwiftCode() == null ? "" : addSenderAccountAPIReqDto.getSwiftCode());			//11
		reqData.add(addSenderAccountAPIReqDto.getBsbCode() == null ? "" : addSenderAccountAPIReqDto.getBsbCode());				//12
		reqData.add(addSenderAccountAPIReqDto.getIban() == null ? "" : addSenderAccountAPIReqDto.getIban());					//13
		reqData.add(addSenderAccountAPIReqDto.getSortCode() == null ? "" : addSenderAccountAPIReqDto.getSortCode());			//14
		reqData.add(addSenderAccountAPIReqDto.getIfsc() == null ? "" : addSenderAccountAPIReqDto.getIfsc());					//15
		reqData.add(addSenderAccountAPIReqDto.getBankNumber() == null ? "" : addSenderAccountAPIReqDto.getBankNumber());		//16
		reqData.add(addSenderAccountAPIReqDto.getBranchCode() == null ? "" : addSenderAccountAPIReqDto.getBranchCode());		//17
		reqData.add(addSenderAccountAPIReqDto.getBankCity() == null ? "" : addSenderAccountAPIReqDto.getBankCity());			//18
		reqData.add(addSenderAccountAPIReqDto.getBankState() == null ? "" : addSenderAccountAPIReqDto.getBankState());			//19
		reqData.add(addSenderAccountAPIReqDto.getBankBranch() == null ? "" : addSenderAccountAPIReqDto.getBankBranch());		//20
		reqData.add(addSenderAccountAPIReqDto.getCountryCode() == null ? "" : addSenderAccountAPIReqDto.getCountryCode());		//21
		reqData.add(addSenderAccountAPIReqDto.getSendAccId() == null ? "" : addSenderAccountAPIReqDto.getSendAccId());		//22
		reqData.add("");		//23 accountBalance/field1
		reqData.add("");		//24 record status
		
		int result = -1;
		try
		{
			result  = accCntrl.modifySenderAccount(reqData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in modifySenderAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}
		
		if(result == -1)
		{
			addSenderAccountRespDTO.setErrorCode("4005");
			addSenderAccountRespDTO.setErrorMessage("Record Modification Failed");
			addSenderAccountRespDTO.setStatus("F");
		}
		else
		{
			addSenderAccountRespDTO.setStatus("S");
			addSenderAccountRespDTO.setMessage("Record Modified Successfully");
		}		
		
		return addSenderAccountRespDTO;
	}
	
	public RemitAPIResponseDTO modifyACHAccount(SenderACHAccountAddRequestDTO senderACHAccountAddRequestDTO) throws SiteValidationException {
		
		SenderACHAccountAddResponseDTO senderACHAccountAddResponseDTO = new SenderACHAccountAddResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		RGUserController usrCntrl = new RGUserController();
		ArrayList<String> reqData = new ArrayList<String>();
		String loginid = "";
		//****************** Verify Data in requestHandlerDataObject ******************
				
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(senderACHAccountAddRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(senderACHAccountAddRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(senderACHAccountAddRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(senderACHAccountAddRequestDTO.getRemitRequestId());
	
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", senderACHAccountAddRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",senderACHAccountAddRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",senderACHAccountAddRequestDTO.getUserId());
	 
		siteValidation.checkMandatoryTxtbox("recordToken", "recordToken",senderACHAccountAddRequestDTO.getRecordToken());
		siteValidation.checkSpaceValueEntered("recordToken", "recordToken",senderACHAccountAddRequestDTO.getRecordToken());
		
		if(!"IUS".equals(senderACHAccountAddRequestDTO.getGroupId()))
		{
			siteValidation.checkMandatoryTxtbox("accountHolder", "label.common.accountHolderName", senderACHAccountAddRequestDTO.getAccountHolder());
			siteValidation.checkSpaceValueEntered("accountHolder", "label.common.accountHolderName", senderACHAccountAddRequestDTO.getAccountHolder());
			siteValidation.validateName("accountHolder", "label.common.accountHolderName", senderACHAccountAddRequestDTO.getAccountHolder());
		}
		
		siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", senderACHAccountAddRequestDTO.getBankName());
		siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", senderACHAccountAddRequestDTO.getBankName());
		siteValidation.validateBankName("bankName", "label.common.bankName", senderACHAccountAddRequestDTO.getBankName());
		
		siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", senderACHAccountAddRequestDTO.getAccountNo());
		siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", senderACHAccountAddRequestDTO.getAccountNo());
		siteValidation.checkNumericValue("accountNo", "label.common.accountNo", senderACHAccountAddRequestDTO.getAccountNo());
		
		if(!"".equals(senderACHAccountAddRequestDTO.getRoutingNumber())) {
			siteValidation.checkMandatoryTxtbox("routingNumber", "label.common.routingNumber", senderACHAccountAddRequestDTO.getRoutingNumber());
			siteValidation.checkSpaceValueEntered("routingNumber", "label.common.routingNumber", senderACHAccountAddRequestDTO.getRoutingNumber());
			siteValidation.checkNumericValue("routingNumber", "label.common.routingNumber", senderACHAccountAddRequestDTO.getRoutingNumber());
			siteValidation.validateLength("routingNumber", "label.common.routingNumber", senderACHAccountAddRequestDTO.getRoutingNumber(),9,9);
		}
		
		siteValidation.checkMandatoryTxtbox("accountType", "label.common.accountType", senderACHAccountAddRequestDTO.getAccountType());
		siteValidation.checkSpaceValueEntered("accountType", "label.common.accountType", senderACHAccountAddRequestDTO.getAccountType());
		siteValidation.checkStringValue("accountType", "label.common.accountType", senderACHAccountAddRequestDTO.getAccountType());
		siteValidation.validateLength("accountType", "label.common.accountType", senderACHAccountAddRequestDTO.getAccountType(),1,2);
		
		if(null != senderACHAccountAddRequestDTO.getProcessType() && !"".equals(senderACHAccountAddRequestDTO.getProcessType())) 
		{
			siteValidation.checkMandatoryTxtbox("processType", "label.common.processType", senderACHAccountAddRequestDTO.getProcessType());
			siteValidation.checkSpaceValueEntered("processType", "label.common.processType", senderACHAccountAddRequestDTO.getProcessType());
			siteValidation.checkStringValue("processType", "label.common.processType", senderACHAccountAddRequestDTO.getProcessType());
		}
		
		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", senderACHAccountAddRequestDTO.getAchAccId());
		siteValidation.checkSpaceValueEntered("achAccId", "achAccId", senderACHAccountAddRequestDTO.getAchAccId());
		siteValidation.checkNumberValue("achAccId", "achAccId", senderACHAccountAddRequestDTO.getAchAccId());
		siteValidation.validateLength("achAccId", "achAccId", senderACHAccountAddRequestDTO.getAchAccId(), 1 ,10);
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(senderACHAccountAddRequestDTO.getGroupId());                      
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, senderACHAccountAddRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+senderACHAccountAddRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		senderACHAccountAddResponseDTO.setRequestId(senderACHAccountAddRequestDTO.getRequestId());
		senderACHAccountAddResponseDTO.setResponseType(senderACHAccountAddRequestDTO.getRequestType());
		senderACHAccountAddResponseDTO.setGroupId(senderACHAccountAddRequestDTO.getGroupId());
		senderACHAccountAddResponseDTO.setResponseId(senderACHAccountAddRequestDTO.getRemitRequestId());

		String recordToken = "";
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			recordToken = encDec.decryptString(senderACHAccountAddRequestDTO.getRecordToken());
		}
		catch(Throwable t)
		{
			recordToken = "";
			Logger.log("Error while decrypting data", "Account.java", "AccountEP", t, Logger.CRITICAL,senderACHAccountAddRequestDTO.getGroupId());
		}				
		
		if(recordToken == null || recordToken.equals("") || !((recordToken.split("~")[1]).equals(senderACHAccountAddRequestDTO.getAchAccId()) && (recordToken.split("~")[0]).equals(senderACHAccountAddRequestDTO.getUserId())))
		{
			senderACHAccountAddResponseDTO.setErrorCode("4101");
			senderACHAccountAddResponseDTO.setErrorMessage("Invalid Record Token");
			senderACHAccountAddResponseDTO.setStatus("F");
			
			return senderACHAccountAddResponseDTO;
		}
		
		if("IUS".equals(senderACHAccountAddRequestDTO.getGroupId()))
		{
			ArrayList senderData = new ArrayList(); 
			try
			{
				senderData  = usrCntrl.getSenderDetails(senderACHAccountAddRequestDTO.getGroupId(), "", senderACHAccountAddRequestDTO.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getSenderDetails()  ", "API_User.java","UserEP", t, Logger.CRITICAL, senderACHAccountAddRequestDTO.getGroupId());
			}
	
			if(senderData != null && senderData.size() > 0)
			{	
				String [] temp	= (String [])senderData.get(0);	
				
				Integrations intg = new Integrations();
				
				String fullName = intg.getFullName(temp[0] == null ? "" : temp[0], temp[1] == null ? "" : temp[1], temp[2] == null ? "" : temp[2], " ");
				
				senderACHAccountAddRequestDTO.setAccountHolder(fullName.trim());
				loginid = temp[65] == null ? "" : temp[65];
			}
		}
		else
		{
			try
			{
				loginid = usrCntrl.getLoginId(senderACHAccountAddRequestDTO.getGroupId(), senderACHAccountAddRequestDTO.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in modifyACHAccount getLoginId()  ", "Account.java","AccountEP", t, Logger.CRITICAL, senderACHAccountAddRequestDTO.getGroupId());
			}
		}
		
		ArrayList resultAccessFlags = new ArrayList();
		String accAddFlag = "N";

		try
		{
			resultAccessFlags = usrCntrl.getAccessFlagsForSender(senderACHAccountAddRequestDTO.getGroupId(), senderACHAccountAddRequestDTO.getUserId(),"");

			if(resultAccessFlags != null && resultAccessFlags.size() > 0)
			{
				String [] temp	= (String [])resultAccessFlags.get(0);
				accAddFlag		= temp[2];
			}
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in Account modifyACHAccount getAccessFlagsForSender()  ", "Account.java","AccountEP", t, Logger.CRITICAL, senderACHAccountAddRequestDTO.getGroupId());
		}

		if(!accAddFlag.equalsIgnoreCase("Y"))
		{
			senderACHAccountAddResponseDTO.setErrorCode("4101");
			senderACHAccountAddResponseDTO.setErrorMessage("User is not allowed to add bank account");
			senderACHAccountAddResponseDTO.setStatus("F");
			
			return senderACHAccountAddResponseDTO;
		}
		
		String processType = "";
		ArrayList resultdata = new ArrayList();
		
		try
		{
			resultdata  = accCntrl.getRoutingNumberData(senderACHAccountAddRequestDTO.getGroupId(), senderACHAccountAddRequestDTO.getCountryCode(), senderACHAccountAddRequestDTO.getRoutingNumber()); //getRoutingList(routData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getRoutingNumberData ", "API_Account.java","AccountEP", t, Logger.CRITICAL, senderACHAccountAddRequestDTO.getGroupId());
		}
		
		if(resultdata != null && resultdata.size() > 0)
		{	
			String isYodleeSupported = "N";
			String [] temp	= (String [])resultdata.get(0);
				
			isYodleeSupported = (temp[2] == null ? "" : temp[2]);
			
			if(isYodleeSupported.equals("Y"))
				processType = "YODLEE";			
			else
				processType = "ACH";
		}		
		else
		{
			processType = "ACH" ;
			
			if("IUS".equals(senderACHAccountAddResponseDTO.getGroupId()))
			{
				senderACHAccountAddResponseDTO.setErrorCode("4110");
				senderACHAccountAddResponseDTO.setErrorMessage("Invalid Routing Number. Account cannot be modified.");
				senderACHAccountAddResponseDTO.setStatus("F");
				
				return 	senderACHAccountAddResponseDTO;
			}
		}
		
		reqData.add(senderACHAccountAddRequestDTO.getGroupId() == null ? "" : senderACHAccountAddRequestDTO.getGroupId());		//0
		reqData.add(senderACHAccountAddRequestDTO.getUserId() == null ? "" :senderACHAccountAddRequestDTO.getUserId());			//1
		reqData.add(loginid);										//loginId 2
		reqData.add(senderACHAccountAddRequestDTO.getAchAccId() == null ? "" :senderACHAccountAddRequestDTO.getAchAccId());		//3		
		reqData.add(senderACHAccountAddRequestDTO.getAccountHolder() == null ? "" :senderACHAccountAddRequestDTO.getAccountHolder());	//4
		reqData.add(senderACHAccountAddRequestDTO.getBankName() == null ? "" : senderACHAccountAddRequestDTO.getBankName()); 		//5
		reqData.add(senderACHAccountAddRequestDTO.getAccountNo() == null ? "" :senderACHAccountAddRequestDTO.getAccountNo());		//6
		reqData.add(senderACHAccountAddRequestDTO.getRoutingNumber() == null ? "" :senderACHAccountAddRequestDTO.getRoutingNumber());	//7
		reqData.add(senderACHAccountAddRequestDTO.getAccountType() == null ? "" :senderACHAccountAddRequestDTO.getAccountType());	//8
		reqData.add(processType);	//9
		
		int result = -1;
		try
		{
			result  = accCntrl.modifyACHAccount(reqData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in modifyACHAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, senderACHAccountAddRequestDTO.getGroupId());
		}
		

		if(result == -1)
		{
			senderACHAccountAddResponseDTO.setErrorCode("4005");
			senderACHAccountAddResponseDTO.setErrorMessage("Record Modification Failed");
			senderACHAccountAddResponseDTO.setStatus("F");
		}
		else
		{
			senderACHAccountAddResponseDTO.setStatus("S");
			senderACHAccountAddResponseDTO.setMessage("Record Modified Successfully");
		}		
		
		return senderACHAccountAddResponseDTO;
	}
	
	public RemitAPIResponseDTO deleteACHAccount(ACHAccountDeleteRequestDTO achAccountDeleteRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO achAccountDeleteRespDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		int result = -1;
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(achAccountDeleteRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(achAccountDeleteRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(achAccountDeleteRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(achAccountDeleteRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", achAccountDeleteRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", achAccountDeleteRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "userId", achAccountDeleteRequestDTO.getUserId());			
 
		siteValidation.checkMandatoryTxtbox("recordToken", "recordToken",achAccountDeleteRequestDTO.getRecordToken());
		siteValidation.checkSpaceValueEntered("recordToken", "recordToken",achAccountDeleteRequestDTO.getRecordToken());

		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", achAccountDeleteRequestDTO.getAchAccId());
		siteValidation.checkSpaceValueEntered("achAccId", "achAccId", achAccountDeleteRequestDTO.getAchAccId());
		siteValidation.checkNumberValue("achAccId", "achAccId", achAccountDeleteRequestDTO.getAchAccId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(achAccountDeleteRequestDTO.getGroupId());                           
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, achAccountDeleteRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+achAccountDeleteRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		achAccountDeleteRespDTO.setRequestId(achAccountDeleteRequestDTO.getRequestId());
		achAccountDeleteRespDTO.setResponseType(achAccountDeleteRequestDTO.getRequestType());
		achAccountDeleteRespDTO.setGroupId(achAccountDeleteRequestDTO.getGroupId());
		achAccountDeleteRespDTO.setResponseId(achAccountDeleteRequestDTO.getRemitRequestId());
		
		String recordToken = "";
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			recordToken = encDec.decryptString(achAccountDeleteRequestDTO.getRecordToken());
		}
		catch(Throwable t)
		{
			recordToken = "";
			Logger.log("Error while decrypting data", "API_Account.java", "AccountEP", t, Logger.CRITICAL,achAccountDeleteRequestDTO.getGroupId());
		}				
		
		if(recordToken == null || recordToken.equals("") || !((recordToken.split("~")[1]).equals(achAccountDeleteRequestDTO.getAchAccId()) && (recordToken.split("~")[0]).equals(achAccountDeleteRequestDTO.getUserId())))
		{
			achAccountDeleteRespDTO.setErrorCode("4101");
			achAccountDeleteRespDTO.setErrorMessage("Invalid Record Token");
			achAccountDeleteRespDTO.setStatus("F");
			
			return achAccountDeleteRespDTO;
		}
		
		try
		{
			result  = accCntrl.deleteACHAccount(achAccountDeleteRequestDTO.getGroupId(), achAccountDeleteRequestDTO.getUserId(), achAccountDeleteRequestDTO.getAchAccId());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in deleteACHAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, achAccountDeleteRequestDTO.getGroupId());
		}
		
		if(result != -1)
		{
			achAccountDeleteRespDTO.setStatus("S");
			achAccountDeleteRespDTO.setMessage("Record Deleted Successfully");
		}
		else
		{
			achAccountDeleteRespDTO.setErrorCode("4006");
			achAccountDeleteRespDTO.setErrorMessage("Record Deletion Failed");
			achAccountDeleteRespDTO.setStatus("F");
		}
		
		return achAccountDeleteRespDTO;
	}

	public UserDataListResponseDTO getAbroadBankList(SenderAccountAddRequestDTO abroadBankListAPIReqDto) throws SiteValidationException {
		UserDataListResponseDTO senderAccountListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		ArrayList<Map<String,String>> senderBankList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(abroadBankListAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(abroadBankListAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(abroadBankListAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(abroadBankListAPIReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", abroadBankListAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", abroadBankListAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", abroadBankListAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", abroadBankListAPIReqDto.getCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", abroadBankListAPIReqDto.getBankName());
		siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", abroadBankListAPIReqDto.getBankName());
		siteValidation.validateBankName("bankName", "label.common.bankName", abroadBankListAPIReqDto.getBankName());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(abroadBankListAPIReqDto.getGroupId());                   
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, abroadBankListAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+abroadBankListAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		senderAccountListRespDTO.setRequestId(abroadBankListAPIReqDto.getRequestId());
		senderAccountListRespDTO.setResponseType(abroadBankListAPIReqDto.getRequestType());
		senderAccountListRespDTO.setGroupId(abroadBankListAPIReqDto.getGroupId());
		senderAccountListRespDTO.setResponseId(abroadBankListAPIReqDto.getRemitRequestId());
		
		ArrayList bankData = new ArrayList();
		
		bankData.add(abroadBankListAPIReqDto.getGroupId());
		bankData.add(abroadBankListAPIReqDto.getCountryCode());
		bankData.add(abroadBankListAPIReqDto.getBankName());
		
		try
		{
			result  = accCntrl.getAbroadBankList(bankData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getAbroadBankList ", "API_Account.java","AccountEP", t, Logger.CRITICAL, abroadBankListAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> senderBankMap = new HashMap<String, String>();
				
				senderBankMap.put("bankName", temp[0] == null ? "" : temp[0]);
				
				senderBankList.add(senderBankMap);				
			}
			
			senderAccountListRespDTO.setHasNext("0");
			senderAccountListRespDTO.setResponseData(senderBankList);
			senderAccountListRespDTO.setStatus("S");
			senderAccountListRespDTO.setMessage("Success");
		}
		else
		{
			senderAccountListRespDTO.setErrorCode("4003");
			senderAccountListRespDTO.setErrorMessage("No Records Found");
			senderAccountListRespDTO.setStatus("F");
		}
		
		return senderAccountListRespDTO;
	}

	public UserDataListResponseDTO getRoutingList(SenderAccountAddRequestDTO routingListAPIReqDto) throws SiteValidationException {
		UserDataListResponseDTO senderAccountListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		ArrayList<Map<String,String>> routingList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(routingListAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(routingListAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(routingListAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(routingListAPIReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", routingListAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", routingListAPIReqDto.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", routingListAPIReqDto.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", routingListAPIReqDto.getCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("routingNumber", "label.common.routingNumber", routingListAPIReqDto.getRoutingNumber());
		siteValidation.checkSpaceValueEntered("routingNumber", "label.common.routingNumber", routingListAPIReqDto.getRoutingNumber());
		siteValidation.checkNumericValue("routingNumber", "label.common.routingNumber", routingListAPIReqDto.getRoutingNumber());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(routingListAPIReqDto.getGroupId());                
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, routingListAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+routingListAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		senderAccountListRespDTO.setRequestId(routingListAPIReqDto.getRequestId());
		senderAccountListRespDTO.setResponseType(routingListAPIReqDto.getRequestType());
		senderAccountListRespDTO.setGroupId(routingListAPIReqDto.getGroupId());
		senderAccountListRespDTO.setResponseId(routingListAPIReqDto.getRemitRequestId());
		
		ArrayList bankData = new ArrayList();
		
		bankData.add(routingListAPIReqDto.getGroupId());
		bankData.add(routingListAPIReqDto.getCountryCode());
		bankData.add(routingListAPIReqDto.getRoutingNumber());
		
		try
		{
			result  = accCntrl.getRoutingList(bankData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getRoutingList ", "API_Account.java","AccountEP", t, Logger.CRITICAL, routingListAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> senderBankMap = new HashMap<String, String>();
				
				senderBankMap.put("routingNumber", temp[0] == null ? "" : temp[0]);
				
				routingList.add(senderBankMap);				
			}
			
			senderAccountListRespDTO.setHasNext("0");
			senderAccountListRespDTO.setResponseData(routingList);
			senderAccountListRespDTO.setStatus("S");
			senderAccountListRespDTO.setMessage("Success");
		}
		else
		{
			senderAccountListRespDTO.setErrorCode("4003");
			senderAccountListRespDTO.setErrorMessage("No Records Found");
			senderAccountListRespDTO.setStatus("F");
		}
		
		return senderAccountListRespDTO;
	}

	public YodleeResponseDTO getYodleeVeriLink(YodleeRequestDTO yodleeRequestDTO) throws SiteValidationException {
		
		YodleeResponseDTO yodleeRespDTO = new YodleeResponseDTO();
		
		ArrayList<Map<String,String>> yodleeData = new ArrayList<>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(yodleeRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(yodleeRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(yodleeRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(yodleeRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", yodleeRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", yodleeRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "userId", yodleeRequestDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", yodleeRequestDTO.getAchAccId());
		siteValidation.checkSpaceValueEntered("achAccId", "achAccId", yodleeRequestDTO.getAchAccId());
		siteValidation.checkNumberValue("achAccId", "achAccId", yodleeRequestDTO.getAchAccId());
		siteValidation.validateLength("achAccId", "achAccId", yodleeRequestDTO.getAchAccId(), 1 ,10);
			
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(yodleeRequestDTO.getGroupId());            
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, yodleeRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+yodleeRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		yodleeRespDTO.setRequestId(yodleeRequestDTO.getRequestId());
		yodleeRespDTO.setResponseType(yodleeRequestDTO.getRequestType());
		yodleeRespDTO.setGroupId(yodleeRequestDTO.getGroupId());
		yodleeRespDTO.setResponseId(yodleeRequestDTO.getRemitRequestId());
		
		//String yodleeUrl = "https://axisbankstagerest.yodlee.com/services/srest/axisbank/v1.0/jsonsdk/TransferAccountManagement/removeTransferAccount?cobSessionToken=09272016_0:39af67b1828a8ca522ab80d162c605b01f74094db4f670195b0cf9924ae5cac0566c2c766f1ba97f3b23136401f5834654b95a259b861cf1a70155d01107f9ae&transferAccountId=11382508&userSessionToken=09272016_0:70bf99ca6be148db54e2071f3dfd78e9fca05b5f5e0de02f73a28aff25c5f7ecf205eb3a5f5c6d59decac9988ae419b2c41686c3b27160e0a45b2f452c951886", status = "S";
		//String yodleeUrl = "https://finapp.icicibankm2istage.yodlee.com/authenticate/iciciiav/app=10003620&redirectReq=true&rsession=09122014_0%3A2e645116cf06255e61e3f33ed6722bc83e065c0dec9c29ea59a01c618f7215022ef6f7c9bd8e3d73a96eff1deda32dc5e6837c107538e989e6a1a3408cf736d3&extraParams=callback%3Dhttps%3A%2F%2Fqaone.remit.in%2Fsecure%2Fadmin%2Ft%2FyodleeCallBack.jsp&token=a699833274c62a12cdf69ff1202bedc8b17e65f51f1a630deaac3448b37902e7";
		//String status = "S";
		//String yodleeResponse = status + "~" + yodleeUrl;
		
		Logger.log("Yodlee yodleeRequestDTO.getAchAccId() : " + yodleeRequestDTO.getAchAccId(), "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());

		
		YodleeUtil yodUtil = new YodleeUtil();
		ArrayList yodResponse = new ArrayList();
		YodleeIntegrationsController yodIntgCntrl = new YodleeIntegrationsController();
		int attemptCount = 1;
		
		try
		{
			attemptCount = yodIntgCntrl.getTxnYodleeAttemptCount(yodleeRequestDTO.getGroupId(), yodleeRequestDTO.getUserId(), yodleeRequestDTO.getAchAccId());
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in calling getTxnYodleeAttemptCount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
		}
		
		try
		{
			yodResponse = yodUtil.generateYodleeUrl(yodleeRequestDTO.getGroupId(), yodleeRequestDTO.getAchAccId(), yodleeRequestDTO.getUserId());
			Logger.log("Yodlee yodResponse : " + yodResponse, "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in calling generateYodleeUrl ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
		}	
		
		
		String yodleeId = "", yodleeApiStatus = "F", itemAccountId = "", rsession = "", iav_token = "", yodleeUrl = "", yodleeReqBody = "", callback = "", app = "", errorMsg = "";
		
		if(yodResponse != null && yodResponse.size() > 0)
		{
			Logger.log("Yodlee yodResponse : " + yodResponse, "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());

			yodleeApiStatus = yodResponse.get(0) == null ? "" : (String)yodResponse.get(0);
			itemAccountId 	= yodResponse.get(1) == null ? "" : (String)yodResponse.get(1);
			rsession	 	= yodResponse.get(2) == null ? "" : (String)yodResponse.get(2);
			iav_token 		= yodResponse.get(3) == null ? "" : (String)yodResponse.get(3);	
			yodleeUrl		= yodResponse.get(4) == null ? "" : (String)yodResponse.get(4);
			yodleeReqBody	= yodResponse.get(5) == null ? "" : (String)yodResponse.get(5);
			callback		= yodResponse.get(6) == null ? "" : (String)yodResponse.get(6);
			app				= yodResponse.get(7) == null ? "" : (String)yodResponse.get(7);
			errorMsg		= yodResponse.get(8) == null ? "" : (String)yodResponse.get(8);
			yodleeId		= yodResponse.get(10) == null ? "" : (String)yodResponse.get(10);
			
			Logger.log("Yodlee yodleeApiStatus : " + yodleeApiStatus + "  yodleeReqBody : " + yodleeReqBody, "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());
		} 
		
		/*
		if(addResult[1] > 0 && "YODLEE".equals(processType))
		{
			try
			{
				yodLoginRes = yodIntegrations.YodleeCobLoginIntegration(achAccId,addSenderACHAccountAPIReqDto.getGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in calling YodleeCobLoginIntegration ", "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
			}
		}
		Logger.log("COB Login response :"+ yodLoginRes, "API_Account.java", "AccountEP", null, Logger.INFO, addSenderACHAccountAPIReqDto.getGroupId());
		
		String cobrandId = "",cobSessionToken = "",integrationFlag = "";
		
		if(yodLoginRes.indexOf("~") > -1)
		{
			String temp[] = yodLoginRes.split("~", -1);
			
			integrationFlag = temp[0] == null ? "" : temp[0];
			yodLoginRes 	= temp[1] == null ? "" : temp[1];
			cobrandId 		= temp[2] == null ? "" : temp[2];
			cobSessionToken = temp[3] == null ? "" : temp[3];				
		} 
		 
		 */
		
		
		if("S".equals(yodleeApiStatus))
		{
			yodleeRespDTO.setYodleeUrl(yodleeUrl + "?" + yodleeReqBody);
			yodleeRespDTO.setItemAccountId(itemAccountId);
			yodleeRespDTO.setRsession(rsession);
			yodleeRespDTO.setIav_token(iav_token);
			yodleeRespDTO.setBaseUrl(yodleeUrl);
			yodleeRespDTO.setApp(app);
			yodleeRespDTO.setExtraParams(callback + "&itemAccountId=" + itemAccountId);
			yodleeRespDTO.setYodleeId(yodleeId);
			yodleeRespDTO.setStatus("S");
			yodleeRespDTO.setMessage("Success");
			yodleeRespDTO.setAttemptCount("" + attemptCount);
		}
		else
		{
			yodleeRespDTO.setErrorCode("4003");
			//yodleeRespDTO.setErrorMessage("Error in getting Yodlee url");
			yodleeRespDTO.setErrorMessage(errorMsg);
			yodleeRespDTO.setStatus("F");
		}
		
		return yodleeRespDTO;
	}
	
	public SenderCountResponse getSenderAccountCount(RemitAPIRequestDTO remitAPIRequestDTO) throws Throwable{
		
		SenderCountResponse senderCountResponse = new SenderCountResponse();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", remitAPIRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "userId", remitAPIRequestDTO.getUserId());			
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIRequestDTO.getGroupId());                     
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, remitAPIRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		senderCountResponse.setRequestId(remitAPIRequestDTO.getRequestId());
		senderCountResponse.setResponseType(remitAPIRequestDTO.getRequestType());
		senderCountResponse.setGroupId(remitAPIRequestDTO.getGroupId());
		senderCountResponse.setResponseId(remitAPIRequestDTO.getRemitRequestId());
		
		GroupController grpCntrl = new GroupController();	
		
		ArrayList groupServiceData = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		try
		{
			groupServiceData = grpCntrl.getGroupServiceList(remitAPIRequestDTO.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getGroupServiceList()  ", "API_Account.java","AccountEP", t, Logger.CRITICAL,remitAPIRequestDTO.getGroupId());
		}
		
		int sendAccMaxCount = -1; 
		
		if(groupServiceData != null && groupServiceData.size() > 0)
		{
			String[] temp = (String[])groupServiceData.get(0);
			
			sendAccMaxCount = Integer.parseInt(temp[10] == null ? "-1" : temp[10]);
		}
		
		if(sendAccMaxCount != -1)
		{
			try
			{
				result  = accCntrl.getSenderAccountCount(remitAPIRequestDTO.getGroupId(), remitAPIRequestDTO.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in getSenderAccountCount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			}
	
			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
					
				int sendAccCount = Integer.parseInt(temp[0] == null ? "0" : temp[0]);
				
				senderCountResponse.setCurrentCount(String.valueOf(sendAccCount));
				
				int sendCount = sendAccMaxCount - sendAccCount;
				
				if(sendCount < 0)
					sendCount = 0;
				
				if(sendCount == 0)
				{
					senderCountResponse.setMessage(EnvProperties.getMessage("message.cipaccountAddcount.exceed",language));
					senderCountResponse.setStatus("F");
				}
				else
				{
					senderCountResponse.setMessage(EnvProperties.getMessage("message.cipaccountAddcount.available",language));
					senderCountResponse.setStatus("S");
				}
				
				senderCountResponse.setPendingCount(String.valueOf(sendCount));
			}
			else
			{
				senderCountResponse.setCurrentCount("0");
				senderCountResponse.setPendingCount(String.valueOf(sendAccMaxCount));
				senderCountResponse.setStatus("S");
				senderCountResponse.setMessage(EnvProperties.getMessage("message.cipaccountAddcount.available",language));
			}
		}
		else
		{
			try
			{
				result  = accCntrl.getSenderAccountCount(remitAPIRequestDTO.getGroupId(), remitAPIRequestDTO.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in getSenderAccountCountA ", "API_Account.java","AccountEP", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			}
	
			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
					
				int sendAccCount = Integer.parseInt(temp[0] == null ? "0" : temp[0]);
				
				senderCountResponse.setCurrentCount(String.valueOf(sendAccCount));
			}
			else
				senderCountResponse.setCurrentCount("0");
			
			senderCountResponse.setPendingCount("1");
			senderCountResponse.setStatus("S");
			senderCountResponse.setMessage(EnvProperties.getMessage("message.cipaccountAddcount.nolimit",language));	
		}
		
		return senderCountResponse;
	}
	
	public SenderCountResponse getAchAccountCount(RemitAPIRequestDTO remitAPIRequestDTO) throws Throwable{
		
		SenderCountResponse senderCountResponse = new SenderCountResponse();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", remitAPIRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "userId", remitAPIRequestDTO.getUserId());			
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIRequestDTO.getGroupId());                          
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, remitAPIRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		senderCountResponse.setRequestId(remitAPIRequestDTO.getRequestId());
		senderCountResponse.setResponseType(remitAPIRequestDTO.getRequestType());
		senderCountResponse.setGroupId(remitAPIRequestDTO.getGroupId());
		senderCountResponse.setResponseId(remitAPIRequestDTO.getRemitRequestId());
		
		GroupController grpCntrl = new GroupController();	
		
		ArrayList groupServiceData = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		try
		{
			groupServiceData = grpCntrl.getGroupServiceList(remitAPIRequestDTO.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getGroupServiceList()  ", "API_Account.java","AccountEP", t, Logger.CRITICAL,remitAPIRequestDTO.getGroupId());
		}
		
		int sendAccMaxCount = -1; 
		
		if(groupServiceData != null && groupServiceData.size() > 0)
		{
			String[] temp = (String[])groupServiceData.get(0);
			
			sendAccMaxCount = Integer.parseInt(temp[10] == null ? "-1" : temp[10]);
		}
		
		if(sendAccMaxCount != -1)
		{
			try
			{
				result  = accCntrl.getAchAccountCount(remitAPIRequestDTO.getGroupId(), remitAPIRequestDTO.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in getAchAccountCount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			}
	
			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
					
				int achAccCount = Integer.parseInt(temp[0] == null ? "0" : temp[0]);
				senderCountResponse.setCurrentCount(String.valueOf(achAccCount));
				
				int sendCount = sendAccMaxCount - achAccCount;
				
				if(sendCount < 0)
					sendCount = 0;
				
				if(sendCount == 0)
				{
					senderCountResponse.setMessage(EnvProperties.getMessage("message.achaccountAddcount.exceed",language));
					senderCountResponse.setStatus("F");
				}
				else
				{
					senderCountResponse.setStatus("S");
					senderCountResponse.setMessage(EnvProperties.getMessage("message.achaccountAddcount.available",language));
				}
				
				senderCountResponse.setPendingCount(String.valueOf(sendCount));
				
			}
			else
			{
				senderCountResponse.setCurrentCount("0");
				senderCountResponse.setPendingCount(String.valueOf(sendAccMaxCount));
				senderCountResponse.setStatus("S");
				senderCountResponse.setMessage(EnvProperties.getMessage("message.achaccountAddcount.available",language));
			}
		}
		else
		{
			try
			{
				result  = accCntrl.getAchAccountCount(remitAPIRequestDTO.getGroupId(), remitAPIRequestDTO.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in getAchAccountCountA ", "API_Account.java","AccountEP", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			}
	
			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
					
				int achAccCount = Integer.parseInt(temp[0] == null ? "0" : temp[0]);
				senderCountResponse.setCurrentCount(String.valueOf(achAccCount));
			}
			else
				senderCountResponse.setCurrentCount("0");
				
			senderCountResponse.setPendingCount("1");
			senderCountResponse.setStatus("S");
			senderCountResponse.setMessage(EnvProperties.getMessage("message.achaccountAddcount.nolimit",language));	
		}
		
		return senderCountResponse;
	}
	public RemitAPIResponseDTO getSubDollarVerification(SubDollarTransferRequestDTO subDollarTransferRequestDTO) throws Throwable {
		
		RemitAPIResponseDTO achAccountDataResponseDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		RGUserController usrCntrl = new RGUserController();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(subDollarTransferRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(subDollarTransferRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(subDollarTransferRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(subDollarTransferRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", subDollarTransferRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",subDollarTransferRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",subDollarTransferRequestDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", subDollarTransferRequestDTO.getAchAccId());
		siteValidation.checkSpaceValueEntered("achAccId", "achAccId", subDollarTransferRequestDTO.getAchAccId());
		siteValidation.checkNumberValue("achAccId", "achAccId", subDollarTransferRequestDTO.getAchAccId());
		siteValidation.validateLength("achAccId", "achAccId", subDollarTransferRequestDTO.getAchAccId(), 1 ,10);
		
		siteValidation.checkMandatoryTxtbox("creditValue1", "creditValue1", subDollarTransferRequestDTO.getCreditValue1());
		siteValidation.checkSpaceValueEntered("creditValue1", "creditValue1", subDollarTransferRequestDTO.getCreditValue1());
		
		siteValidation.checkMandatoryTxtbox("creditValue2", "creditValue2", subDollarTransferRequestDTO.getCreditValue2());
		siteValidation.checkSpaceValueEntered("creditValue2", "creditValue2", subDollarTransferRequestDTO.getCreditValue2());
		
		if(null != (subDollarTransferRequestDTO.getCreditValue3()) && !"".equals(subDollarTransferRequestDTO.getCreditValue3()))
		{
			//siteValidation.checkMandatoryTxtbox("creditValue3", "creditValue3", subDollarTransferRequestDTO.getCreditValue3());
			siteValidation.checkSpaceValueEntered("creditValue3", "creditValue3", subDollarTransferRequestDTO.getCreditValue3());
		}

		if ((!(subDollarTransferRequestDTO.getCreditValue1().startsWith("0") || subDollarTransferRequestDTO.getCreditValue1().startsWith("."))) || subDollarTransferRequestDTO.getCreditValue1().indexOf(".") == -1)
		{	
			Map<String, String> map = new HashMap<String, String>();
			map.put("context","label.common.creditValue1");
			map.put("max","1");
			siteValidation.addErrorMessage("creditValue1", "constraint.Max.violated", map, subDollarTransferRequestDTO.getCreditValue1());
		}
		
		if ((!(subDollarTransferRequestDTO.getCreditValue2().startsWith("0") || subDollarTransferRequestDTO.getCreditValue2().startsWith("."))) || subDollarTransferRequestDTO.getCreditValue2().indexOf(".") == -1)
		{
			Map<String, String> map = new HashMap<String, String>();
			map.put("context","label.common.creditValue2");
			map.put("max","1");
			siteValidation.addErrorMessage("creditValue2", "constraint.Max.violated", map, subDollarTransferRequestDTO.getCreditValue2());
		}
		if(null != (subDollarTransferRequestDTO.getCreditValue3()) && !"".equals(subDollarTransferRequestDTO.getCreditValue3()))
		{
			if ((!(subDollarTransferRequestDTO.getCreditValue3().startsWith("0") || subDollarTransferRequestDTO.getCreditValue3().startsWith("."))) || subDollarTransferRequestDTO.getCreditValue3().indexOf(".") == -1)
			{
				Map<String, String> map = new HashMap<String, String>();
				map.put("context","label.common.creditValue3");
				map.put("max","1");
				siteValidation.addErrorMessage("creditValue3", "constraint.Max.violated", map, subDollarTransferRequestDTO.getCreditValue3());
			}
		}

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(subDollarTransferRequestDTO.getGroupId());                  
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, subDollarTransferRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+subDollarTransferRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		achAccountDataResponseDTO.setRequestId(subDollarTransferRequestDTO.getRequestId());
		achAccountDataResponseDTO.setResponseType(subDollarTransferRequestDTO.getRequestType());
		achAccountDataResponseDTO.setGroupId(subDollarTransferRequestDTO.getGroupId());
		achAccountDataResponseDTO.setResponseId(subDollarTransferRequestDTO.getRemitRequestId());
		
		GroupController grpCntrl = new GroupController();	
		
		ArrayList groupServiceData = new ArrayList<>();
		
		try
		{
			groupServiceData = grpCntrl.getGroupServiceList(subDollarTransferRequestDTO.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getGroupServiceList()  ", "API_Account.java","AccountEP", t, Logger.CRITICAL,subDollarTransferRequestDTO.getGroupId());
		}
		
		int ACH_ACCOUNT_VERIFICATION_ATTEMPTS = -1; 
		
		if(groupServiceData != null && groupServiceData.size() > 0)
		{
			String[] temp = (String[])groupServiceData.get(0);
			
			ACH_ACCOUNT_VERIFICATION_ATTEMPTS = Integer.parseInt(temp[30] == null ? "3" : temp[30]);
		}
		
		String loginid = "" ;
		
		try
		{
			loginid = usrCntrl.getLoginId(subDollarTransferRequestDTO.getGroupId(), subDollarTransferRequestDTO.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in Account addSenderAccount getLoginId()  ", "Account.java","AccountEP", t, Logger.CRITICAL, subDollarTransferRequestDTO.getGroupId());
		}
		
		ArrayList resultAccessFlags = new ArrayList();
		String accAddFlag = "N";

		try
		{
			resultAccessFlags = usrCntrl.getAccessFlagsForSender(subDollarTransferRequestDTO.getGroupId(), subDollarTransferRequestDTO.getUserId(),"");

			if(resultAccessFlags != null && resultAccessFlags.size() > 0)
			{
				String [] temp	= (String [])resultAccessFlags.get(0);
				accAddFlag		= temp[2];
			}
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in Account addSenderAccount getAccessFlagsForSender()  ", "Account.java","AccountEP", t, Logger.CRITICAL, subDollarTransferRequestDTO.getGroupId());
		}

		if(!accAddFlag.equalsIgnoreCase("Y"))
		{
			achAccountDataResponseDTO.setErrorCode("4101");
			achAccountDataResponseDTO.setErrorMessage("User is not allowed to add bank account");
			achAccountDataResponseDTO.setStatus("F");
			
			return achAccountDataResponseDTO;
		}
		
		DecimalFormat formatter = new DecimalFormat("#0.00");
		
		if(null == subDollarTransferRequestDTO.getCreditValue3() || "".equals(subDollarTransferRequestDTO.getCreditValue3()))
		{
			subDollarTransferRequestDTO.setCreditValue3("0.00");
		}
		
		String amount1 = ("" + formatter.format(Double.parseDouble(""+subDollarTransferRequestDTO.getCreditValue1().trim())));
		String amount2 = ("" + formatter.format(Double.parseDouble(""+subDollarTransferRequestDTO.getCreditValue2().trim())));
		String amount3 = ("" + formatter.format(Double.parseDouble(""+subDollarTransferRequestDTO.getCreditValue3().trim())));
		

		ArrayList<String> reqData = new ArrayList<String>();
		
		reqData.add(subDollarTransferRequestDTO.getGroupId() == null ? "" :subDollarTransferRequestDTO.getGroupId());	//0
		reqData.add(subDollarTransferRequestDTO.getUserId() == null ? "" : subDollarTransferRequestDTO.getUserId()); 	//1
		reqData.add(loginid); 	//2
		reqData.add("2");		//3
		reqData.add("SEND");	//4
		reqData.add(subDollarTransferRequestDTO.getAchAccId() == null ? "" :subDollarTransferRequestDTO.getAchAccId());		//5
		reqData.add("" + formatter.format(Double.parseDouble(""+amount1.trim())));	//6
		reqData.add("" + formatter.format(Double.parseDouble(""+amount2.trim())));	//7
		reqData.add("" + formatter.format(Double.parseDouble(""+amount3.trim())));	//8
		reqData.add("" + ACH_ACCOUNT_VERIFICATION_ATTEMPTS);	//9
	
		int result = -1;
		try
		{
			result  = accCntrl.verifyAccount(reqData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in verifyAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, subDollarTransferRequestDTO.getGroupId());
		}
		

		if(result == -1)
		{
			int noOfFailedAttempts = 0;
			try
			{
				noOfFailedAttempts = accCntrl.getNoOfVerifyAttempts(subDollarTransferRequestDTO.getGroupId(), subDollarTransferRequestDTO.getUserId(),subDollarTransferRequestDTO.getAchAccId()); 
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in getNoOfVerifyAttempts ", "API_Account.java","AccountEP", t, Logger.CRITICAL, subDollarTransferRequestDTO.getGroupId());
			}
			
			if(noOfFailedAttempts == 0)
			{
				achAccountDataResponseDTO.setErrorCode("4005");
				achAccountDataResponseDTO.setErrorMessage("Failed to verify");
				achAccountDataResponseDTO.setStatus("F");
				return achAccountDataResponseDTO;
			}
			
			int remainingAttempts = ACH_ACCOUNT_VERIFICATION_ATTEMPTS - noOfFailedAttempts;
			
			if(noOfFailedAttempts >= ACH_ACCOUNT_VERIFICATION_ATTEMPTS)
			{
				int intResult = -1 ;

				achAccountDataResponseDTO.setErrorCode("4005");
				achAccountDataResponseDTO.setErrorMessage("Account De-activated");
				achAccountDataResponseDTO.setStatus("F");
			}
			else
			{
				achAccountDataResponseDTO.setStatus("F");
				achAccountDataResponseDTO.setErrorCode("4704");
				achAccountDataResponseDTO.setErrorMessage("You have entered incorrect amount(s) and have "+remainingAttempts+" more attempts remaining to enter the right amount(s). Please re-confirm the two amount(s) of less than 1 dollar credited to your accounts. Do not enter the debited amount."	);
			}			
		}
		else
		{
			achAccountDataResponseDTO.setStatus("S");
			achAccountDataResponseDTO.setMessage("Success");
		}	
		
		return achAccountDataResponseDTO;
	}
	
	public RemitAPIResponseDTO updateYodlleCallbackResponse(YodleeCallbackRequestDTO requestDto) throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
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
		
		siteValidation.checkMandatoryTxtbox("yodleeId", "yodleeId", requestDto.getYodleeId());
		
		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", requestDto.getAchAccId());
		
		siteValidation.checkMandatoryTxtbox("callBackResponse", "callBackResponse", requestDto.getCallBackResponse());
			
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
		 
		String urlResponse = base64.decodeString(requestDto.getCallBackResponse());
		
		Map responseDataHm		= new HashMap();
		String  status = "" ,urlPacket = "",urlRes = "" ,itemId = "",bankName = "" ,	providerAccountId ="" ,
		code = "", reason = "" ,finalReq = "" ,finalRes = "" , finalStatus = "" ;
		
		ArrayList urlRes1  ;
		JSONArray jsonArray;
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
	
		Logger.log("urlResponse : "+urlResponse + " userId : "+requestDto.getUserId(), "Account.java", "AccountEP",null, Logger.INFO,requestDto.getUserId());
		
		if(urlResponse == null || (urlResponse).equals(""))	
		{
			urlResponse = "Close On Yodlee Site";
			status = "VERIFICATION CANCEL";
			Logger.log("URL DETAILS urlResponse : "+urlResponse+" status : "+status +" userID : "+requestDto.getUserId()+"-"+requestDto.getAchAccId(), "Accouunt.jsp", "getYodleeResStatus",null, Logger.INFO,requestDto.getGroupId());
		}
		else
		{
			Logger.log("URL DETAILS else  \nurlResponse : "+urlResponse+" \nstatus : "+status +" userID : "+requestDto.getUserId()+"-"+requestDto.getAchAccId(), "getYodleeResStatus.jsp", "getYodleeResStatus",null, Logger.INFO,requestDto.getGroupId());
	
			if(urlResponse != null && !urlResponse.equals(""))
			{	
				try
				{
					urlResponse = URLDecoder.decode(urlResponse,"UTF-8");
					Logger.log("urlResponse 2: "+urlResponse + " userId : "+requestDto.getUserId(), "Account.java", "AccountEP",null, Logger.INFO,requestDto.getUserId());
					urlPacket = urlResponse.substring(urlResponse.lastIndexOf('=') + 1);
					Logger.log("urlPacket : "+urlPacket + "userID : "+requestDto.getUserId()+"-"+requestDto.getAchAccId(), "Account.java", "AccountEP",null, Logger.INFO,requestDto.getUserId());
				} 
				catch (UnsupportedEncodingException e) 
				{
					Logger.log("Error while decrypting urlResponse : "+urlResponse+"\nuserID : "+requestDto.getUserId()+"-"+requestDto.getAchAccId(), "Account.java", "AccountEP", e, Logger.CRITICAL,requestDto.getGroupId());
				}
	
				urlRes1 = new ArrayList();
				urlRes1.add(urlPacket);
				Map responseHm = trjsonp.readJSONRequestData(urlRes1);	
	
				itemId				= (String)responseHm.get("itemId");
				status				= (String)responseHm.get("status");
				bankName			= (String)responseHm.get("bankName");
				providerAccountId	= (String)responseHm.get("providerAccountId");
				code				= (String)responseHm.get("code");
				reason				= (String)responseHm.get("reason");
				
				finalReq = "query Response from yodlee";
				finalRes = urlPacket;
				finalStatus = status;
	
				Logger.log("URL RESPONSE DETAILS itemId : "+itemId+" status : "+status +" code : "+code+"reason : "+reason+" bankName : "+bankName+" providerAccountId : "+providerAccountId+"urlPacket"+urlPacket+" userId : "+requestDto.getUserId()+"-"+requestDto.getAchAccId(), "Account.java", "AccountEP",null, Logger.INFO,requestDto.getGroupId());
			}
			else
			{	
				itemId = siteValidation.getMessageParam("itemId") == null ? "" : siteValidation.getMessageParam("itemId");
				status = "Close On Yodlee Site";
				
				finalStatus = status;
				
				Logger.log("URL RESPONSE DETAILS in else itemId : "+itemId+" status : "+status +" userId : "+requestDto.getUserId(), "Account.java", "AccountEP",null, Logger.INFO,requestDto.getGroupId());
			}	
		}
		
		 int result = -1;
		
		 ArrayList reqData =new ArrayList();
			
		 reqData.add(requestDto.getGroupId() == null ? "" :requestDto.getGroupId());	//0
		 reqData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); 		//1
		 reqData.add(requestDto.getAchAccId() == null ? "" :requestDto.getAchAccId());		//2
		 reqData.add(requestDto.getYodleeId() == null ? "" :requestDto.getYodleeId());	//3
		 reqData.add(finalReq == null ? "" :finalReq);	//4
		 reqData.add(finalRes == null ? "" :finalRes);	//5
		 reqData.add(finalStatus == null ? "" :finalStatus);	//6
		
		try
		{
			result  = accCntrl.updateYodleeRequestResponse(reqData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in updateYodleeRequestResponse ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
	
		if(result == -1)
		{
			remitAPIRespDTO.setErrorCode("4005");
			remitAPIRespDTO.setErrorMessage("Record Modification Failed");
			remitAPIRespDTO.setStatus("F");
		}
		else
		{
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setMessage("Record Modified Successfully");
		}	
		
		if(!status.equals("VERIFICATION_SUCCESS"))
		{
			ArrayList updateData	= new ArrayList();
			int updateSatus = -1;
			
			updateData.add(requestDto.getGroupId() == null ? "" :requestDto.getGroupId());//0
			updateData.add(requestDto.getUserId() == null ? "" :requestDto.getUserId());//1
			updateData.add(requestDto.getAchAccId() == null ? "" :requestDto.getAchAccId());//2
			updateData.add("ACH");//3
			
			try
			{
			
				updateSatus = accCntrl.updateACHStatus(updateData);
			}
			
			catch(Throwable t)
			{
				Logger.log("Error updateACHStatus userId : "+requestDto.getUserId()+"-"+requestDto.getAchAccId(), "Account.java", "AccountEP", t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(updateSatus == -1)
			{
				remitAPIRespDTO.setErrorCode("4005");
				remitAPIRespDTO.setErrorMessage("Record Modification Failed");
				remitAPIRespDTO.setStatus("F");
			}
			else
			{
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setMessage("Record Modified Successfully");
			}
		}
		
		if(!itemId.equals(""))
		{
			ArrayList updateData	= new ArrayList();
			int updateURLRes = -1;
					
			try
			{
				updateData.add(status == null ? "" :status);//0
				updateData.add(urlResponse == null ? "" :urlResponse );//1
				updateData.add(bankName == null ? "" :bankName);//2
				updateData.add(providerAccountId == null ? "" :providerAccountId);//3
				updateData.add(requestDto.getGroupId() == null ? "" :requestDto.getGroupId());//4
				updateData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());//5
				updateData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());//6
				updateData.add(itemId == null ? "" :itemId);//7
				updateData.add(requestDto.getYodleeId() == null ? "" :requestDto.getYodleeId());//8
	
				updateURLRes = accCntrl.updateYodleeResponse(updateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error updateYodleeResponse userId : "+requestDto.getUserId()+"-"+requestDto.getAchAccId(), "Account.java", "AccountEP", t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(result == -1)
			{
				remitAPIRespDTO.setErrorCode("4005");
				remitAPIRespDTO.setErrorMessage("Record Modification Failed");
				remitAPIRespDTO.setStatus("F");
			}
			else
			{
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setMessage("Record Modified Successfully");
			}
		}
		
		return remitAPIRespDTO;
	}

	public RemitAPIResponseDTO getPaymentOptions(PaymentOptionRequestDTO paymentReqDTO) throws SiteValidationException {
		
		UserDataListResponseDTO paymentResDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		ArrayList<Map<String,String>> yodleeData = new ArrayList<>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(paymentReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(paymentReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(paymentReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(paymentReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("amount", "label.common.amount", paymentReqDTO.getAmount());
		siteValidation.checkSpaceValueEntered("amount", "label.common.amount", paymentReqDTO.getAmount());
		siteValidation.checkNumericValueUserMsg("amount", "label.common.amount", paymentReqDTO.getAmount());
		
		siteValidation.checkMandatoryTxtbox("sendCountryCode", "label.common.sendCountryCode", paymentReqDTO.getSendCountryCode());
		siteValidation.checkSpaceValueEntered("sendCountryCode", "label.common.sendCountryCode", paymentReqDTO.getSendCountryCode());
		siteValidation.checkStringValue("sendCountryCode", "label.common.sendCountryCode", paymentReqDTO.getSendCountryCode());
		siteValidation.validateLength("sendCountryCode", "label.common.sendCountryCode", paymentReqDTO.getSendCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("recvCountryCode", "label.common.recvCountryCode", paymentReqDTO.getRecvCountryCode());
		siteValidation.checkSpaceValueEntered("recvCountryCode", "label.common.recvCountryCode", paymentReqDTO.getRecvCountryCode());
		siteValidation.checkStringValue("recvCountryCode", "label.common.recvCountryCode", paymentReqDTO.getRecvCountryCode());
		siteValidation.validateLength("recvCountryCode", "label.common.recvCountryCode", paymentReqDTO.getRecvCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("sendCountryCurrency", "label.common.sendCountryCurrency", paymentReqDTO.getSendCountryCurrency());
		siteValidation.checkSpaceValueEntered("sendCountryCurrency", "label.common.sendCountryCurrency", paymentReqDTO.getSendCountryCurrency());
		siteValidation.checkStringValue("sendCountryCurrency", "label.common.sendCountryCurrency", paymentReqDTO.getSendCountryCurrency());
		siteValidation.validateLength("sendCountryCurrency", "label.common.sendCountryCurrency", paymentReqDTO.getSendCountryCurrency(), 3 ,3);
				
		siteValidation.checkMandatoryTxtbox("recvCountryCurrency", "label.common.recvCountryCurrency", paymentReqDTO.getRecvCountryCurrency());
		siteValidation.checkSpaceValueEntered("recvCountryCurrency", "label.common.recvCountryCurrency", paymentReqDTO.getRecvCountryCurrency());
		siteValidation.checkStringValue("recvCountryCurrency", "label.common.recvCountryCurrency", paymentReqDTO.getRecvCountryCurrency());
		siteValidation.validateLength("recvCountryCurrency", "label.common.recvCountryCurrency", paymentReqDTO.getRecvCountryCurrency(), 3 ,3);
					
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(paymentReqDTO.getGroupId());                          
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, paymentReqDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+paymentReqDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		paymentResDTO.setRequestId(paymentReqDTO.getRequestId());
		paymentResDTO.setResponseType(paymentReqDTO.getRequestType());
		paymentResDTO.setGroupId(paymentReqDTO.getGroupId());
		paymentResDTO.setResponseId(paymentReqDTO.getRemitRequestId());
		
		ArrayList bankData = new ArrayList();
		ArrayList result = new ArrayList();
		ArrayList paymentOptionData = new ArrayList();
		
		bankData.add(paymentReqDTO.getGroupId());			//0
		bankData.add(paymentReqDTO.getSendCountryCode());	//1
		bankData.add(paymentReqDTO.getRecvCountryCode());	//2
		bankData.add(paymentReqDTO.getAmount());			//3
		bankData.add(paymentReqDTO.getSendCountryCurrency());	//4
		bankData.add(paymentReqDTO.getRecvCountryCurrency());	//5
		
		try
		{
			result  = accCntrl.getPaymentsOptions(bankData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getAbroadBankList ", "API_Account.java","AccountEP", t, Logger.CRITICAL, paymentReqDTO.getGroupId());
		}
		
		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> paymentOptMap = new HashMap<String, String>();
				
				if("IUS".equals(paymentReqDTO.getGroupId()) && temp[1].startsWith("NLI"))
					continue;
				
				paymentOptMap.put("sendModeCode", temp[0] == null ? "" : temp[0]);
				paymentOptMap.put("programCode", temp[1] == null ? "" : temp[1]);
				paymentOptMap.put("programName", temp[2] == null ? "" : temp[2]);
				
				paymentOptionData.add(paymentOptMap);				
			}
			
			paymentResDTO.setHasNext("0");
			paymentResDTO.setResponseData(paymentOptionData);
			paymentResDTO.setStatus("S");
			paymentResDTO.setMessage("Success");
		}
		else
		{
			paymentResDTO.setErrorCode("4003");
			paymentResDTO.setErrorMessage("No Records Found");
			paymentResDTO.setStatus("F");
		}
		return paymentResDTO;
	}
	public RemitAPIResponseDTO checkDuplicateSendAccount(CheckDuplicateRemitterRequestDTO checkDuplicateRemitterReqDTO) throws Throwable {
		
		RemitAPIResponseDTO checkDuplicateRemitterResDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		ArrayList<String> reqData = new ArrayList<String>();
		ArrayList<String> result = new ArrayList<String>();	
		
		//****************** Verify Data in requestHandlerDataObject ******************
				
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		
		siteValidationRespDTO.setRequestId(checkDuplicateRemitterReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(checkDuplicateRemitterReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(checkDuplicateRemitterReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(checkDuplicateRemitterReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", checkDuplicateRemitterReqDTO.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",checkDuplicateRemitterReqDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",checkDuplicateRemitterReqDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", checkDuplicateRemitterReqDTO.getBankName());
		siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", checkDuplicateRemitterReqDTO.getBankName());
		siteValidation.validateBankName("bankName", "label.common.bankName", checkDuplicateRemitterReqDTO.getBankName());
		
		siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", checkDuplicateRemitterReqDTO.getAccountNo());
		siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", checkDuplicateRemitterReqDTO.getAccountNo());
		siteValidation.validateNumericOrAlphaNumeric("accountNo", "label.common.accountNo",checkDuplicateRemitterReqDTO.getAccountNo(),5,30);

		if(null != checkDuplicateRemitterReqDTO.getNickName() && !"".equals(checkDuplicateRemitterReqDTO.getNickName()))
		{
			siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", checkDuplicateRemitterReqDTO.getNickName());
			siteValidation.validateNickName("nickName", "label.common.nickName", checkDuplicateRemitterReqDTO.getNickName());
			siteValidation.validateLength("nickName", "label.common.nickName", checkDuplicateRemitterReqDTO.getNickName(),2,30);
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(checkDuplicateRemitterReqDTO.getGroupId());                           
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, checkDuplicateRemitterReqDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+checkDuplicateRemitterReqDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		checkDuplicateRemitterResDTO.setRequestId(checkDuplicateRemitterReqDTO.getRequestId());
		checkDuplicateRemitterResDTO.setResponseType(checkDuplicateRemitterReqDTO.getRequestType());
		checkDuplicateRemitterResDTO.setGroupId(checkDuplicateRemitterReqDTO.getGroupId());
		checkDuplicateRemitterResDTO.setResponseId(checkDuplicateRemitterReqDTO.getRemitRequestId());
		
		reqData.add(checkDuplicateRemitterReqDTO.getGroupId());
		reqData.add(checkDuplicateRemitterReqDTO.getUserId());
		reqData.add(checkDuplicateRemitterReqDTO.getBankName());
		reqData.add(checkDuplicateRemitterReqDTO.getAccountNo());
		reqData.add(checkDuplicateRemitterReqDTO.getNickName());
		
		try
		{
			result  = accCntrl.checkDuplicateSenderAccount(reqData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in checkDuplicateSenderAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, checkDuplicateRemitterReqDTO.getGroupId());
		}
		
		if (result != null && result.size() > 0)
		{
			checkDuplicateRemitterResDTO.setErrorCode("4109");
			//checkDuplicateRemitterResDTO.setErrorMessage("Bank Details Already Added");
			checkDuplicateRemitterResDTO.setErrorMessage(EnvProperties.getMessage("message.cipaccountAddcount.AccountAlreadyExists",language));			
			checkDuplicateRemitterResDTO.setStatus("F");
		}
		else
		{
			checkDuplicateRemitterResDTO.setMessage("Chosen Bank Account is available");
			checkDuplicateRemitterResDTO.setStatus("S");
		}
				
		return checkDuplicateRemitterResDTO;
	}
	
	public RoutingNumberResponseDTO getRoutingNumberData(RoutingNumberRequestDTO routingNoReqDTO) throws Throwable {
		
		RoutingNumberResponseDTO routingNoResDTO = new RoutingNumberResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		ArrayList<Map<String,String>> achAccDtls = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(routingNoReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(routingNoReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(routingNoReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(routingNoReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", routingNoReqDTO.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", routingNoReqDTO.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", routingNoReqDTO.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", routingNoReqDTO.getCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("routingNumber", "routingNumber", routingNoReqDTO.getRoutingNumber());
		siteValidation.checkSpaceValueEntered("routingNumber", "routingNumber", routingNoReqDTO.getRoutingNumber());
		siteValidation.checkNumericValue("routingNumber", "routingNumber", routingNoReqDTO.getRoutingNumber());
		
		if("IUS".equals(routingNoReqDTO.getGroupId()))
		{
			siteValidation.validateLength("routingNumber", "routingNumber", routingNoReqDTO.getRoutingNumber(), 9, 9);
		}
		
		siteValidation.checkSpaceValueEntered("keyword", "label.common.keyword",routingNoReqDTO.getKeyword());
		siteValidation.validateLength("keyword", "label.common.keyword", routingNoReqDTO.getKeyword(), 1 ,30);
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(routingNoReqDTO.getGroupId());                   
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, routingNoReqDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+routingNoReqDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		routingNoResDTO.setRequestId(routingNoReqDTO.getRequestId());
		routingNoResDTO.setResponseType(routingNoReqDTO.getRequestType());
		routingNoResDTO.setGroupId(routingNoReqDTO.getGroupId());
		routingNoResDTO.setResponseId(routingNoReqDTO.getRemitRequestId());
		
		try
		{
			result  = accCntrl.getRoutingNumberData(routingNoReqDTO.getGroupId(), routingNoReqDTO.getCountryCode(), routingNoReqDTO.getRoutingNumber());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getRoutingNumberData ", "API_Account.java","AccountEP", t, Logger.CRITICAL, routingNoReqDTO.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			String [] temp	= (String [])result.get(0);
				
			routingNoResDTO.setBankName(temp[0] == null ? "" : temp[0]);
			routingNoResDTO.setBranchName(temp[1] == null ? "" : temp[1]);
			routingNoResDTO.setIsYodleeSupported(temp[2] == null ? "" : temp[2]);
			
			routingNoResDTO.setStatus("S");
			routingNoResDTO.setMessage("Valid Routing Number");
		}
		else
		{
			// add routing data in report for missing
			if("IUS".equals(routingNoReqDTO.getGroupId()))
			{
				int addResult = -1;
				ArrayList<String> routingData = new ArrayList<String>();	
				
				routingData.add(routingNoReqDTO.getGroupId());
				routingData.add(routingNoReqDTO.getCountryCode());
				routingData.add(routingNoReqDTO.getRoutingNumber());
				routingData.add(routingNoReqDTO.getUserId());
				
				try
				{
					addResult  = accCntrl.addRoutingMasterMissingData(routingData);
				}
				catch(Throwable t)
				{
					Logger.log("4003 Error in addRoutingMasterMissingData ", "API_Account.java","AccountEP", t, Logger.CRITICAL, routingNoReqDTO.getGroupId());
				}
			}
			routingNoResDTO.setErrorCode("4003");
			routingNoResDTO.setErrorMessage("Kindly check the routing number / This routing number is not supported at this moment ");
			routingNoResDTO.setStatus("F");
		}
		
		return routingNoResDTO;
	}
		
	public RemitAPIResponseDTO checkAchAccNickName(ACHAccountNickNameRequestDTO checkNickNameReqDto) throws Throwable {
		
		RemitAPIResponseDTO achAccNickNameRespDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		//****************** Verify Data in requestHandlerDataObject ******************
				
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		
		achAccNickNameRespDTO.setRequestId(checkNickNameReqDto.getRequestId());
		achAccNickNameRespDTO.setResponseType(checkNickNameReqDto.getRequestType());
		achAccNickNameRespDTO.setGroupId(checkNickNameReqDto.getGroupId());
		achAccNickNameRespDTO.setResponseId(checkNickNameReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", checkNickNameReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",checkNickNameReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",checkNickNameReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("nickName", "label.common.nickName", checkNickNameReqDto.getNickName());
		siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", checkNickNameReqDto.getNickName());
		siteValidation.validateNickName("nickName", "label.common.nickName", checkNickNameReqDto.getNickName());
		siteValidation.validateLength("nickName", "label.common.nickName", checkNickNameReqDto.getNickName(),2,30);
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(checkNickNameReqDto.getGroupId());                      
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, checkNickNameReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+checkNickNameReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		ArrayList<String> nickNameData 	 = new ArrayList<String>();
		ArrayList<String> resultNickName = new ArrayList<String>();	
		
		nickNameData.add(checkNickNameReqDto.getGroupId());
		nickNameData.add(checkNickNameReqDto.getUserId());
		nickNameData.add(checkNickNameReqDto.getNickName());
		nickNameData.add("");
		
		try
		{
			resultNickName  = accCntrl.checkAchAccNickname(nickNameData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in checkAchAccNickname ", "API_Account.java","AccountEP", t, Logger.CRITICAL, checkNickNameReqDto.getGroupId());
		}
		
		if (resultNickName != null && resultNickName.size() > 0)
		{
			//addSenderACHAccountAPIResDto.setErrorMessage("Nick Name Already Exists");
			achAccNickNameRespDTO.setMessage(EnvProperties.getMessage("message.achaccountAddcount.nickNameAlreadyExists",language));
			achAccNickNameRespDTO.setStatus("F");
		}
		else
		{
			achAccNickNameRespDTO.setMessage("Chosen Nick Name is available");
			achAccNickNameRespDTO.setStatus("S");
		}
		
		return achAccNickNameRespDTO;
	}
	
	public RemitAPIResponseDTO checkYodleeAccountStatus(YodleeAccountStatusRequestDTO yodleeAccStatusReqDto ) throws Throwable{
		
		YodleeAccountStatusResponseDTO respDTO = new YodleeAccountStatusResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(yodleeAccStatusReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(yodleeAccStatusReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(yodleeAccStatusReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(yodleeAccStatusReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", yodleeAccStatusReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", yodleeAccStatusReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", yodleeAccStatusReqDto.getUserId());			

		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", yodleeAccStatusReqDto.getAchAccId());
		siteValidation.checkSpaceValueEntered("achAccId", "achAccId", yodleeAccStatusReqDto.getAchAccId());
		siteValidation.checkNumberValue("achAccId", "achAccId", yodleeAccStatusReqDto.getAchAccId());
		siteValidation.validateLength("achAccId", "achAccId", yodleeAccStatusReqDto.getAchAccId(),1,10);
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(yodleeAccStatusReqDto.getGroupId());                               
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, yodleeAccStatusReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+yodleeAccStatusReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		respDTO.setRequestId(yodleeAccStatusReqDto.getRequestId());
		respDTO.setResponseType(yodleeAccStatusReqDto.getRequestType());
		respDTO.setGroupId(yodleeAccStatusReqDto.getGroupId());
		respDTO.setResponseId(yodleeAccStatusReqDto.getRemitRequestId());
		
		YodleeUtil yodUtil = new YodleeUtil();
		ArrayList yodResponse = new ArrayList();
		
		try
		{
			yodResponse  = yodUtil.verifyYodleeRes(yodleeAccStatusReqDto.getGroupId(), yodleeAccStatusReqDto.getUserId(), yodleeAccStatusReqDto.getAchAccId());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in verifyYodleeRes ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeAccStatusReqDto.getGroupId());
		}
		
		Logger.log("yodResponse: "+yodResponse, "API_Account.java","AccountEP", null, Logger.INFO, yodleeAccStatusReqDto.getGroupId());
		
		if(yodResponse != null && yodResponse.size() > 0)
		{
			String status = "F",statusDesc = "",recordStatus = "";
			
			String respMsg  = yodResponse.get(0) == null ? "" : (String)yodResponse.get(0);
			String respDesc = yodResponse.get(1) == null ? "" : (String)yodResponse.get(1);
			String errorMsg = yodResponse.get(2) == null ? "" : (String)yodResponse.get(2);
			
			Logger.log("respMsg: "+respMsg+"respDesc: "+respDesc+"errorMsg: "+errorMsg, "API_Account.java","AccountEP", null, Logger.INFO, yodleeAccStatusReqDto.getGroupId());
			
			if("SUCCESS".equals(respMsg))
			{
				ArrayList achAccInfo	= new ArrayList();
				int updateSatus = -1;
						
				try
				{
					achAccInfo.add(yodleeAccStatusReqDto.getGroupId());//0
					achAccInfo.add(yodleeAccStatusReqDto.getUserId());//1
					achAccInfo.add(yodleeAccStatusReqDto.getAchAccId());//2

					updateSatus = accCntrl.updateACHAccountStatus(achAccInfo);
				}
				catch(Throwable t)
				{
					Logger.log("Error updateACHAccountStatus userId : "+yodleeAccStatusReqDto.getUserId()+"-"+yodleeAccStatusReqDto.getAchAccId(), "Account.java", "AccountEP", t, Logger.CRITICAL,yodleeAccStatusReqDto.getGroupId());
				}
				
				if(updateSatus > 0)
				{
					status = "S";
					statusDesc = "Sender Account Verification Successful";
					recordStatus = "R";
					
					EventHandler eh = new EventHandler();
					eh.setGroupId(yodleeAccStatusReqDto.getGroupId());
					eh.setLoginId(yodleeAccStatusReqDto.getUserId());
					eh.setUserId(yodleeAccStatusReqDto.getUserId());
					eh.setSendAccountId(yodleeAccStatusReqDto.getAchAccId());
					eh.setEventName(Constants.YODLEE_ACC_ADD_MAIL);
					//eh.setSubject("ACH Account Added");
					eh.raiseEvent();
					
					//Send Registration SMS
					eh.setEventName(Constants.YODLEE_ACC_ADD_SMS);
					eh.raiseEvent();
				}
				else
				{
					status = "F";
					statusDesc = "Yodlee Success but Sender Account Verification update failed";
					recordStatus = "P";
				}
			}
			else 
			{
				//update processing mode to ACH				
				/*ArrayList updateData	= new ArrayList();
				int updateSatus = -1;
				
				updateData.add(yodleeAccStatusReqDto.getGroupId());//0
				updateData.add(yodleeAccStatusReqDto.getUserId());//1
				updateData.add(yodleeAccStatusReqDto.getAchAccId());//2
				updateData.add("ACH");//3
				
				try
				{
					updateSatus = accCntrl.updateACHStatus(updateData);
				}
				catch(Throwable t)
				{
					Logger.log("Error updateACHStatus userId : "+yodleeAccStatusReqDto.getUserId()+"-"+yodleeAccStatusReqDto.getAchAccId(), "Account.java", "AccountEP", t, Logger.CRITICAL,yodleeAccStatusReqDto.getGroupId());
				}
				
				status = "F";
				statusDesc = "Sender Account Verification failed and moved to sub dollar verification";
				recordStatus = "S";*/
				
				YodleeIntegrationsController yodIntgCntrl = new YodleeIntegrationsController();
				int attemptCount = 1;
				
				try
				{
					attemptCount = yodIntgCntrl.getTxnYodleeAttemptCount(yodleeAccStatusReqDto.getGroupId(), yodleeAccStatusReqDto.getUserId(), yodleeAccStatusReqDto.getAchAccId());
				}
				catch(Throwable t)
				{
					Logger.log("4003 Error in calling response getTxnYodleeAttemptCount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeAccStatusReqDto.getGroupId());
				}				
				
				if(attemptCount >= 3)
				{
					//update account status to invalid		
					ArrayList updateData	= new ArrayList();
					int updateSatus = -1;
					
					updateData.add(yodleeAccStatusReqDto.getGroupId());//0
					updateData.add(yodleeAccStatusReqDto.getUserId());//1
					updateData.add(yodleeAccStatusReqDto.getAchAccId());//2
					
					try
					{
						updateSatus = accCntrl.updateInvalidACHAccount(updateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error updateInvalidACHAccount userId : "+yodleeAccStatusReqDto.getUserId()+"-"+yodleeAccStatusReqDto.getAchAccId(), "Account.java", "AccountEP", t, Logger.CRITICAL,yodleeAccStatusReqDto.getGroupId());
					}
					
					status = "F";
					statusDesc = "Sender Account Verification failed and account moved to invalid";
					recordStatus = "I";
				}
				else
				{
					status = "F";
					statusDesc = "Sender Account Verification failed and attempt count is " + attemptCount;
					recordStatus = "P";
				}
			}
			
			respDTO.setStatus(status);
			respDTO.setMessage(statusDesc);
			respDTO.setErrorMessage(errorMsg);
			respDTO.setRecordStatus(recordStatus);
		}
		else
		{
			respDTO.setErrorCode("4003");
			respDTO.setErrorMessage("Sender Account Verification failed");
			respDTO.setStatus("F");
		}
		
		return respDTO;
	}
	
	public UserDataListResponseDTO getRoutingNumberFromBankName(BankNameRequestDTO bankNameReqDTO) throws Throwable {
		
		UserDataListResponseDTO bankListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
	
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<Map<String,String>> bankList = new ArrayList<>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		
		siteValidationRespDTO.setRequestId(bankNameReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(bankNameReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(bankNameReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(bankNameReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", bankNameReqDTO.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", bankNameReqDTO.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", bankNameReqDTO.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", bankNameReqDTO.getCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", bankNameReqDTO.getBankName());
		siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", bankNameReqDTO.getBankName());
		siteValidation.validateBankName("bankName", "label.common.bankName", bankNameReqDTO.getBankName());
		siteValidation.validateLength("bankName", "label.common.bankName", bankNameReqDTO.getBankName(),1,100);
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(bankNameReqDTO.getGroupId());                           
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, bankNameReqDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+bankNameReqDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		bankListRespDTO.setRequestId(bankNameReqDTO.getRequestId());
		bankListRespDTO.setResponseType(bankNameReqDTO.getRequestType());
		bankListRespDTO.setGroupId(bankNameReqDTO.getGroupId());
		bankListRespDTO.setResponseId(bankNameReqDTO.getRemitRequestId());
		
		try
		{
			result  = accCntrl.getRoutingNoFromBankName(bankNameReqDTO.getGroupId(), bankNameReqDTO.getCountryCode(), bankNameReqDTO.getBankName(),bankNameReqDTO.getKeyword() == null ? "" : bankNameReqDTO.getKeyword());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getRoutingNoFromBankName ", "API_Account.java","AccountEP", t, Logger.CRITICAL, bankNameReqDTO.getGroupId());
		}
		
		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> bankListMap = new HashMap<String, String>();
				
				bankListMap.put("bankName", temp[1] == null ? "" : temp[1]);
				bankListMap.put("branchName", temp[2] == null ? "" : temp[2]);
				bankListMap.put("routingNumber", temp[0] == null ? "" : temp[0]);
				
				bankList.add(bankListMap);				
			}
			
			bankListRespDTO.setHasNext("0");
			bankListRespDTO.setResponseData(bankList);
			bankListRespDTO.setStatus("S");
			bankListRespDTO.setMessage("Success");
		}
		else
		{
			bankListRespDTO.setErrorCode("4003");
			bankListRespDTO.setErrorMessage("No Records Found");
			bankListRespDTO.setStatus("F");
		}
		
		return bankListRespDTO;
	}
	
	public UserDataListResponseDTO getBankNameList(BankNameRequestDTO bankNameReqDTO) throws SiteValidationException 
	{
		UserDataListResponseDTO bankListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		com.api.remitGuru.web.controller.BankController bankCntrl = new com.api.remitGuru.web.controller.BankController();
		ArrayList<Map<String,String>> bankList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		
		siteValidationRespDTO.setRequestId(bankNameReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(bankNameReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(bankNameReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(bankNameReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", bankNameReqDTO.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", bankNameReqDTO.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", bankNameReqDTO.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", bankNameReqDTO.getCountryCode(), 2 ,2);
		
		if(null != bankNameReqDTO.getBankName() && !("").equals(bankNameReqDTO.getBankName()))
		{
			siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", bankNameReqDTO.getBankName());
			siteValidation.validateBankName("bankName", "label.common.bankName", bankNameReqDTO.getBankName());
			siteValidation.validateLength("bankName", "label.common.bankName", bankNameReqDTO.getBankName(),1,100);
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(bankNameReqDTO.getGroupId());            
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, bankNameReqDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+bankNameReqDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		bankListRespDTO.setRequestId(bankNameReqDTO.getRequestId());
		bankListRespDTO.setResponseType(bankNameReqDTO.getRequestType());
		bankListRespDTO.setGroupId(bankNameReqDTO.getGroupId());
		bankListRespDTO.setResponseId(bankNameReqDTO.getRemitRequestId());
		
		ArrayList bankData = new ArrayList();
		
		bankData.add(bankNameReqDTO.getGroupId() == null ? "" : bankNameReqDTO.getGroupId());
		bankData.add(bankNameReqDTO.getCountryCode() == null ? "" : bankNameReqDTO.getCountryCode());
		bankData.add(bankNameReqDTO.getBankName() == null ? "" : bankNameReqDTO.getBankName());
		
		try
		{
			if("FDB".equals(bankNameReqDTO.getGroupId()))
				result  = bankCntrl.getCorrespondenceBankName(bankNameReqDTO.getGroupId());
			else	
				result  = accCntrl.getBankList(bankData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getBankList ", "API_Account.java","AccountEP", t, Logger.CRITICAL, bankNameReqDTO.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> bankListMap = new HashMap<String, String>();
				
				if("FDB".equals(bankNameReqDTO.getGroupId()))
				{
					bankListMap.put("bankId", temp[0] == null ? "" : temp[0]);
					bankListMap.put("bankName", temp[1] == null ? "" : temp[1]);
				}
				else
					bankListMap.put("bankName", temp[0] == null ? "" : temp[0]);
				
				bankList.add(bankListMap);				
			}
			
			bankListRespDTO.setHasNext("0");
			bankListRespDTO.setResponseData(bankList);
			bankListRespDTO.setStatus("S");
			bankListRespDTO.setMessage("Success");
		}
		else
		{
			bankListRespDTO.setErrorCode("4003");
			bankListRespDTO.setErrorMessage("No Records Found");
			bankListRespDTO.setStatus("F");
		}
		
		return bankListRespDTO;
	}
	
	public RemitAPIResponseDTO checkDuplicateACHAccount(CheckDuplicateRemitterRequestDTO checkDuplicateRemitterReqDTO) throws Throwable {
		
		RemitAPIResponseDTO checkDuplicateRemitterResDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		//****************** Verify Data in requestHandlerDataObject ******************
				
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		
		siteValidationRespDTO.setRequestId(checkDuplicateRemitterReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(checkDuplicateRemitterReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(checkDuplicateRemitterReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(checkDuplicateRemitterReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", checkDuplicateRemitterReqDTO.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",checkDuplicateRemitterReqDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",checkDuplicateRemitterReqDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", checkDuplicateRemitterReqDTO.getBankName());
		siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", checkDuplicateRemitterReqDTO.getBankName());
		siteValidation.validateBankName("bankName", "label.common.bankName", checkDuplicateRemitterReqDTO.getBankName());
		
		siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", checkDuplicateRemitterReqDTO.getAccountNo());
		siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", checkDuplicateRemitterReqDTO.getAccountNo());
		siteValidation.checkNumericValue("accountNo", "label.common.accountNo", checkDuplicateRemitterReqDTO.getAccountNo());
		
		if(null != checkDuplicateRemitterReqDTO.getNickName() && !"".equals(checkDuplicateRemitterReqDTO.getNickName()))
		{
			siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", checkDuplicateRemitterReqDTO.getNickName());
			siteValidation.validateNickName("nickName", "label.common.nickName", checkDuplicateRemitterReqDTO.getNickName());
			siteValidation.validateLength("nickName", "label.common.nickName", checkDuplicateRemitterReqDTO.getNickName(),2,30);
		}
		
		siteValidation.checkMandatoryTxtbox("routingNumber", "label.common.routingNumber", checkDuplicateRemitterReqDTO.getRoutingNumber());
		siteValidation.checkSpaceValueEntered("routingNumber", "label.common.routingNumber", checkDuplicateRemitterReqDTO.getRoutingNumber());
		siteValidation.checkNumericValue("routingNumber", "label.common.routingNumber", checkDuplicateRemitterReqDTO.getRoutingNumber());
		siteValidation.validateLength("routingNumber", "label.common.routingNumber", checkDuplicateRemitterReqDTO.getRoutingNumber(),9,9);
		
		if(!"".equals(checkDuplicateRemitterReqDTO.getProcessType())) {
			siteValidation.checkMandatoryTxtbox("processType", "label.common.processType", checkDuplicateRemitterReqDTO.getProcessType());
			siteValidation.checkSpaceValueEntered("processType", "label.common.processType", checkDuplicateRemitterReqDTO.getProcessType());
			siteValidation.checkStringValue("processType", "label.common.processType", checkDuplicateRemitterReqDTO.getProcessType());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(checkDuplicateRemitterReqDTO.getGroupId());              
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, checkDuplicateRemitterReqDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+checkDuplicateRemitterReqDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		checkDuplicateRemitterResDTO.setRequestId(checkDuplicateRemitterReqDTO.getRequestId());
		checkDuplicateRemitterResDTO.setResponseType(checkDuplicateRemitterReqDTO.getRequestType());
		checkDuplicateRemitterResDTO.setGroupId(checkDuplicateRemitterReqDTO.getGroupId());
		checkDuplicateRemitterResDTO.setResponseId(checkDuplicateRemitterReqDTO.getRemitRequestId());
		
		int result = 0;
		
		try
		{
			result  = accCntrl.accountExists(checkDuplicateRemitterReqDTO.getGroupId(),checkDuplicateRemitterReqDTO.getRoutingNumber(),checkDuplicateRemitterReqDTO.getAccountNo(),checkDuplicateRemitterReqDTO.getProcessType(),checkDuplicateRemitterReqDTO.getUserId());
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in accountExists ", "API_Account.java","AccountEP", t, Logger.CRITICAL, checkDuplicateRemitterReqDTO.getGroupId());
		}
		
		if(result == -9)
		{
			checkDuplicateRemitterResDTO.setErrorCode("4109");
			//checkDuplicateRemitterResDTO.setErrorMessage("Bank Details Already Added");
			checkDuplicateRemitterResDTO.setErrorMessage(EnvProperties.getMessage("message.achaccountAddcount.AccountAlreadyExists",language));			
			checkDuplicateRemitterResDTO.setStatus("F");
		}
		else
		{
			checkDuplicateRemitterResDTO.setMessage("Chosen Bank Account is available");
			checkDuplicateRemitterResDTO.setStatus("S");
		}
				
		return checkDuplicateRemitterResDTO;
	}

	public RIBBankExistResponseDTO checkRibBankExists(RemitAPIRequestDTO requestDto) throws Throwable{
		
		RIBBankExistResponseDTO responseDTO = new RIBBankExistResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		RGUserController usrCntrl = new RGUserController();
		
		//****************** Verify Data in requestHandlerDataObject ******************
				
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		
		responseDTO.setRequestId(requestDto.getRequestId());
		responseDTO.setResponseType(requestDto.getRequestType());
		responseDTO.setGroupId(requestDto.getGroupId());
		responseDTO.setResponseId(requestDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",requestDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",requestDto.getUserId());
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		ArrayList<String> reqData 	 = new ArrayList<String>();
		ArrayList<String> resultNickName = new ArrayList<String>();	
		
		reqData.add(requestDto.getGroupId());
		reqData.add(requestDto.getUserId());
		reqData.add("SB");
		
		try
		{
			resultNickName  = accCntrl.checkSameBankExist(reqData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in checkSameBankExist ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		if (resultNickName != null && resultNickName.size() > 0)
		{
			responseDTO.setIsBankExist("Y");
			responseDTO.setMessage("RIB Bank Data is available");
			responseDTO.setStatus("S");
		}
		else
		{
			responseDTO.setIsBankExist("N");
			responseDTO.setErrorCode("4003");
			responseDTO.setErrorMessage("No Records Found");
			responseDTO.setStatus("F");
		}
		
		// ****************** Consent Status Check ******************
	    try 
	    {
            ArrayList<String> consentData = new ArrayList<>();
            consentData.add(requestDto.getGroupId());
            consentData.add(requestDto.getUserId());

            String consent = usrCntrl.getConsentStatus(consentData);
            
            if(consent != null && !consent.isEmpty())
            {
            	responseDTO.setIsUserConsentSubmitted("Y");
            }
            else
            {
            	responseDTO.setIsUserConsentSubmitted("N");
            }
	            
	    } 
	    catch (Throwable t) 
	    {
	        Logger.log("4003 Error in getConsentStatus ", "API_Account.java", "AccountEP", t, Logger.CRITICAL,requestDto.getGroupId());
	    }

	    return responseDTO;
	}
	
	public RemitAPIResponseDTO addPlaidAccountResponse(PlaidAccountRequestDTO remitAPIRequestDTO) throws Throwable {
		
		RemitAPIResponseDTO checkDuplicateRemitterResDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		//****************** Verify Data in requestHandlerDataObject ******************
				
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		
		siteValidationRespDTO.setRequestId(remitAPIRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIRequestDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIRequestDTO.getGroupId());              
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, remitAPIRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+remitAPIRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		checkDuplicateRemitterResDTO.setRequestId(remitAPIRequestDTO.getRequestId());
		checkDuplicateRemitterResDTO.setResponseType(remitAPIRequestDTO.getRequestType());
		checkDuplicateRemitterResDTO.setGroupId(remitAPIRequestDTO.getGroupId());
		checkDuplicateRemitterResDTO.setResponseId(remitAPIRequestDTO.getRemitRequestId());
		
		int result = 0;
		
		try
		{
			result  = accCntrl.addPlaidAccountResponse(remitAPIRequestDTO.getGroupId(),remitAPIRequestDTO.getUserId(),remitAPIRequestDTO.getLoginId(),remitAPIRequestDTO.getPlaidResponse());
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in accountExists ", "API_Account.java","AccountEP", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
		}
		
		if(result == -1)
		{
			checkDuplicateRemitterResDTO.setErrorCode("4109");
			//checkDuplicateRemitterResDTO.setErrorMessage("Bank Details Already Added");
			checkDuplicateRemitterResDTO.setErrorMessage("Plaid Response Save Fail");			
			checkDuplicateRemitterResDTO.setStatus("F");
		}
		else
		{
			checkDuplicateRemitterResDTO.setMessage("Plaid Response Save Success");
			checkDuplicateRemitterResDTO.setStatus("S");
		}
				
		return checkDuplicateRemitterResDTO;
	}
	
	public RemitAPIResponseDTO modifyAccFavourite(FaviorateAccRequestDTO favouriteReqDto) throws SiteValidationException {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		remitAPIRespDTO.setRequestId(favouriteReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(favouriteReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(favouriteReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(favouriteReqDto.getRemitRequestId());		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(favouriteReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(favouriteReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(favouriteReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(favouriteReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", favouriteReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId", favouriteReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("favouriteFlag", "favouriteFlag", favouriteReqDto.getFavouriteFlag());
		siteValidation.checkSpaceValueEntered("favouriteFlag", "favouriteFlag", favouriteReqDto.getFavouriteFlag());
		siteValidation.checkNumericValue("favouriteFlag", "favouriteFlag", favouriteReqDto.getFavouriteFlag());
		
		siteValidation.checkMandatoryTxtbox("sendAccId", "sendAccId", favouriteReqDto.getSendAccId());
		siteValidation.checkSpaceValueEntered("sendAccId", "sendAccId", favouriteReqDto.getSendAccId());
		

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(favouriteReqDto.getGroupId()); 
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING,favouriteReqDto.getGroupId().toUpperCase());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+favouriteReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		ArrayList<String> accData = new ArrayList<String>();
		
		int result = -1;
		
		AccountController accCntrl = new AccountController();
		accData.add(favouriteReqDto.getGroupId()); //0
		accData.add(favouriteReqDto.getUserId()); //1
		accData.add(favouriteReqDto.getSendAccId()); //2
		accData.add(favouriteReqDto.getFavouriteFlag()); //3
		
		try
		{
			result  = accCntrl.modifyAccFavourite(accData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in modifyFavourite", "Account.java","Account", t, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());
		}
		
		Logger.log("Update result :"+result+":", "Account.java","Account", null, Logger.INFO,favouriteReqDto.getGroupId().toUpperCase());
		
		
		int recvUpdateResult = -1;
		
		try
		{
			recvUpdateResult  = modifyRecvDetailsForSingleAccount(accData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in modifyRecvDetailsForSingleAccount", "Account.java","Account", t, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());
		}
		
		Logger.log("Update recvUpdateResult :"+recvUpdateResult+":", "Account.java","Account", null, Logger.INFO,favouriteReqDto.getGroupId().toUpperCase());
		
		if(result == -1)
		{
			remitAPIRespDTO.setErrorCode("4005");
			remitAPIRespDTO.setErrorMessage("Record Modification Failed");
			remitAPIRespDTO.setStatus("F");
		}
		else
		{
			remitAPIRespDTO.setMessage("Success");
			remitAPIRespDTO.setStatus("S");
		}
		
		return remitAPIRespDTO;
	}

	private int modifyRecvDetailsForSingleAccount(ArrayList accData) {
		
		int recvUpdateResult = -1;
		
		int roleId = 0;
		//get userDetails
		
		RGUserController usrCntrl = new RGUserController();
		ArrayList userData1 = new ArrayList<>();
		try
		{
			userData1 = usrCntrl.getUserDetailsFromUserId((String)accData.get(0), (String)accData.get(1));
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getUserDetailsFromUserId()  ", "API_Receiver.java","ReceiverEP", t, Logger.CRITICAL,(String)accData.get(0));
		}	
				
		if(userData1 != null && userData1.size() > 0)
		{
			String[] senderData = (String[])userData1.get(0);
			
			roleId = Integer.parseInt(senderData[2] == null ? "2" : senderData[2]);
		}
		
		AccountController accCntrl = new AccountController();
		
		if(roleId == 3)
		{
			ArrayList senderAccount = new ArrayList();
			try
			{
				senderAccount  = accCntrl.getSenderAccountList((String)accData.get(0), (String)accData.get(1), "");
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in getSenderAccountList ", "API_Account.java","AccountEP", t, Logger.CRITICAL, (String)accData.get(0));
			}
			
			if(senderAccount.size() == 1)
			{
				ArrayList senderData = new ArrayList();
				try
				{
					senderData  = accCntrl.getSenderAccountData((String)accData.get(0), (String)accData.get(1), (String)accData.get(2));
				}
				catch(Throwable t)
				{	
					Logger.log("4003 Error in getSenderAccountData ", "API_Account.java","AccountEP", t, Logger.CRITICAL, (String)accData.get(0));
				}

				if(senderData != null && senderData.size() > 0)
				{
					String [] temp	= (String [])senderData.get(0);
					
					ReceiverController receiverCntrl = new ReceiverController();
					
					receiverCntrl.receiverDataObj.setGroupId(temp[1] == null ? "" : temp[1].trim());//	groupId	
					receiverCntrl.receiverDataObj.setUserId(temp[2] == null ? "" : temp[2].trim());	 //	userId  
					receiverCntrl.receiverDataObj.setNickName(temp[8] == null ? "" : temp[8].trim());		 //	nickName
					receiverCntrl.receiverDataObj.setRoleIdRecv("3");				 //	roleIdRecv	
					receiverCntrl.receiverDataObj.setRoleType("RECV");	
					
					String accNo = temp[11] == null ? "" : temp[11].trim();
					String encAccNo = "";
					
					if(!"".equals(accNo))
					{
						try
						{
							EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
							encAccNo = encDec.encryptString(accNo.trim());
						}
						catch(Throwable t)
						{
							encAccNo = accNo;
							Logger.log("Error while encrypting data ", "API_ReceiverAPI_Receiver.java", "API_ReceiverAction", t, Logger.CRITICAL,(String)accData.get(0));
						}
					}
					//receiverCntrl.receiverDataObj.setaccountNo(accountNo.trim());   //	accountNo
					receiverCntrl.receiverDataObj.setAccNumber(encAccNo.trim());   //	accountNo

					receiverCntrl.receiverDataObj.setAccType(temp[12] == null ?  "" : temp[12].trim());	    //	accType
					receiverCntrl.receiverDataObj.setMicr(temp[21] == null ? "" : temp[21].trim());		    //	micr
					receiverCntrl.receiverDataObj.setBankName(temp[10] == null ? "" : temp[10].trim());	    //	bankName
					receiverCntrl.receiverDataObj.setBankBranch(temp[24] == null ? "" : temp[24].trim()); //	bankBranch
					receiverCntrl.receiverDataObj.setBankCity(temp[25] == null ? "" : temp[25].trim());	    //	bankCity
					receiverCntrl.receiverDataObj.setBankState(temp[26] == null ? "" : temp[26].trim());   //	bankState
					receiverCntrl.receiverDataObj.setIsPartnerBank(temp[29] == null ? "" : temp[29].trim());		    //	isPartnerBank
					receiverCntrl.receiverDataObj.setRoleIdSender("2"); //user_info.getRoleId());  //	roleIdSender
					receiverCntrl.receiverDataObj.setGroupIdRecv(temp[1] == null ? "" : temp[1].trim());  //	groupIdRecv	
					receiverCntrl.receiverDataObj.setLoginIdRecv(temp[8] == null ? "" : temp[8].trim());         //	loginIdRecv
					receiverCntrl.receiverDataObj.setCurrencyCode(temp[5] == null ?  "" : temp[5]);
					receiverCntrl.receiverDataObj.setCountryCode(temp[4] == null ?  "" : temp[4]);
					receiverCntrl.receiverDataObj.setRecvCountryCode(temp[4] == null ?  "" : temp[4]);//	recvCountryCode
					receiverCntrl.receiverDataObj.setRelationshipValue("SELF");//	recvCountryCode
					receiverCntrl.receiverDataObj.setFavouriteFlag("1");
					
					try
					{
						recvUpdateResult = receiverCntrl.modifyReceiverAccountDetails(); 
					}
					catch(Throwable t)
					{
						Logger.log("API_ReceiverAction : \n result "+recvUpdateResult, "API_Receiver", "API_Receiver", t, Logger.CRITICAL,(String)accData.get(0));
					}
				}
				
			}
		}
		
		return recvUpdateResult;
	}

	public VirtualAccountResponseDTO createVirtualAccount(VirtualAccountRequestDTO addSenderAccountAPIReqDto) throws Throwable {
		
		VirtualAccountResponseDTO remitAPIRespDTO = new VirtualAccountResponseDTO();
		
		remitAPIRespDTO.setRequestId(addSenderAccountAPIReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(addSenderAccountAPIReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(addSenderAccountAPIReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(addSenderAccountAPIReqDto.getRemitRequestId());		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(addSenderAccountAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(addSenderAccountAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(addSenderAccountAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(addSenderAccountAPIReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", addSenderAccountAPIReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId", addSenderAccountAPIReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("countryCode", "countryCode", addSenderAccountAPIReqDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "countryCode", addSenderAccountAPIReqDto.getCountryCode());
		
		siteValidation.checkMandatoryTxtbox("currencyCode", "currencyCode", addSenderAccountAPIReqDto.getCurrencyCode());
		siteValidation.checkSpaceValueEntered("currencyCode", "currencyCode", addSenderAccountAPIReqDto.getCurrencyCode());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(addSenderAccountAPIReqDto.getGroupId()); 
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING,addSenderAccountAPIReqDto.getGroupId().toUpperCase());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+addSenderAccountAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		//call integration to create account details

		remitAPIRespDTO.setBankName("Bank of America"); //JP Morgan Chase Bank
		remitAPIRespDTO.setBankBranch("Bank of America branch");
		remitAPIRespDTO.setBranchCode("BOA"+new RGUtil().generateOtp(6));
		
		if("GBP".equals(addSenderAccountAPIReqDto.getCurrencyCode()))
		{
			remitAPIRespDTO.setBankName("Bank of America"); //Barclays Bank");
			remitAPIRespDTO.setBankBranch("202686");
			remitAPIRespDTO.setBranchCode("202686");
		}
		else if("EUR".equals(addSenderAccountAPIReqDto.getCurrencyCode()))
		{
			remitAPIRespDTO.setBankName("Deutsche Bank");
			remitAPIRespDTO.setBankBranch("231048");
			remitAPIRespDTO.setBranchCode("231048");
		}
		else if("USD".equals(addSenderAccountAPIReqDto.getCurrencyCode()))
		{
			remitAPIRespDTO.setBankName("Bank of America");//Wells Fargo");
			remitAPIRespDTO.setBankBranch("121000248");
			remitAPIRespDTO.setBranchCode("121000248");
		}
		else if("CAD".equals(addSenderAccountAPIReqDto.getCurrencyCode()))
		{
			remitAPIRespDTO.setBankName("Royal Bank of Canada");
			remitAPIRespDTO.setBankBranch("021000021");
			remitAPIRespDTO.setBranchCode("021000021");
		}
		else if("SGD".equals(addSenderAccountAPIReqDto.getCurrencyCode()))
		{
			remitAPIRespDTO.setBankName("DBS");
			remitAPIRespDTO.setBankBranch("7171");
			remitAPIRespDTO.setBranchCode("7171");
		}
		else if("HKD".equals(addSenderAccountAPIReqDto.getCurrencyCode()))
		{
			remitAPIRespDTO.setBankName("Bank of America");
			remitAPIRespDTO.setBankBranch("390390390");
			remitAPIRespDTO.setBranchCode("390390390");
		}
		
		
		remitAPIRespDTO.setAccountNo(""+new RGUtil().generateOtp(10));
		remitAPIRespDTO.setAccType("S");
		
		ArrayList accData = new ArrayList();
		
		accData.add(addSenderAccountAPIReqDto.getGroupId());
		accData.add(addSenderAccountAPIReqDto.getUserId());
		accData.add(addSenderAccountAPIReqDto.getCountryCode());
		accData.add(addSenderAccountAPIReqDto.getCurrencyCode());
		accData.add(remitAPIRespDTO.getBankName());
		accData.add(remitAPIRespDTO.getBankBranch());
		accData.add(remitAPIRespDTO.getBranchCode());
		accData.add(remitAPIRespDTO.getAccountNo());
		accData.add(remitAPIRespDTO.getAccType());
		accData.add("");
		accData.add("");
		
		AccountController accCntrl  = new AccountController();
		int addResult = -1;
		try
		{
			addResult  = accCntrl.generateVirtualAccount(accData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in generateVirtualAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}

		if(addResult > 0)
		{			
			remitAPIRespDTO.setMessage("Account created Successfully");
			remitAPIRespDTO.setStatus("S");
		}
		else
		{
			remitAPIRespDTO.setErrorCode("4004");
			remitAPIRespDTO.setErrorMessage(EnvProperties.getMessage("message.recordAdd.Fail_"+addSenderAccountAPIReqDto.getGroupId(), language));
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}
	
	public UserDataListResponseDTO getVirtualAccountsList(RemitAPIRequestDTO requestDTO) throws SiteValidationException 
	{
		UserDataListResponseDTO bankListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		ArrayList<Map<String,String>> bankList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		
		siteValidationRespDTO.setRequestId(requestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(requestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(requestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(requestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", requestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId", requestDTO.getUserId());
		
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDTO.getGroupId());            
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, requestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		bankListRespDTO.setRequestId(requestDTO.getRequestId());
		bankListRespDTO.setResponseType(requestDTO.getRequestType());
		bankListRespDTO.setGroupId(requestDTO.getGroupId());
		bankListRespDTO.setResponseId(requestDTO.getRemitRequestId());
		
		ArrayList bankData = new ArrayList();
		
		bankData.add(requestDTO.getGroupId() == null ? "" : requestDTO.getGroupId());
		bankData.add(requestDTO.getUserId() == null ? "" : requestDTO.getUserId());
		
		try
		{
			result  = accCntrl.getVirtualAccountListBalance(bankData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getVirtualAccountListBalance ", "API_Account.java","Account", t, Logger.CRITICAL, requestDTO.getGroupId());
		}

		if(result != null && result.size() > 0)
		{
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> bankListMap = new HashMap<String, String>();
				
				bankListMap.put("countryCode", temp[0] == null ? "" : temp[0]);
				bankListMap.put("currencyCode", temp[1] == null ? "" : temp[1]);
				bankListMap.put("bankName", temp[4] == null ? "" : temp[4]);
				bankListMap.put("bankBranch", temp[2] == null ? "" : temp[2]);
				bankListMap.put("branchCode", temp[3] == null ? "" : temp[3]);
				bankListMap.put("accountNo", temp[5] == null ? "" : temp[5]);
				bankListMap.put("accountType", temp[6] == null ? "" : temp[6]);
				bankListMap.put("fieldValue1", temp[7] == null ? "" : temp[7]);
				bankListMap.put("fieldValue2", temp[8] == null ? "" : temp[8]);
				bankListMap.put("isActive", temp[9] == null ? "" : temp[9]);
				bankListMap.put("vaId", temp[10] == null ? "" : temp[10]);
				
				String accNo = temp[5] == null ? "" : temp[5];
				
				if(accNo.length() > 4)
					bankListMap.put("maskedAccountNo", "********" + accNo.substring(accNo.length()-4, accNo.length()));
				else
					bankListMap.put("maskedAccountNo", "********" + accNo);
				
				double credit = Double.parseDouble(temp[11]== null ? "0" : temp[11]);
				double inProcess = Double.parseDouble(temp[12]== null ? "0" : temp[12]);
				double debit = Double.parseDouble(temp[13]== null ? "0" : temp[13]);
				
				bankListMap.put("balance", ""+(credit-debit-inProcess));
				bankListMap.put("inProcess", ""+inProcess);
				bankListMap.put("credit", ""+credit);
				bankListMap.put("debit", ""+debit);
				
				bankList.add(bankListMap);				
			}
			
			bankListRespDTO.setHasNext("0");
			bankListRespDTO.setResponseData(bankList);
			bankListRespDTO.setStatus("S");
			bankListRespDTO.setMessage("Success");
		}
		else
		{
			bankListRespDTO.setErrorCode("4003");
			bankListRespDTO.setErrorMessage("No Records Found");
			bankListRespDTO.setStatus("F");
		}
		
		return bankListRespDTO;
	}
	
	public UserDataListResponseDTO getVirtualAccountsPassbook(VirtualPaabookRequestDTO requestDTO) throws SiteValidationException 
	{
		UserDataListResponseDTO bankListRespDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		ArrayList<Map<String,String>> bankList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		
		siteValidationRespDTO.setRequestId(requestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(requestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(requestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(requestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", requestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId", requestDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("vaId", "vaId", requestDTO.getVaId());
		siteValidation.checkSpaceValueEntered("vaId", "vaId", requestDTO.getVaId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDTO.getGroupId());            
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, requestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		bankListRespDTO.setRequestId(requestDTO.getRequestId());
		bankListRespDTO.setResponseType(requestDTO.getRequestType());
		bankListRespDTO.setGroupId(requestDTO.getGroupId());
		bankListRespDTO.setResponseId(requestDTO.getRemitRequestId());
		
		ArrayList bankData = new ArrayList();
		
		bankData.add(requestDTO.getGroupId() == null ? "" : requestDTO.getGroupId());
		bankData.add(requestDTO.getUserId() == null ? "" : requestDTO.getUserId());
		bankData.add(requestDTO.getVaId() == null ? "" : requestDTO.getVaId());
		
		try
		{
			result  = accCntrl.getVirtualAccountsPassbook(bankData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getVirtualAccountsPassbook ", "API_Account.java","Account", t, Logger.CRITICAL, requestDTO.getGroupId());
		}

		if(result != null && result.size() > 0)
		{
			
			for(int i=0;i<result.size();i++)
			{
				String [] temp	= (String [])result.get(i);					
					
				Map<String, String> bankListMap = new HashMap<String, String>();
				
				bankListMap.put("countryCode", temp[0] == null ? "" : temp[0]);
				bankListMap.put("currencyCode", temp[1] == null ? "" : temp[1]);
				bankListMap.put("bankName", temp[6] == null ? "" : temp[6]);
				bankListMap.put("accountNo", temp[7] == null ? "" : temp[7]);
				bankListMap.put("amount", temp[3] == null ? "" : temp[3]);
				bankListMap.put("remarks", temp[5] == null ? "" : temp[5]);
				bankListMap.put("status", temp[8] == null ? "" : temp[8]);
				bankListMap.put("transType", temp[10] == null ? "" : temp[10]);
				bankListMap.put("pbId", temp[9] == null ? "" : temp[9]);
				bankListMap.put("refNo", temp[11] == null ? "" : temp[11]);
				bankListMap.put("createdDate", temp[12] == null ? "" : temp[12]);
				
				bankList.add(bankListMap);				
			}
			
			bankListRespDTO.setHasNext("0");
			bankListRespDTO.setResponseData(bankList);
			bankListRespDTO.setStatus("S");
			bankListRespDTO.setMessage("Success");
		}
		else
		{
			bankListRespDTO.setErrorCode("4003");
			bankListRespDTO.setErrorMessage("No Records Found");
			bankListRespDTO.setStatus("F");
		}
		
		return bankListRespDTO;
	}
	
	
	public RemitAPIResponseDTO modifyVirtualAccountPassbookStatus(VirtualPaabookRequestDTO favouriteReqDto) throws SiteValidationException {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		remitAPIRespDTO.setRequestId(favouriteReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(favouriteReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(favouriteReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(favouriteReqDto.getRemitRequestId());		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(favouriteReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(favouriteReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(favouriteReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(favouriteReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", favouriteReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId", favouriteReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("pbId", "pbId", favouriteReqDto.getPbId());
		siteValidation.checkSpaceValueEntered("pbId", "pbId", favouriteReqDto.getPbId());
		siteValidation.checkNumericValue("pbId", "pbId", favouriteReqDto.getPbId());
		
		siteValidation.checkMandatoryTxtbox("status", "status", favouriteReqDto.getStatus());
		siteValidation.checkSpaceValueEntered("status", "status", favouriteReqDto.getStatus());
		
		siteValidation.checkMandatoryTxtbox("fieldValue2", "fieldValue2", favouriteReqDto.getFieldValue2());
		siteValidation.checkSpaceValueEntered("fieldValue2", "fieldValue2", favouriteReqDto.getFieldValue2());
		
		siteValidation.checkMandatoryTxtbox("fieldValue3", "fieldValue3", favouriteReqDto.getFieldValue3());
		siteValidation.checkSpaceValueEntered("fieldValue3", "fieldValue3", favouriteReqDto.getFieldValue3());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(favouriteReqDto.getGroupId()); 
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING,favouriteReqDto.getGroupId().toUpperCase());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+favouriteReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		ArrayList<String> accData = new ArrayList<String>();
		
		int result = -1;
		
		AccountController accCntrl = new AccountController();
		accData.add(favouriteReqDto.getGroupId()); //0
		accData.add(favouriteReqDto.getUserId()); //1
		accData.add(favouriteReqDto.getPbId()); //2
		accData.add(favouriteReqDto.getStatus()); //3
		accData.add(favouriteReqDto.getFieldValue2()); //3
		accData.add(favouriteReqDto.getFieldValue3()); //3
		
		try
		{
			result  = accCntrl.modifyVirualAccPassbookStatus(accData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in modifyVirualAccPassbookStatus", "Account.java","Account", t, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());
		}
		
		Logger.log("Update result :"+result+":", "Account.java","Account", null, Logger.INFO,favouriteReqDto.getGroupId().toUpperCase());
		
		// call integration pending
		
		if(result == -1)
		{
			remitAPIRespDTO.setErrorCode("4005");
			remitAPIRespDTO.setErrorMessage("Record Modification Failed");
			remitAPIRespDTO.setStatus("F");
		}
		else
		{
			remitAPIRespDTO.setMessage("Success");
			remitAPIRespDTO.setStatus("S");
			
			ArrayList usrData = new ArrayList();
			ArrayList accResult = new ArrayList();
			String amount  ="", currency = "", vaId = "", countryCode = "", fieldValue1 = "", fieldValue2 = "", fieldValue3 = "", fieldValue4 = "", txnRefNo = "",apiStatus = "",status = "";
			String virtualBankName = "",virtualAccountNo = "";
			usrData.add(favouriteReqDto.getGroupId() == null ? "" : favouriteReqDto.getGroupId());
			usrData.add(favouriteReqDto.getUserId() == null ? "" : favouriteReqDto.getUserId());
			usrData.add(favouriteReqDto.getPbId() == null ? "" : favouriteReqDto.getPbId());
			
			try
			{
				accResult  = accCntrl.getVirtualAccountsPassbookDtls(usrData);
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in getVirtualAccountsPassbookDtls ", "API_Account.java","Account", t, Logger.CRITICAL, favouriteReqDto.getGroupId());
			}

			if(accResult != null && accResult.size() > 0)
			{
				String [] temp	= (String [])accResult.get(0);	
				
				amount   	= temp[0] == null ? "" : temp[0];
				currency 	= temp[1] == null ? "" : temp[1];
				vaId 	    = temp[2] == null ? "" : temp[2];
				fieldValue1 = temp[3] == null ? "" : temp[3];
				fieldValue2 = temp[4] == null ? "" : temp[4];
				fieldValue3 = temp[5] == null ? "" : temp[5];
				fieldValue4 = temp[6] == null ? "" : temp[6];
				countryCode = temp[7] == null ? "" : temp[7];
				virtualBankName = temp[8] == null ? "" : temp[8];
				virtualAccountNo = temp[9] == null ? "" : temp[9];
			}
			
			String recvRoleId = "", recvMicr = "",recvRoleType = "", recvGroupId = "", recvUserId = "", recvLoginId = "",recvAccType = "",rcvBankName ="",recvAccNo = "";
			String recvUniIdenValue="",recvMobile="",recvFirstName = "",recvLastName = "",recvbranchCode = "",recvGender = "",recvDob = "",recvModeCode = "",recvRelationship= "",recevierType = "";
			
			String nickName = "",recvCountryCode = "",recvCurrencyCode = "";
			
			ArrayList recvDtl = new ArrayList();
			
			try
			{
				ReceiverController recvCntrl = new ReceiverController();
				ArrayList recvData = new ArrayList();
				
				recvData.add(favouriteReqDto.getGroupId());
				recvData.add(favouriteReqDto.getUserId());
				recvData.add("");
				recvData.add("");
				recvData.add("");
				recvData.add("VALID");
				//recvData.add("1");

				//recvDtl = recvCntrl.getReceiverDetails(recvData);
				recvDtl = recvCntrl.getReceiverDetails(recvData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getReceiverDetails", "API_Transactions.java", "Transactions", t, Logger.CRITICAL, favouriteReqDto.getGroupId());
			}
			
			if(null != recvDtl && recvDtl.size() > 0) 
			{
				String rTemp[] = (String [])recvDtl.get(0);
				recvRoleId = rTemp[4] == null ? "" : rTemp[4];
				recvMicr = rTemp[25] == null ? "" : rTemp[25];
				recvRoleType = rTemp[42] == null ? "" : rTemp[42];
				recvGroupId = rTemp[0] == null ? "" : rTemp[0];
				recvUserId = rTemp[1] == null ? "" : rTemp[1];
				recvLoginId = rTemp[2] == null ? "" : rTemp[2];
				recvAccType = rTemp[24] == null ? "" : rTemp[24];
				rcvBankName = rTemp[26] == null ? "" : rTemp[26];
				recvAccNo  = rTemp[23] == null ? "" : rTemp[23];
				recvUniIdenValue= rTemp[33] == null ? "" : rTemp[33];
				recvMobile =rTemp[19] == null ? "" : rTemp[19];
				recvFirstName =  rTemp[6] == null ? "" : rTemp[6];
				recvLastName =  rTemp[8] == null ? "" : rTemp[8];
				recvGender 	=  rTemp[9] == null ? "" : rTemp[9];
				recvDob =  rTemp[10] == null ? "" : rTemp[10];
				recvModeCode =  rTemp[21] == null ? "" : rTemp[21];
				recvRelationship =  rTemp[34] == null ? "" : rTemp[34];
				recevierType =  rTemp[38] == null ? "" : rTemp[38];
				nickName =  rTemp[3] == null ? "" : rTemp[3];
				recvCountryCode =  rTemp[12] == null ? "" : rTemp[12];
				recvCurrencyCode = rTemp[51] == null ? "" : rTemp[51];
			}
			
			OneTransactionRequestDTO oneTxnRequestDto = new OneTransactionRequestDTO();
			OneTransactionResponseDTO oneTxnResponseDto = new OneTransactionResponseDTO();
			
			oneTxnRequestDto.setRequestId(favouriteReqDto.getRequestId());
			oneTxnRequestDto.setRequestType("ONETXN");
			oneTxnRequestDto.setChannelId(favouriteReqDto.getChannelId());
			oneTxnRequestDto.setClientId(favouriteReqDto.getClientId());
			oneTxnRequestDto.setGroupId(favouriteReqDto.getGroupId());
			oneTxnRequestDto.setSessionId(favouriteReqDto.getSessionId());
			oneTxnRequestDto.setIpAddress(favouriteReqDto.getIpAddress());
			oneTxnRequestDto.setFirstName("NA");
			oneTxnRequestDto.setMiddleName("");
			oneTxnRequestDto.setLastName("NA");
			oneTxnRequestDto.setGender("M");
			oneTxnRequestDto.setAddress1("NDE2IEIgd2luZyBTYWkgVmloYXIgU2F0YXJh");
			oneTxnRequestDto.setState("TUFIQVJBU0hUUkE=");
			oneTxnRequestDto.setCity("U0FUQVJB");
			oneTxnRequestDto.setMobilePhoneCode("41");
			oneTxnRequestDto.setMobileNo("1234567891");
			oneTxnRequestDto.setSendCountry(countryCode);
			oneTxnRequestDto.setEmailId("admin@yopmil.com");
			oneTxnRequestDto.setLoginId("admin@yopmil.com");
			oneTxnRequestDto.setDob("1990-01-01");
			oneTxnRequestDto.setNationality(countryCode);
		
			oneTxnRequestDto.setRecvFirstName(recvFirstName);
			oneTxnRequestDto.setRecvMiddleName("");
			oneTxnRequestDto.setRecvLastName(recvLastName);
			oneTxnRequestDto.setReceiverType(recevierType);
			oneTxnRequestDto.setRecvNickName(nickName);
			oneTxnRequestDto.setRecvRelationship(recvRelationship);
			oneTxnRequestDto.setRecvGender(recvGender);
			oneTxnRequestDto.setRecvDob(recvDob);
			oneTxnRequestDto.setRecvMode(recvModeCode);
			oneTxnRequestDto.setRecvAccountType(recvAccType);
			oneTxnRequestDto.setRecvBankCode(recvMicr);
			oneTxnRequestDto.setRecvBankName(rcvBankName);
			oneTxnRequestDto.setRecvAccountNo(recvAccNo);
			
			oneTxnRequestDto.setSendCountryCode(countryCode);
			oneTxnRequestDto.setSendCurrencyCode(currency);
			oneTxnRequestDto.setRecvCountryCode(recvCountryCode);
			oneTxnRequestDto.setRecvCurrencyCode(recvCurrencyCode);
			oneTxnRequestDto.setSendModeCode("CIP");
			oneTxnRequestDto.setProgramCode("FER");	
			oneTxnRequestDto.setEnteredAmtCurrency(currency);	
			oneTxnRequestDto.setAmount(amount);	
			oneTxnRequestDto.setSendBankName(virtualBankName);
			oneTxnRequestDto.setSendBankAccountNo(virtualAccountNo);
			oneTxnRequestDto.setSendAccountType("S");
			oneTxnRequestDto.setSendProcessType("CIP");
			oneTxnRequestDto.setSendNickName(nickName+currency);
			oneTxnRequestDto.setSendBankCode("1002359");
			oneTxnRequestDto.setTxnPurposeId("3");
			oneTxnRequestDto.setTxnPurposeDesc("Transfer to NRE/NRO account");
			oneTxnRequestDto.setSourceOfFunds("49");
			
			try
			{
				ExchangeRate2 exRate = ExchangeRate2.getExchangeRate2Object(oneTxnRequestDto.getGroupId());
				oneTxnResponseDto = exRate.oneTransaction(oneTxnRequestDto, oneTxnResponseDto);
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in oneTransaction ", "API_Account.java","AccountEP", t, Logger.CRITICAL, favouriteReqDto.getGroupId());
			}
			
			String txnrefNo = "";

			if (null == oneTxnResponseDto || "F".equals(oneTxnResponseDto.getStatus())) 
			{
				//er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				//er.setMessages(Arrays.asList("Invalid data."));
				//res = Response.status(200).entity(er).build();
				Logger.log("errorCode:"+oneTxnResponseDto.getErrorCode()+": errorMessage :"+oneTxnResponseDto.getErrorMessage(), "Account.java","Account", null, Logger.INFO,favouriteReqDto.getGroupId().toUpperCase());
				
				result = -1;
				
				accData.add(favouriteReqDto.getGroupId()); //0
				accData.add(favouriteReqDto.getUserId()); //1
				accData.add(favouriteReqDto.getPbId()); //2
				accData.add(""); //3
				accData.add(favouriteReqDto.getFieldValue2()); //3
				accData.add(favouriteReqDto.getFieldValue3()); //3
				
				try
				{
					result  = accCntrl.modifyVirualAccPassbookStatus(accData);
				}
				catch(Throwable t)
				{	
					Logger.log("4003 Error in modifyVirualAccPassbookStatus", "Account.java","Account", t, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());
				}
				
				Logger.log("Update result :"+result+":", "Account.java","Account", null, Logger.INFO,favouriteReqDto.getGroupId().toUpperCase());
			} 
			else 
			{
				txnrefNo = oneTxnResponseDto.getTxnId();
			}
			
			if(null != txnrefNo && !"".equals(txnrefNo))
			{
				ArrayList debitData = new ArrayList();
				
				debitData.add(favouriteReqDto.getGroupId());
				debitData.add(favouriteReqDto.getUserId());
				debitData.add(vaId);
				debitData.add(countryCode);
				debitData.add(currency);
				debitData.add(amount);
				debitData.add("Under Verification");
				debitData.add(fieldValue2);
				debitData.add(fieldValue3);
				debitData.add(fieldValue4);
				debitData.add(txnrefNo);
				
				int addResult = -1;
				try
				{
					addResult  = accCntrl.addDebitVirtualAccount(debitData);
				}
				catch(Throwable t)
				{
					Logger.log("4003 Error in addDebitVirtualAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, favouriteReqDto.getGroupId());
				}
				
				Logger.log("addDebitVirtualAccount addResult :"+addResult, "API_Account.java","Account", null, Logger.INFO, favouriteReqDto.getGroupId());
				
				/*Integrations integrations = new Integrations();
				ArrayList userData = new ArrayList();
				
				userData.add(favouriteReqDto.getGroupId() == null ? "" : favouriteReqDto.getGroupId());
				userData.add(favouriteReqDto.getUserId() == null ? "" : favouriteReqDto.getUserId());
				userData.add(amount);
				userData.add(currency);
				userData.add(txnrefNo);
				
				String apiResponse  = integrations.yesbh2hIntegration(userData);
				
				Logger.log("apiResponse yesbh2hIntegration :"+apiResponse, "API_Account.java","Account", null, Logger.INFO, favouriteReqDto.getGroupId());
			
				if(apiResponse != null && !"".equals(apiResponse))
				{
					String[] resArr =  apiResponse.split("~");
					
					apiStatus = resArr[1] == null ? ""  : resArr[1];
					
					if("S".equals(apiStatus))
					{
						status   = resArr[2] == null ? "" : resArr[2];
						txnRefNo = resArr[3] == null ? "" : resArr[3];
					}
				}*/
			}
		}
		
		return remitAPIRespDTO;
	}
	
	public RemitAPIResponseDTO kotakAccountEnquiryDetails(C2RCRNDataRequestDTO kotakAccountEnquiryReqDto) throws SiteValidationException {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		remitAPIRespDTO.setRequestId(kotakAccountEnquiryReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(kotakAccountEnquiryReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(kotakAccountEnquiryReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(kotakAccountEnquiryReqDto.getRemitRequestId());		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(kotakAccountEnquiryReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(kotakAccountEnquiryReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(kotakAccountEnquiryReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(kotakAccountEnquiryReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", kotakAccountEnquiryReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId", kotakAccountEnquiryReqDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", kotakAccountEnquiryReqDto.getAccountNo());
		siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", kotakAccountEnquiryReqDto.getAccountNo());
		siteValidation.checkNumericValue("accountNo", "label.common.accountNo", kotakAccountEnquiryReqDto.getAccountNo());
		siteValidation.validateLength("accountNo", "label.common.accountNo", kotakAccountEnquiryReqDto.getAccountNo(),5,20);		

		int minNameLen = 1, maxNameLen = 50;
		
		if(false && null != kotakAccountEnquiryReqDto.getApplyNameMatch() && "Y".equalsIgnoreCase(kotakAccountEnquiryReqDto.getApplyNameMatch()))
		{
			siteValidation.checkMandatoryTxtbox("firstName", "label.common.firstName", kotakAccountEnquiryReqDto.getFirstName());
			siteValidation.checkSpaceValueEntered("firstName", "label.common.firstName", kotakAccountEnquiryReqDto.getFirstName());
			siteValidation.validateName("firstName", "label.common.firstName", kotakAccountEnquiryReqDto.getFirstName());
			siteValidation.validateLength("firstName", "label.common.firstName", kotakAccountEnquiryReqDto.getFirstName(), minNameLen, maxNameLen);

			siteValidation.validateName("middleName", "label.common.middleName", kotakAccountEnquiryReqDto.getMiddleName());
			siteValidation.checkSpaceValueEntered("middleName", "label.common.middleName", kotakAccountEnquiryReqDto.getMiddleName());
			siteValidation.validateLength("middleName", "label.common.middleName", kotakAccountEnquiryReqDto.getMiddleName(), minNameLen, maxNameLen);

			siteValidation.checkMandatoryTxtbox("lastName", "label.common.lastName", kotakAccountEnquiryReqDto.getLastName());
			siteValidation.checkSpaceValueEntered("lastName", "label.common.lastName", kotakAccountEnquiryReqDto.getLastName());
			siteValidation.validateName("lastName", "label.common.lastName", kotakAccountEnquiryReqDto.getLastName());
			siteValidation.validateLength("lastName", "label.common.lastName", kotakAccountEnquiryReqDto.getLastName(), minNameLen, maxNameLen);
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(kotakAccountEnquiryReqDto.getGroupId()); 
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING,kotakAccountEnquiryReqDto.getGroupId().toUpperCase());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+kotakAccountEnquiryReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		Map<String, String> respMap = new HashMap<String, String>();
		C2RIntegrations c2rIntg = new C2RIntegrations();
				
		try
		{
			respMap  = c2rIntg.getAccEnquiryDetails(kotakAccountEnquiryReqDto);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in modifyVirualAccPassbookStatus", "Account.java","kotakAccountEnquiryDetails_service", t, Logger.CRITICAL,kotakAccountEnquiryReqDto.getGroupId().toUpperCase());
		}
		
		Logger.log("respMap : "+respMap+":", "Account.java","kotakAccountEnquiryDetails_service", null, Logger.INFO,kotakAccountEnquiryReqDto.getGroupId().toUpperCase());
		
		// call integration pending
		
		GroupController grpCntrl = new GroupController();
		
		if(null != respMap && respMap.size() > 0)
		{			
			if("S".equals((String)respMap.get("status") == null ? "" : (String)respMap.get("status")))
			{
				String schemeCode = ((String)respMap.get("SchemeCode") == null ? "" : (String)respMap.get("SchemeCode")).trim();

				ArrayList activeSchemList = new ArrayList();

				RGUserController rguser = new RGUserController();

				String activeScheme = "";
				
				String applyNameMatchScheme	= EnvProperties.getPropertyValue("NAME_MATCH_SCHEME_FLAG_"+kotakAccountEnquiryReqDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("NAME_MATCH_SCHEME_FLAG_"+kotakAccountEnquiryReqDto.getGroupId());
				
				//check is scheme code active
				if("Y".equalsIgnoreCase(applyNameMatchScheme == null ? "" : applyNameMatchScheme))
				{
					if(!"".equals(schemeCode == null ? "" : schemeCode))
					{
						try
						{
							activeSchemList = rguser.getSchemeCodeDetails(kotakAccountEnquiryReqDto.getGroupId(), schemeCode);
						}
						catch(Throwable t)
						{	
							Logger.log("4003 Error in getSchemeCodeDetails", "Account.java","kotakAccountEnquiryDetails_service", t, Logger.CRITICAL,kotakAccountEnquiryReqDto.getGroupId().toUpperCase());
						}				
					
						if(null != activeSchemList && activeSchemList.size() > 0)
						{
							for(int x = 0; x < activeSchemList.size(); x++) // loop for row
							{
								String [] temp = (String [])activeSchemList.get(x);
								
								if(schemeCode.equalsIgnoreCase((temp[0] == null ? "" : temp[0]).trim()))
								{
									if("Receiver".equalsIgnoreCase((temp[3] == null ? "" : temp[3]).trim()))
									{
										kotakAccountEnquiryReqDto.setApplyNameMatch("Y");
										activeScheme = "Y";
									}
								}
							}
						}
					}
				}
				else
					activeScheme = "Y";
				
				//if scheme code is valid then apply for name matching
							
				if(null != kotakAccountEnquiryReqDto.getApplyNameMatch() && "Y".equalsIgnoreCase(kotakAccountEnquiryReqDto.getApplyNameMatch()) && "Y".equalsIgnoreCase(activeScheme))
				{
					String AcctName = ((String)respMap.get("AcctName") == null ? "" : (String)respMap.get("AcctName")).trim();
					ArrayList senderList = new ArrayList();
					
					//get sender name for name matching
					try
					{
						senderList = rguser.getSenderDetails(kotakAccountEnquiryReqDto.getGroupId(), "", kotakAccountEnquiryReqDto.getUserId());
					}
					catch(Throwable t)
					{	
						Logger.log("4003 Error in getSenderDetails", "Account.java","kotakAccountEnquiryDetails_service", t, Logger.CRITICAL,kotakAccountEnquiryReqDto.getGroupId().toUpperCase());
					}
					
					if(null != senderList && senderList.size() > 0)
					{
						String [] temp	= (String [])senderList.get(0);
						
						kotakAccountEnquiryReqDto.setFirstName((temp[0] == null ? "" : temp[0]).trim());
						kotakAccountEnquiryReqDto.setMiddleName((temp[1] == null ? "" : temp[1]).trim());
						kotakAccountEnquiryReqDto.setLastName((temp[2] == null ? "" : temp[2]).trim());
					}
					
					try
					{						
						double matchPercentage = 0.0;
						
						try 
						{
							matchPercentage = grpCntrl.getNameMatchPercentage(kotakAccountEnquiryReqDto.getGroupId());
						} 
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getNameMatchPercentage()  ", "Account.java","kotakAccountEnquiryDetails_service", t, Logger.CRITICAL,kotakAccountEnquiryReqDto.getGroupId());
						}
						
						Logger.log("matchPercentage : " + matchPercentage + "\n Api customer name : " + ((kotakAccountEnquiryReqDto.getFirstName() + " " + kotakAccountEnquiryReqDto.getMiddleName() + " " + kotakAccountEnquiryReqDto.getLastName())).replaceAll("\\s+", " "), "Account.java","kotakAccountEnquiryDetails_service", null, Logger.INFO, kotakAccountEnquiryReqDto.getGroupId());
						
						double matchPercent = 0.0;

						matchPercent = NameMatch.getMaxPercentMatch(AcctName.replaceAll("\\s+", " "), ((kotakAccountEnquiryReqDto.getFirstName() + " " + kotakAccountEnquiryReqDto.getMiddleName() + " " + kotakAccountEnquiryReqDto.getLastName())).replaceAll("\\s+", " "));
							
						Logger.log("matchPercent : " + matchPercent, "Account.java","kotakAccountEnquiryDetails_service", null, Logger.INFO, kotakAccountEnquiryReqDto.getGroupId());
						
						if(matchPercent < matchPercentage)
					 	{
							remitAPIRespDTO.setErrorMessage(EnvProperties.getMessage("message.user.nameMismatch_"+kotakAccountEnquiryReqDto.getGroupId(),language));
							remitAPIRespDTO.setStatus("F");
							
							return remitAPIRespDTO;
					 	}				
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in getCRNDetails calling ", "Account.java","kotakAccountEnquiryDetails_service", t, Logger.CRITICAL,kotakAccountEnquiryReqDto.getGroupId());
					}
				}
				else
				{
					if("Y".equalsIgnoreCase(applyNameMatchScheme == null ? "" : applyNameMatchScheme) && !"Y".equalsIgnoreCase(activeScheme))
					{
						remitAPIRespDTO.setErrorMessage(EnvProperties.getMessage("message.user.invalidScheme_"+kotakAccountEnquiryReqDto.getGroupId(),language));
						remitAPIRespDTO.setStatus("F");
					
						return remitAPIRespDTO;
					}
				}
				
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setStatusFlag((String)respMap.get("BankAcctStatusCode") == null ? "" : (String)respMap.get("BankAcctStatusCode"));
				remitAPIRespDTO.setMessage((String)respMap.get("Message") == null ? "Valid Account" : (String)respMap.get("Message"));
			}
			else
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setStatusFlag((String)respMap.get("BankAcctStatusCode") == null ? "" : (String)respMap.get("BankAcctStatusCode"));
				remitAPIRespDTO.setErrorMessage((String)respMap.get("Message") == null ? "Invalid Account" : (String)respMap.get("Message"));
			}
		}
		else
		{
			remitAPIRespDTO.setErrorCode("4005");
			remitAPIRespDTO.setErrorMessage("Something went wrong.");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}

	public RemitAPIResponseDTO getPaymentVirtualAccountDetails(VirtualPaabookRequestDTO requestDTO) throws SiteValidationException  {
		
		VirtualAccountResponseDTO routingNoResDTO = new VirtualAccountResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		
		ArrayList<Map<String,String>> achAccDtls = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(requestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(requestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(requestDTO.getRemitRequestId());
		
		siteValidation.checkSpaceValueEntered("verifiedToken", "verifiedToken",requestDTO.getVerifiedToken());
		siteValidation.validateLength("verifiedToken", "verifiedToken", requestDTO.getVerifiedToken(), 1 ,200);
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDTO.getGroupId());                   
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, requestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+requestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		routingNoResDTO.setRequestId(requestDTO.getRequestId());
		routingNoResDTO.setResponseType(requestDTO.getRequestType());
		routingNoResDTO.setGroupId(requestDTO.getGroupId());
		routingNoResDTO.setResponseId(requestDTO.getRemitRequestId());
		
		// verified  token - decryption
		String decUserId="",decAmount ="",decryptCountryCode="",decryptCode= "",decInvoiceNumber = "",docUploadId = "",requesterName = "";
	
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			decryptCode = encDec.decryptString(requestDTO.getVerifiedToken());
		}
		catch(Throwable t)
		{
			decryptCode = "";
			Logger.log("Error while decrypting data", "API_User.java", "API_User", t, Logger.CRITICAL,requestDTO.getGroupId());
		}
		
		if(decryptCode.contains("~"))
		{
			decUserId = decryptCode.split("~", -1)[0];
			decryptCountryCode = decryptCode.split("~", -1)[1];
			decAmount = decryptCode.split("~", -1)[2];
			decInvoiceNumber = decryptCode.split("~", -1)[3];
			docUploadId = decryptCode.split("~", -1)[4];
			requesterName = decryptCode.split("~", -1)[5];
		}
		
		ArrayList bankData = new ArrayList();
		bankData.add(requestDTO.getGroupId() == null ? "" : requestDTO.getGroupId());
		bankData.add(decUserId);
		bankData.add(decryptCountryCode);
		
		try
		{
			result  = accCntrl.getVirtualAccountsList(bankData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getVirtualAccountsList ", "API_Account.java","Account", t, Logger.CRITICAL, requestDTO.getGroupId());
		}

		if(result != null && result.size() > 0)
		{	
			String [] temp	= (String [])result.get(0);
		
			routingNoResDTO.setBankName(temp[2] == null ? "" : temp[2]);
			routingNoResDTO.setBankBranch(temp[3] == null ? "" : temp[3]);
			routingNoResDTO.setBranchCode(temp[4] == null ? "" : temp[4]);
			routingNoResDTO.setAccountNo(temp[5] == null ? "" : temp[5]);
			routingNoResDTO.setAccType(temp[6] == null ? "" : temp[6]);
			routingNoResDTO.setCountryCode(temp[0] == null ? "" : temp[0]);
			routingNoResDTO.setCurrencyCode(temp[1] == null ? "" : temp[1]);
			routingNoResDTO.setAmount(decAmount);
			routingNoResDTO.setInvoiceNumber(decInvoiceNumber);
			routingNoResDTO.setRequestorName(requesterName);
			routingNoResDTO.setDocUploadId(docUploadId);
			
			routingNoResDTO.setStatus("S");
			routingNoResDTO.setMessage("Virtual Account Details");
		}
		else
		{
			routingNoResDTO.setErrorCode("4003");
			routingNoResDTO.setErrorMessage("NO Record found");
			routingNoResDTO.setStatus("F");
		}
		
		return routingNoResDTO;
	}
	
	public RemitAPIResponseDTO addViaACHAccount(SenderACHAccountAddRequestDTO addSenderACHAccountAPIReqDto) throws SiteValidationException {
		
		SenderACHAccountAddResponseDTO addSenderACHAccountAPIResDto = new SenderACHAccountAddResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		RGUserController usrCntrl 		= new RGUserController();
		ArrayList<String> sendeAccData  = new ArrayList<String>();
		String  loginid = "";
		
		//****************** Verify Data in requestHandlerDataObject ******************
		/* Hard Coded below values need to make changes as per UI*/
		
		addSenderACHAccountAPIReqDto.setTncAgree("Y");
		
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(addSenderACHAccountAPIReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(addSenderACHAccountAPIReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(addSenderACHAccountAPIReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(addSenderACHAccountAPIReqDto.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", addSenderACHAccountAPIReqDto.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",addSenderACHAccountAPIReqDto.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",addSenderACHAccountAPIReqDto.getUserId());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(addSenderACHAccountAPIReqDto.getGroupId());       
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, addSenderACHAccountAPIReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+addSenderACHAccountAPIReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		addSenderACHAccountAPIResDto.setRequestId(addSenderACHAccountAPIReqDto.getRequestId());
		addSenderACHAccountAPIResDto.setResponseType(addSenderACHAccountAPIReqDto.getRequestType());
		addSenderACHAccountAPIResDto.setGroupId(addSenderACHAccountAPIReqDto.getGroupId());
		addSenderACHAccountAPIResDto.setResponseId(addSenderACHAccountAPIReqDto.getRemitRequestId());

		if(!("CA".equals(addSenderACHAccountAPIReqDto.getCountryCode()) || "US".equals(addSenderACHAccountAPIReqDto.getCountryCode())))
		{
			addSenderACHAccountAPIResDto.setErrorCode("4004");
			addSenderACHAccountAPIResDto.setErrorMessage("ACH account addition is not available.");
			addSenderACHAccountAPIResDto.setStatus("F");
			
			return  addSenderACHAccountAPIResDto;
		}
		
		try
		{
			loginid = usrCntrl.getLoginId(addSenderACHAccountAPIReqDto.getGroupId(), addSenderACHAccountAPIReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in Account addSenderAccount getLoginId()  ", "Account.java","via_add_ACH_Service", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
		}
		
		ViAmericaIntegrations viaIntegration 		= new ViAmericaIntegrations();
		ViAmericaRequestDTO requestDto				= new ViAmericaRequestDTO();
		Map<String, String> viaResMap				= new HashMap<String, String>();
	
		Boolean dupNickNameFlag = false;
		Boolean addBankFlag = false;
		
		requestDto.setGroupId(addSenderACHAccountAPIReqDto.getGroupId());
		requestDto.setUserId(addSenderACHAccountAPIReqDto.getUserId());
		
		try
		{			
			viaResMap = viaIntegration.viAmericaGetFundingAccounts(requestDto);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling viAmericaGetFundingAccounts for loginId : " + requestDto.getEmailId(), "Accounts.java", "via_add_ACH_Service", t, Logger.CRITICAL,requestDto.getGroupId());
		}

		Logger.log("\n Signin api response for loginId " + requestDto.getEmailId() + " : " + viaResMap.toString(), "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
					
		if(viaResMap != null && viaResMap.size() > 0)
		{
			Logger.log("\n in viaResMap " + requestDto.getEmailId(), "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
		
			if("S".equalsIgnoreCase((String)viaResMap.get("status") == null ? "" : (String)viaResMap.get("status")))
			{
				Logger.log("\n in success " + requestDto.getEmailId(), "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
				String bankResponse = (String)viaResMap.get("actualResponse") == null ? "" : (String)viaResMap.get("actualResponse");
				Logger.log("\n bankResponse " + bankResponse, "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
				if(!"".equals(bankResponse) && bankResponse.startsWith("["))
				{
					Logger.log("\n in if bankResponse " + bankResponse, "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
					try
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(bankResponse);
						Logger.log("\n arrJson.length(); " + arrJson.length(), "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
						
						String achaccountAddcount = "", accountAlreadyExists = "";
						
						for(int i=0; i<arrJson.length(); i++)
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
							Logger.log("\n jsonProductObject; " + jsonProductObject.toString(), "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
							
							String idPayment = (String.valueOf(jsonProductObject.get("idPayment")) == null ? "" : String.valueOf(jsonProductObject.get("idPayment"))).trim();
							String BankName = (String.valueOf(jsonProductObject.get("BankName")) == null ? "" : String.valueOf(jsonProductObject.get("BankName"))).trim();
							
							addSenderACHAccountAPIReqDto.setIdPayment(idPayment);
							addSenderACHAccountAPIReqDto.setBankName(BankName);
							
							String acctType = "S";
							
							if(((String.valueOf(jsonProductObject.get("name")) == null ? "" : String.valueOf(jsonProductObject.get("name"))).trim()).indexOf("Checking") > -1)
								acctType = "C";
							
							addSenderACHAccountAPIReqDto.setAccountType(acctType);
							
							String name = (String.valueOf(jsonProductObject.get("name")) == null ? "" : String.valueOf(jsonProductObject.get("name"))).trim();
							String accountNumber = (String.valueOf(jsonProductObject.get("mask")) == null ? "" : String.valueOf(jsonProductObject.get("mask"))).trim();
							
							String nameArr[] = name.split(" ");
							String accNickname = (idPayment + BankName).trim().toUpperCase().replaceAll("\\s+", "");
							Logger.log("\n accNickname; " + accNickname, "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
							addSenderACHAccountAPIReqDto.setAccountNo(accountNumber);
							addSenderACHAccountAPIReqDto.setNickname(accNickname);
							addSenderACHAccountAPIReqDto.setAccountHolder(name);
							addSenderACHAccountAPIReqDto.setCountryCode(addSenderACHAccountAPIReqDto.getCountryCode());
							addSenderACHAccountAPIReqDto.setCurrencyCode(addSenderACHAccountAPIReqDto.getCurrencyCode());
							addSenderACHAccountAPIReqDto.setProcessType("ACH");
							addSenderACHAccountAPIReqDto.setRoutingNumber("999999999");
							
							ArrayList<String> nickNameData 	 = new ArrayList<String>();
							ArrayList<String> resultNickName = new ArrayList<String>();	
							
							nickNameData.add(addSenderACHAccountAPIReqDto.getGroupId());
							nickNameData.add(addSenderACHAccountAPIReqDto.getUserId());
							nickNameData.add(accNickname);
							nickNameData.add((String.valueOf(jsonProductObject.get("idPayment")) == null ? "" : String.valueOf(jsonProductObject.get("idPayment"))).trim());
							
							try
							{
								resultNickName  = accCntrl.checkAchAccNickname(nickNameData);
							}
							catch(Throwable t)
							{
								Logger.log("4003 Error in checkAchAccNickname ", "API_Account.java","via_add_ACH_Service", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
							}
							Logger.log("\n result Nick :  " + resultNickName.size() + "\n addBankFlag : " + addBankFlag, "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
							if (resultNickName != null && resultNickName.size() > 0 && !addBankFlag)
							{
								Logger.log("\n in duplicate :  " , "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
								
								dupNickNameFlag = true;
								
								addSenderACHAccountAPIResDto.setErrorCode("4109");
								addSenderACHAccountAPIResDto.setErrorMessage(EnvProperties.getMessage("message.achaccountAddcount.nickNameAlreadyExists",language));
								addSenderACHAccountAPIResDto.setStatus("F");
							}
							else
							{	
								Logger.log("\n in else add ach bank :  " , "Accounts.java", "via_add_ACH_Service", null, Logger.INFO,requestDto.getGroupId());
								
								ArrayList<String> reqData = new ArrayList<String>();
								
								reqData.add(addSenderACHAccountAPIReqDto.getGroupId());//0
								reqData.add(addSenderACHAccountAPIReqDto.getUserId());//1
								reqData.add(loginid); // 2
								reqData.add("2"); // 3
								reqData.add("SEND"); // 4
								reqData.add(name);//5
								reqData.add((String.valueOf(jsonProductObject.get("BankName")) == null ? "" : String.valueOf(jsonProductObject.get("BankName"))).trim()); // 6
								reqData.add(addSenderACHAccountAPIReqDto.getRoutingNumber());//7
								reqData.add(accountNumber.trim());//8
								reqData.add(acctType);//9
								reqData.add(addSenderACHAccountAPIReqDto.getCountryCode());//10
								reqData.add(addSenderACHAccountAPIReqDto.getCurrencyCode());//11
								reqData.add(addSenderACHAccountAPIReqDto.getTncAgree());//12
								reqData.add(addSenderACHAccountAPIReqDto.getSSN() == null ? "" : addSenderACHAccountAPIReqDto.getSSN() );//13
								reqData.add(addSenderACHAccountAPIReqDto.getProcessType());//14
								reqData.add(addSenderACHAccountAPIReqDto.getSin() == null ? "" : addSenderACHAccountAPIReqDto.getSin());//15
								reqData.add(accNickname.trim());//16
								reqData.add(addSenderACHAccountAPIReqDto.getPublic_token() == null ? "" : addSenderACHAccountAPIReqDto.getPublic_token());//17 ViAmerica Token
								reqData.add(addSenderACHAccountAPIReqDto.getAccountid() == null ? "" : addSenderACHAccountAPIReqDto.getAccountid());//18 ViAmercia Account Id
								reqData.add((String.valueOf(jsonProductObject.get("idPayment")) == null ? "" : String.valueOf(jsonProductObject.get("idPayment"))).trim());//19 ViAmercia Id Payment
								reqData.add("");//20

								int[] addResult = new int[2];
								
								addResult[0] = -1;
								addResult[1] = -1;
										
								try
								{
									addResult  = accCntrl.addAccount(reqData);
								}
								catch(Throwable t)
								{
									Logger.log("4003 Error in addAchAccount ", "API_Account.java","via_add_ACH_Service", t, Logger.CRITICAL, addSenderACHAccountAPIReqDto.getGroupId());
								}
								
								Logger.log("addSenderACHAccount  addResult[0]:"+addResult[0] +" addResult[1] : " +addResult[1], "API_Account.java","via_add_ACH_Service", null, Logger.INFO, addSenderACHAccountAPIReqDto.getGroupId());
							
								if(addResult[1] > 0)
									achaccountAddcount += ""+addResult[1]+"~";
								else if(addResult[0] == -9)
									accountAlreadyExists += "exist~";
							}
						}
						Logger.log("achaccountAddcount : " + achaccountAddcount, "API_Account.java","via_add_ACH_Service", null, Logger.INFO, addSenderACHAccountAPIReqDto.getGroupId());
						
						if(!"".equals(achaccountAddcount))
						{
							addSenderACHAccountAPIResDto.setACHAccId(achaccountAddcount);
							addSenderACHAccountAPIResDto.setStatus("S");
							addSenderACHAccountAPIResDto.setProcessType(addSenderACHAccountAPIReqDto.getProcessType());
							addSenderACHAccountAPIResDto.setMessage(EnvProperties.getMessage("message.achaccountAddcount.Success",language));
							addSenderACHAccountAPIResDto.setErrorMessage("");
							addSenderACHAccountAPIResDto.setErrorCode("");
						}
						else if(accountAlreadyExists.contains("exist~"))
						{
							addSenderACHAccountAPIResDto.setErrorCode("4005");
							addSenderACHAccountAPIResDto.setErrorMessage(EnvProperties.getMessage("message.achaccountAddcount.AccountAlreadyExists",language));			
							addSenderACHAccountAPIResDto.setStatus("F");
						}
						else
						{
							addSenderACHAccountAPIResDto.setErrorCode("4004");
							addSenderACHAccountAPIResDto.setErrorMessage("Record Addition Failed");
							addSenderACHAccountAPIResDto.setStatus("F");
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in parsing funding acount response : ", "Accounts.java", "via_add_ACH_Service", t, Logger.CRITICAL,requestDto.getGroupId());
					}
				}
				else
				{
					addSenderACHAccountAPIResDto.setErrorCode("4006");
					addSenderACHAccountAPIResDto.setErrorMessage("funding accounts data not found");
					addSenderACHAccountAPIResDto.setStatus("F");
				}
			}
			else
			{
				addSenderACHAccountAPIResDto.setErrorCode("4007");
				addSenderACHAccountAPIResDto.setErrorMessage("Error in viamericas funding accounts api");
				addSenderACHAccountAPIResDto.setStatus("F");
			}
		}
		else
		{
			addSenderACHAccountAPIResDto.setErrorCode("4008");
			addSenderACHAccountAPIResDto.setErrorMessage("Viamericas funding accounts data not found");
			addSenderACHAccountAPIResDto.setStatus("F");
		}
		
		return addSenderACHAccountAPIResDto;
	}
	
	public SenderAccountNumberRespDTO getAccountBalance(SenderAccountNumberReqDTO senderAchAccAddReqDTO) throws Throwable {
		
		SenderAccountNumberRespDTO remitAPIRespDTO = new SenderAccountNumberRespDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		com.api.remitGuru.web.controller.RGUserController rgUserCntrl = new com.api.remitGuru.web.controller.RGUserController();
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(senderAchAccAddReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(senderAchAccAddReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(senderAchAccAddReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(senderAchAccAddReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", senderAchAccAddReqDTO.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",senderAchAccAddReqDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",senderAchAccAddReqDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", senderAchAccAddReqDTO.getAchAccId());
		siteValidation.checkSpaceValueEntered("achAccId", "achAccId", senderAchAccAddReqDTO.getAchAccId());
		siteValidation.checkNumberValue("achAccId", "achAccId", senderAchAccAddReqDTO.getAchAccId());
		siteValidation.validateLength("achAccId", "achAccId", senderAchAccAddReqDTO.getAchAccId(), 1 ,10);
		
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(senderAchAccAddReqDTO.getGroupId());                         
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, senderAchAccAddReqDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+senderAchAccAddReqDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		remitAPIRespDTO.setRequestId(senderAchAccAddReqDTO.getRequestId());
		remitAPIRespDTO.setResponseType(senderAchAccAddReqDTO.getRequestType());
		remitAPIRespDTO.setGroupId(senderAchAccAddReqDTO.getGroupId());
		remitAPIRespDTO.setResponseId(senderAchAccAddReqDTO.getRemitRequestId());
		
		String recordToken = "",accNo="",accBalance="",custId="";
		Integrations integrations = new Integrations();
		ArrayList<String> finalResponse = new ArrayList<String>();	
		
		try
		{
			result  = accCntrl.getACHAccountDetail(senderAchAccAddReqDTO.getGroupId(), senderAchAccAddReqDTO.getUserId(), senderAchAccAddReqDTO.getAchAccId());
			//RGUtil.decryptRowData(result, 5);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getACHAccountDetail() : ", "API_Account.java","AccountEP", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
		}

		if(result != null && result.size() > 0)
		{
			String [] temp	= (String [])result.get(0);
			
			 accNo 	 = temp[5] == null ? "" : temp[5].trim();
		}
		
		if(null == accNo || "".equals(accNo))
		{	
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("No Record Found");
			remitAPIRespDTO.setStatus("F");
			
			return remitAPIRespDTO;
		}
		
		try
		{
			custId  = rgUserCntrl.getSenderCustId(senderAchAccAddReqDTO.getGroupId(), senderAchAccAddReqDTO.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getSenderCustId() : ", "API_Account.java","AccountEP", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
		}
		
		try
		{
			finalResponse = integrations.callICoreCustomerAccountInquiryIntegration(senderAchAccAddReqDTO.getGroupId(),custId ,senderAchAccAddReqDTO.getUserId());	
		}
		catch(Throwable t)
		{
			Logger.log("Error in iCoreCustomerAccountInquiryIntegration : for custId :" +custId ,"APIUser.java", "AccountEP", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
		}
		
		if(null != finalResponse)
		{
			Logger.log("iCoreCustomerAccountInquiryIntegration  :" +finalResponse.size() ,"API_Account.java", "AccountEP", null, Logger.INFO, senderAchAccAddReqDTO.getGroupId());

			if(finalResponse.size() > 0)
			{
				try
				{
					String accountNumbers = finalResponse.get(2) == null ? "" : (String)finalResponse.get(2);
					
					Logger.log("accountNumbers  :" +accountNumbers +":custId:"+custId + " actual accNo :"+accNo ,"API_Account.java", "AccountEP", null, Logger.INFO, senderAchAccAddReqDTO.getGroupId());
	
					if(null != accountNumbers && !"".equals(accountNumbers))
					{
						String accNumbers[] = accountNumbers.split(":");
						boolean matchFlag = false;
						for(int i=0; i<accNumbers.length; i++)
						{
							String accountNumber = (accNumbers[i].split("~")[0]).trim();
							String accountStatus = (accNumbers[i].split("~")[2]).trim();
							accBalance = (accNumbers[i].split("~")[3]).trim();
							 
							BigDecimal finalBal = new BigDecimal(""+accBalance);
							
							try 
							{	
								finalBal = RGUtil.parseBalAmt(accBalance).setScale(2, 1);
							} 
							catch (Throwable t) 
							{
								Logger.log("Error in parseBalAmt :"+accBalance+" for custId :" +custId ,"APIUser.java", "AccountEP", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
							}
							
							if(accNo.equalsIgnoreCase(accountNumber))
							{
								remitAPIRespDTO.setAccBalance(""+finalBal);
								matchFlag = true;
								break;
							}
							else 
							{
								remitAPIRespDTO.setAccBalance("0");						
							}
						}
					
						Logger.log("matchFlag :" +matchFlag,"API_Account.java", "AccountEP", null, Logger.INFO, senderAchAccAddReqDTO.getGroupId());

						if(matchFlag)
						{
							remitAPIRespDTO.setStatus("S");
							remitAPIRespDTO.setMessage("Success");
						}
						else
						{
							remitAPIRespDTO.setStatus("F");
							remitAPIRespDTO.setErrorMessage("No Account balance Found");
						}	
					}
					else
					{
						Logger.log("error  in getting accNumbers  iCoreCustomerAccountInquiryIntegration  :" + accountNumbers ,"API_Account.java", "AccountEP", null, Logger.INFO, senderAchAccAddReqDTO.getGroupId());
					
						remitAPIRespDTO.setErrorMessage("No Response Found for Account Number");
						remitAPIRespDTO.setStatus("F");
					}	
				}
				catch(Throwable t)
				{
					Logger.log("Error in getting accountNumbers : for custId :" +custId ,"APIUser.java", "AccountEP", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
				}
			}
			else
			{
				Logger.log("error in getting response iCoreCustomerAccountInquiryIntegration  :" +finalResponse.size() ,"API_Account.java", "AccountEP", null, Logger.INFO, senderAchAccAddReqDTO.getGroupId());
				remitAPIRespDTO.setErrorMessage("No Response Found for Account Number");
				remitAPIRespDTO.setStatus("F");
			}
		}
		else
		{
			Logger.log("error in calling iCoreCustomerAccountInquiryIntegration  :" +finalResponse.size() ,"API_Account.java", "AccountEP", null, Logger.INFO, senderAchAccAddReqDTO.getGroupId());
			
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("No Record Found");
			remitAPIRespDTO.setStatus("F");
		}	
		
		return remitAPIRespDTO;
	}
	
	public UserDataListResponseDTO getTransfastPaymentModes(TransfastCatalogRequestDTO transfastReqDto) throws Throwable{
		
		UserDataListResponseDTO stateListRespDTO = new UserDataListResponseDTO();
		CountryController cntCntrl = new CountryController();
		TransFastIntegrations tfInt=new TransFastIntegrations();
		ArrayList<Map<String,String>> paymentModeList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		stateListRespDTO.setRequestId(transfastReqDto.getRequestId());
		stateListRespDTO.setResponseType(transfastReqDto.getRequestType());
		stateListRespDTO.setGroupId(transfastReqDto.getGroupId());
		stateListRespDTO.setResponseId(transfastReqDto.getRemitRequestId());
		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(transfastReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(transfastReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(transfastReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(transfastReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode());
		siteValidation.checkSpaceValueEntered("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode());
		siteValidation.checkStringValue("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode());
		siteValidation.validateLength("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode());
		siteValidation.checkSpaceValueEntered("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode());
		siteValidation.checkStringValue("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode());
		siteValidation.validateLength("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode(), 2 ,2);
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Receiver.java", "SiteValidation", null, Logger.WARNING, transfastReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+transfastReqDto.getGroupId(), SQLRepository.getDBLanguage(transfastReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		ArrayList stateData = new ArrayList();
		HashMap<String, String> receiverIdData = new HashMap<>();
		String businessError="",dataValidationError="",paymentModes="";
		
		stateData.add(transfastReqDto.getGroupId() == null ? ""  : transfastReqDto.getGroupId());
		stateData.add(transfastReqDto.getSendCountryCode() == null ? ""  : transfastReqDto.getSendCountryCode());
		stateData.add(transfastReqDto.getRecvCountryCode() == null ? ""  : transfastReqDto.getRecvCountryCode());
		
		try
		{
			receiverIdData  = tfInt.getTransfastPaymentModes(stateData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getTransfastReceiveCurrencies()  ", "Receiver.java","transfastPaymentModeCatalogs", t, Logger.CRITICAL, transfastReqDto.getGroupId());
		}
		
		if(receiverIdData != null && receiverIdData.size() > 0)
		{	
			businessError 		= receiverIdData.get("businessError") == null ? "" : receiverIdData.get("businessError");
			dataValidationError = receiverIdData.get("dataValidationError") == null ? "" : receiverIdData.get("dataValidationError");
			paymentModes 	= receiverIdData.get("PaymentModes") == null ? "" : receiverIdData.get("PaymentModes");
			
			
			Logger.log("paymentModes: : " + paymentModes+",Errors:"+businessError+""+dataValidationError, "Receiver.java", "transfastPaymentModeCatalogs", null, Logger.INFO, transfastReqDto.getGroupId());

			if (!"".equals(paymentModes))
			{
				TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
				try 
				{
					JSONArray ary = new JSONArray(paymentModes);
											
					for (int i = 0; i < ary.length(); i++) 
					{
						JSONObject jsonobject = ary.getJSONObject(i);
						
						ArrayList<String> reqData = new ArrayList<String>();
						
						reqData.add(jsonobject.toString());
					
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
									
						Logger.log("parsed  paymentModes map : " + resultHM, "Receiver.java", "transfastPaymentModeCatalogs", null, Logger.INFO,transfastReqDto.getGroupId());
						
						ArrayList txnData = new ArrayList();
						
						Map<String, String>  paymentModeId = new HashMap<String, String>();
						
						paymentModeId.put("Id", resultHM.get("Id")== null ? "" : resultHM.get("Id"));
						paymentModeId.put("Name",resultHM.get("Name")== null ? "" : resultHM.get("Name"));
						paymentModeId.put("Status", resultHM.get("Status")== null ? "" : resultHM.get("Status"));
						paymentModeId.put("RequieresBank",resultHM.get("RequieresBank")== null ? "" : resultHM.get("RequieresBank"));
						paymentModeId.put("RequieresAccount",resultHM.get("RequieresAccount")== null ? "" : resultHM.get("RequieresAccount"));
						
						paymentModeList.add(paymentModeId);
					}
				} 
				catch (Exception t) 
				{
					Logger.log("Error while calling parse ", "Receiver.java", "transfastPaymentModeCatalogs", t, Logger.CRITICAL, transfastReqDto.getGroupId());
				}
				
				stateListRespDTO.setHasNext("0");
				stateListRespDTO.setResponseData(paymentModeList);
				stateListRespDTO.setStatus("S");
				stateListRespDTO.setMessage("Success");
			}
			else
			{
				stateListRespDTO.setErrorCode("4003");
				stateListRespDTO.setErrorMessage(businessError + " " +dataValidationError);
				stateListRespDTO.setStatus("F");
			}
		}
		else
		{
			stateListRespDTO.setErrorCode("4005");
			stateListRespDTO.setErrorMessage("Getting Blank Response From Transfast");
			stateListRespDTO.setStatus("F");
		}
		
		return stateListRespDTO;
	}
	
	public UserDataListResponseDTO getTransfastPayoutLimit(TransfastCatalogRequestDTO transfastReqDto) throws Throwable{
		
		UserDataListResponseDTO stateListRespDTO = new UserDataListResponseDTO();
		CountryController cntCntrl = new CountryController();
		TransFastIntegrations tfInt=new TransFastIntegrations();
		ArrayList<Map<String,String>> payoutLimitList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		stateListRespDTO.setRequestId(transfastReqDto.getRequestId());
		stateListRespDTO.setResponseType(transfastReqDto.getRequestType());
		stateListRespDTO.setGroupId(transfastReqDto.getGroupId());
		stateListRespDTO.setResponseId(transfastReqDto.getRemitRequestId());
		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(transfastReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(transfastReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(transfastReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(transfastReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode());
		siteValidation.checkSpaceValueEntered("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode());
		siteValidation.checkStringValue("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode());
		siteValidation.validateLength("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode());
		siteValidation.checkSpaceValueEntered("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode());
		siteValidation.checkStringValue("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode());
		siteValidation.validateLength("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("recvCurrencyCode", "label.common.recvCurrencyCode", transfastReqDto.getRecvCurrencyCode());
		siteValidation.checkSpaceValueEntered("recvCurrencyCode", "label.common.recvCurrencyCode", transfastReqDto.getRecvCurrencyCode());
		siteValidation.checkStringValue("recvCurrencyCode", "label.common.recvCurrencyCode", transfastReqDto.getRecvCurrencyCode());
		siteValidation.validateLength("recvCurrencyCode", "label.common.recvCurrencyCode", transfastReqDto.getRecvCurrencyCode(), 3 ,3);
		
		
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Receiver.java", "SiteValidation", null, Logger.WARNING, transfastReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+transfastReqDto.getGroupId(), SQLRepository.getDBLanguage(transfastReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		ArrayList stateData = new ArrayList();
		HashMap<String, String> receiverIdData = new HashMap<>();
		String businessError="",dataValidationError="",results="";
		
		stateData.add(transfastReqDto.getGroupId() == null ? ""  : transfastReqDto.getGroupId());
		stateData.add(transfastReqDto.getSendCountryCode() == null ? ""  : transfastReqDto.getSendCountryCode());
		stateData.add(transfastReqDto.getRecvCountryCode() == null ? ""  : transfastReqDto.getRecvCountryCode());
		stateData.add(transfastReqDto.getRecvCurrencyCode() == null ? ""  : transfastReqDto.getRecvCurrencyCode());
		stateData.add(transfastReqDto.getPayerId() == null ? ""  : transfastReqDto.getPayerId());
		stateData.add(transfastReqDto.getPaymentModeId() == null ? ""  : transfastReqDto.getPaymentModeId());
		
		try
		{
			receiverIdData  = tfInt.getTransfastPayoutLimit(stateData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getTransfastReceiveCurrencies()  ", "Receiver.java","transfastPayoutLimitCatalogs", t, Logger.CRITICAL, transfastReqDto.getGroupId());
		}
		
		if(receiverIdData != null && receiverIdData.size() > 0)
		{	
			businessError 		= receiverIdData.get("businessError") == null ? "" : receiverIdData.get("businessError");
			dataValidationError = receiverIdData.get("dataValidationError") == null ? "" : receiverIdData.get("dataValidationError");
			results 			= receiverIdData.get("Results") == null ? "" : receiverIdData.get("Results");
			
			
			Logger.log("payoutLimit results: : " + results+",Errors:"+businessError+""+dataValidationError, "Receiver.java", "transfastPayoutLimitCatalogs", null, Logger.INFO, transfastReqDto.getGroupId());

			if (!"".equals(results))
			{
				TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
				try 
				{
					JSONArray ary = new JSONArray(results);
											
					for (int i = 0; i < ary.length(); i++) 
					{
						JSONObject jsonobject = ary.getJSONObject(i);
						
						ArrayList<String> reqData = new ArrayList<String>();
						
						reqData.add(jsonobject.toString());
					
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
									
						Logger.log("parsed  payoutLimit map : " + resultHM, "Receiver.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,transfastReqDto.getGroupId());
						
						ArrayList txnData = new ArrayList();
						
						Map<String, String>  payoutLimitId = new HashMap<String, String>();
						
						payoutLimitId.put("Id", resultHM.get("Id")== null ? "" : resultHM.get("Id"));
						payoutLimitId.put("ReceiverCountryIsoCode",resultHM.get("ReceiverCountryIsoCode")== null ? "" : resultHM.get("ReceiverCountryIsoCode"));
						payoutLimitId.put("PayerId", resultHM.get("PayerId")== null ? "" : resultHM.get("PayerId"));
						payoutLimitId.put("ModeOfPaymentId",resultHM.get("ModeOfPaymentId")== null ? "" : resultHM.get("ModeOfPaymentId"));
						payoutLimitId.put("ReceiveCurrencyIsoCode",resultHM.get("ReceiveCurrencyIsoCode")== null ? "" : resultHM.get("ReceiveCurrencyIsoCode"));
						payoutLimitId.put("AmountLimit", resultHM.get("AmountLimit")== null ? "" : resultHM.get("AmountLimit"));
						payoutLimitId.put("CashierId",resultHM.get("CashierId")== null ? "" : resultHM.get("CashierId"));
						payoutLimitId.put("ReceiverAmountLimit", resultHM.get("ReceiverAmountLimit")== null ? "" : resultHM.get("ReceiverAmountLimit"));
						payoutLimitId.put("DailyAccumulation",resultHM.get("DailyAccumulation")== null ? "" : resultHM.get("DailyAccumulation"));
						payoutLimitId.put("LimitCode",resultHM.get("LimitCode")== null ? "" : resultHM.get("LimitCode"));
						payoutLimitId.put("DaysAccumulation",resultHM.get("DaysAccumulation")== null ? "" : resultHM.get("DaysAccumulation"));
						payoutLimitId.put("LimitDate",resultHM.get("LimitDate")== null ? "" : resultHM.get("LimitDate"));
						
						payoutLimitList.add(payoutLimitId);
					}
				} 
				catch (JSONException t) 
				{
					Logger.log("Error while calling parse ", "Receiver.java", "transfastPayoutLimitCatalogs", t, Logger.CRITICAL, transfastReqDto.getGroupId());
				}
				
				stateListRespDTO.setHasNext("0");
				stateListRespDTO.setResponseData(payoutLimitList);
				stateListRespDTO.setStatus("S");
				stateListRespDTO.setMessage("Success");
			}
			else
			{
				stateListRespDTO.setErrorCode("4003");
				stateListRespDTO.setErrorMessage(businessError + " " +dataValidationError);
				stateListRespDTO.setStatus("F");
			}
		}
		else
		{
			stateListRespDTO.setErrorCode("4005");
			stateListRespDTO.setErrorMessage("Getting Blank Response From Transfast");
			stateListRespDTO.setStatus("F");
		}
		
		return stateListRespDTO;
	}
	
	public UserDataListResponseDTO getTransfastAccountTypes(TransfastCatalogRequestDTO transfastReqDto) throws Throwable{
		
		UserDataListResponseDTO stateListRespDTO = new UserDataListResponseDTO();
		CountryController cntCntrl = new CountryController();
		TransFastIntegrations tfInt=new TransFastIntegrations();
		ArrayList<Map<String,String>> accountTypeList= new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		stateListRespDTO.setRequestId(transfastReqDto.getRequestId());
		stateListRespDTO.setResponseType(transfastReqDto.getRequestType());
		stateListRespDTO.setGroupId(transfastReqDto.getGroupId());
		stateListRespDTO.setResponseId(transfastReqDto.getRemitRequestId());
		
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(transfastReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(transfastReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(transfastReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(transfastReqDto.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode());
		siteValidation.checkSpaceValueEntered("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode());
		siteValidation.checkStringValue("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode());
		siteValidation.validateLength("sendCountryCode", "label.common.sendCountryCode", transfastReqDto.getSendCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode());
		siteValidation.checkSpaceValueEntered("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode());
		siteValidation.checkStringValue("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode());
		siteValidation.validateLength("recvCountryCode", "label.common.recvCountryCode", transfastReqDto.getRecvCountryCode(), 2 ,2);
				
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "Receiver.java", "SiteValidation", null, Logger.WARNING, transfastReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+transfastReqDto.getGroupId(), SQLRepository.getDBLanguage(transfastReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		ArrayList stateData = new ArrayList();
		HashMap<String, String> receiverIdData = new HashMap<>();
		String businessError="",dataValidationError="",accountTypes="";
		
		stateData.add(transfastReqDto.getGroupId() == null ? ""  : transfastReqDto.getGroupId());
		stateData.add(transfastReqDto.getSendCountryCode() == null ? ""  : transfastReqDto.getSendCountryCode());
		stateData.add(transfastReqDto.getRecvCountryCode() == null ? ""  : transfastReqDto.getRecvCountryCode());
		
		try
		{
			receiverIdData  = tfInt.getTransfastAccountTypes(stateData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getTransfastReceiveCurrencies()  ", "Receiver.java","transfastAccountTypeCatalogs", t, Logger.CRITICAL, transfastReqDto.getGroupId());
		}
		
		if(receiverIdData != null && receiverIdData.size() > 0)
		{	
			businessError 		= receiverIdData.get("businessError") == null ? "" : receiverIdData.get("businessError");
			dataValidationError = receiverIdData.get("dataValidationError") == null ? "" : receiverIdData.get("dataValidationError");
			accountTypes 		= receiverIdData.get("AccountTypes") == null ? "" : receiverIdData.get("AccountTypes");
			
			
			Logger.log("accountTypes results: : " + accountTypes+",Errors:"+businessError+""+dataValidationError, "Receiver.java", "transfastAccountTypeCatalogs", null, Logger.INFO, transfastReqDto.getGroupId());

			if (!"".equals(accountTypes))
			{
				TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
				try 
				{
					JSONArray ary = new JSONArray(accountTypes);
											
					for (int i = 0; i < ary.length(); i++) 
					{
						JSONObject jsonobject = ary.getJSONObject(i);
						
						ArrayList<String> reqData = new ArrayList<String>();
						
						reqData.add(jsonobject.toString());
					
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
									
						Logger.log("parsed  account Type map : " + resultHM, "Receiver.java", "transfastAccountTypeCatalogs", null, Logger.INFO,transfastReqDto.getGroupId());
						
						ArrayList txnData = new ArrayList();
						
						Map<String, String>  accountTypeId = new HashMap<String, String>();
						
						accountTypeId.put("Id", resultHM.get("Id")== null ? "" : resultHM.get("Id"));
						accountTypeId.put("Name",resultHM.get("Name")== null ? "" : resultHM.get("Name"));
						
						accountTypeList.add(accountTypeId);
					}
				} 
				catch (JSONException t) 
				{
					Logger.log("Error while calling parse ", "Receiver.java", "transfastAccountTypeCatalogs", t, Logger.CRITICAL, transfastReqDto.getGroupId());
				}
				
				stateListRespDTO.setHasNext("0");
				stateListRespDTO.setResponseData(accountTypeList);
				stateListRespDTO.setStatus("S");
				stateListRespDTO.setMessage("Success");
			}
			else
			{
				stateListRespDTO.setErrorCode("4003");
				stateListRespDTO.setErrorMessage(businessError + " " +dataValidationError);
				stateListRespDTO.setStatus("F");
			}
		}
		else
		{
			stateListRespDTO.setErrorCode("4005");
			stateListRespDTO.setErrorMessage("Getting Blank Response From Transfast");
			stateListRespDTO.setStatus("F");
		}
		
		return stateListRespDTO;
	}
public YodleeResponseDTO getYodleeVeriLinkV2(YodleeRequestDTO yodleeRequestDTO) throws SiteValidationException {
		
		YodleeResponseDTO yodleeRespDTO = new YodleeResponseDTO();
		
		ArrayList<Map<String,String>> yodleeData = new ArrayList<>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(yodleeRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(yodleeRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(yodleeRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(yodleeRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", yodleeRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", yodleeRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "userId", yodleeRequestDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", yodleeRequestDTO.getAchAccId());
		siteValidation.checkSpaceValueEntered("achAccId", "achAccId", yodleeRequestDTO.getAchAccId());
		siteValidation.checkNumberValue("achAccId", "achAccId", yodleeRequestDTO.getAchAccId());
		siteValidation.validateLength("achAccId", "achAccId", yodleeRequestDTO.getAchAccId(), 1 ,10);
			
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(yodleeRequestDTO.getGroupId());            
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, yodleeRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+yodleeRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		yodleeRespDTO.setRequestId(yodleeRequestDTO.getRequestId());
		yodleeRespDTO.setResponseType(yodleeRequestDTO.getRequestType());
		yodleeRespDTO.setGroupId(yodleeRequestDTO.getGroupId());
		yodleeRespDTO.setResponseId(yodleeRequestDTO.getRemitRequestId());
		
		//String yodleeUrl = "https://axisbankstagerest.yodlee.com/services/srest/axisbank/v1.0/jsonsdk/TransferAccountManagement/removeTransferAccount?cobSessionToken=09272016_0:39af67b1828a8ca522ab80d162c605b01f74094db4f670195b0cf9924ae5cac0566c2c766f1ba97f3b23136401f5834654b95a259b861cf1a70155d01107f9ae&transferAccountId=11382508&userSessionToken=09272016_0:70bf99ca6be148db54e2071f3dfd78e9fca05b5f5e0de02f73a28aff25c5f7ecf205eb3a5f5c6d59decac9988ae419b2c41686c3b27160e0a45b2f452c951886", status = "S";
		//String yodleeUrl = "https://finapp.icicibankm2istage.yodlee.com/authenticate/iciciiav/app=10003620&redirectReq=true&rsession=09122014_0%3A2e645116cf06255e61e3f33ed6722bc83e065c0dec9c29ea59a01c618f7215022ef6f7c9bd8e3d73a96eff1deda32dc5e6837c107538e989e6a1a3408cf736d3&extraParams=callback%3Dhttps%3A%2F%2Fqaone.remit.in%2Fsecure%2Fadmin%2Ft%2FyodleeCallBack.jsp&token=a699833274c62a12cdf69ff1202bedc8b17e65f51f1a630deaac3448b37902e7";
		//String status = "S";
		//String yodleeResponse = status + "~" + yodleeUrl;
		
		Logger.log("Yodlee yodleeRequestDTO.getAchAccId() : " + yodleeRequestDTO.getAchAccId(), "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());
		
		//1.check YodleeAttemptCount
		YodleeUtil yodUtil = new YodleeUtil();
		ArrayList yodResponse = new ArrayList();
		YodleeIntegrationsController yodIntgCntrl = new YodleeIntegrationsController();
		int attemptCount = 1;
		
		try
		{
			attemptCount = yodIntgCntrl.getTxnYodleeAttemptCount(yodleeRequestDTO.getGroupId(), yodleeRequestDTO.getUserId(), yodleeRequestDTO.getAchAccId());
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in calling getTxnYodleeAttemptCount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
		}
		
		//2. get fastlinkURL and callbackURL
		HashMap<String,String> propMap = new HashMap<String,String>();
		String apiName				= "YODLEE_INTEGRATION";
		APIHandler api = new APIHandler(yodleeRequestDTO.getGroupId(), apiName);
		String fastlinkURL="",callbackURL="";
		
		try
		{
			propMap = yodIntgCntrl.getApiPropDetails(api.getGroupId(),apiName);
		}
		catch(Throwable t)
		{	
			Logger.log( apiName+ " Error in getApiPropDetails() ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
		}
		
		if(null != propMap && propMap.size() > 0)
		{
			fastlinkURL 	= propMap.get("FASTLINK_URL") == null ? "" : propMap.get("FASTLINK_URL");
			callbackURL 	= propMap.get("CALLBACK_URL") == null ? "" : propMap.get("CALLBACK_URL");
		}
		else
		{
			Logger.log("YODLEE_INTEGRATION url not found :"+yodleeRequestDTO.getUserId(), "API_Account.java", "AccountEP", null, Logger.DEBUG, yodleeRequestDTO.getGroupId());
		}
		
		Logger.log(" fastlinkURL : " + yodleeRequestDTO.getUserId()+"- "+fastlinkURL , "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());
		Logger.log(" callbackURL : " + yodleeRequestDTO.getUserId()+"- "+callbackURL, "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());

		//3. get ProviderId
		String accProviderId="DUMMY";
		
		
		Logger.log(" accProviderId : " + yodleeRequestDTO.getUserId()+"- "+accProviderId , "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());

		//4.get auth token :Call integration - generate token 
		String authToken="";

		if (null !=accProviderId && !"".equals(accProviderId) && null !=fastlinkURL && !"".equals(fastlinkURL) && null !=callbackURL && !"".equals(callbackURL) )
		{
			YodleeIntegration ydObj= new YodleeIntegration();
			try
			{
				authToken = ydObj.generateUserToken(yodleeRequestDTO.getGroupId(),yodleeRequestDTO.getUserId(),yodleeRequestDTO.getAchAccId());
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
			}
			
			Logger.log(" authToken : " + yodleeRequestDTO.getUserId()+"- "+authToken , "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());
		}
		
		//5. insert token,userid,achid,fastlink,callback,providerId in table and insert id pass as the yodleeId
		if (null != authToken && !"".equals(authToken))
		{
			int insertYodDtls=-1;
			
			ArrayList yodleeDtls = new ArrayList();
			
			yodleeDtls.add(yodleeRequestDTO.getGroupId());
			yodleeDtls.add(yodleeRequestDTO.getUserId());
			yodleeDtls.add(yodleeRequestDTO.getAchAccId());
			yodleeDtls.add(authToken);
			yodleeDtls.add(accProviderId);
			yodleeDtls.add(fastlinkURL);
			yodleeDtls.add(callbackURL);
			yodleeDtls.add(""+attemptCount);
			yodleeDtls.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));	//8

			
			try
			{
				insertYodDtls = yodIntgCntrl.insertYodleeDtls(yodleeDtls);
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in insertYodleeDtls() ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
			}
			
			Logger.log(" insertYodDtls : " + yodleeRequestDTO.getUserId()+": "+insertYodDtls , "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());

			
			if(insertYodDtls>0)
			{
				yodleeRespDTO.setYodleeUrl(fastlinkURL);
				yodleeRespDTO.setProviderId(accProviderId);
				yodleeRespDTO.setAccessToken(authToken);
				yodleeRespDTO.setCallbackUrl(callbackURL);
				yodleeRespDTO.setYodleeId(""+insertYodDtls);
				yodleeRespDTO.setStatus("S");
				yodleeRespDTO.setMessage("Success");
				yodleeRespDTO.setAttemptCount("" + attemptCount);
			}
			else
			{
				yodleeRespDTO.setErrorCode("4003");
				yodleeRespDTO.setErrorMessage("Failed to Generate Token");
				yodleeRespDTO.setStatus("F");
			}
		}
		else
		{
			yodleeRespDTO.setErrorCode("4003");
			yodleeRespDTO.setErrorMessage("Failed to Generate Token");
			yodleeRespDTO.setStatus("F");
		}
		return yodleeRespDTO;
	}

public RemitAPIResponseDTO updateYodlleCallbackResponseV2(YodleeCallbackRequestDTO requestDto) throws Throwable{
	
	RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
	com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
	com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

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
	siteValidation.checkSpaceValueEntered("userId", "userId", requestDto.getUserId());
	siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
	
	siteValidation.checkMandatoryTxtbox("yodleeId", "yodleeId", requestDto.getYodleeId());
	siteValidation.checkSpaceValueEntered("yodleeId", "yodleeId", requestDto.getYodleeId());
	siteValidation.checkNumberValue("yodleeId", "yodleeId", requestDto.getYodleeId());
	siteValidation.validateLength("yodleeId", "yodleeId", requestDto.getYodleeId(), 1 ,10);
	
	siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", requestDto.getAchAccId());
	siteValidation.checkSpaceValueEntered("achAccId", "achAccId", requestDto.getAchAccId());
	siteValidation.checkNumberValue("achAccId", "achAccId", requestDto.getAchAccId());
	siteValidation.validateLength("achAccId", "achAccId", requestDto.getAchAccId(), 1 ,10);
	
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
	//1. base64 Decoding 
	String decodeCallback="";	
			
	com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
	try
	{
		decodeCallback = base64.decodeString(requestDto.getCallBackResponse());
	}
	catch(Throwable t)
	{
		Logger.log("4003 Error in decodeString ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
	}
	Logger.log(" base64.decodeString callback: " + requestDto.getUserId()+": YodleeId: "+requestDto.getYodleeId() +"decodeCallback:"+decodeCallback , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());

	
	YodleeIntegrationsController yodIntgCntrl = new YodleeIntegrationsController();
	YodleeIntegration ydObj= new YodleeIntegration();
	String accountNumber="", yodleeAcctName="",verificationStatus="",accountType="",balenceAmount="",rountingNumber="",accountStatus="",acctDtlsApiStatus="";
	String isNameMatched="N";
	double actualMatchPercentage = 0.0;

	//get getACHAccountDetail
	ArrayList achAcctRes = new ArrayList();
	String accHolder="", routingNo="", accNo="";
	
	try
	{
		achAcctRes  = accCntrl.getACHAccountDetail(requestDto.getGroupId(),requestDto.getUserId(),requestDto.getAchAccId());
	}
	catch(Throwable t)
	{
		Logger.log("4003 Error in updateYodleeRequestResponse ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
	}
	Logger.log(" getACHAccountDetail userId: " + requestDto.getUserId()+",YodleeId: "+requestDto.getYodleeId() +",getACHAccountDetail:"+achAcctRes.size() , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
	
	if (null !=achAcctRes && achAcctRes.size()>0)
	{
		String [] temp	= (String [])achAcctRes.get(0);
		
		accHolder 	= temp[2] == null ? "" : temp[2];
		routingNo 	= temp[4] == null ? "" : temp[4];
		accNo 	 	= temp[5] == null ? "" : temp[5].trim();
	}
	Logger.log(" getACHAccountDetail userId: " + requestDto.getUserId()+",YodleeId: "+requestDto.getYodleeId() +",routingNo:"+routingNo , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());

	//2. parse call back response & update
	int result = -1;
	String isVerAcctsCalled="N",isAcctDtlsCalled="N",custProAccId="";
	
	if(null != decodeCallback && !"".equals(decodeCallback))
	{
		try 
		{
			JSONArray ary = new JSONArray(decodeCallback);
										
			for (int i = 0; i < ary.length(); i++) 
			{
				JSONObject jsonobject = ary.getJSONObject(i);
				
				String status				= jsonobject.getString("status");
				String additionalStatus		= jsonobject.getString("additionalStatus");
				Boolean isAlreadyVerified	= jsonobject.getBoolean("isAlreadyVerified");
				String accountId			= jsonobject.getString("accountId");
				String providerAccountId	= jsonobject.getString("providerAccountId");
				String providerName			= jsonobject.getString("providerName");
				int providerId				= jsonobject.getInt("providerId");
				
				Logger.log(" Callback Parse : "+i+")" + requestDto.getUserId()+",yodleeId-"+requestDto.getYodleeId()+",accountId-"+accountId+",providerAccountId-"+ providerAccountId+",status-"+status, "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());

				
				if (custProAccId.equalsIgnoreCase(providerAccountId)) //check duplicate providerAccountId to avoid calling verified accout integration twice
				{
					Logger.log(" Duplicate Provider Acct Id Parse : "+i+")" + requestDto.getUserId()+",yodleeId-"+requestDto.getYodleeId()+",providerAccountId-"+providerAccountId+",providerAccountId-"+ providerAccountId+",status-"+status, "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());

					continue;
				}
				
				if (null !=accountId && !"".equalsIgnoreCase(accountId) && null !=providerAccountId && !"".equalsIgnoreCase(providerAccountId))
				{
					//call verified Accounts API
					HashMap<String, String> respVerifiedAcc = new HashMap<String, String>();
					ArrayList tokenReq = new ArrayList();
					
					tokenReq.add(requestDto.getGroupId());
					tokenReq.add(requestDto.getUserId());
					tokenReq.add(requestDto.getAchAccId());
					tokenReq.add(providerAccountId);
					
					try
					{
						respVerifiedAcc = ydObj.getVerifiedAccounts(tokenReq);
					}
					catch(Throwable t)
					{	
						Logger.log( "Error in getVerifiedAccounts ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					Logger.log(" Verified Acc Dtls : "+i+")" + requestDto.getUserId() +"- "+respVerifiedAcc , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());

					String accountState="",verifiedAccount="",verAccApiStatus="";
					
					if (null!= respVerifiedAcc && respVerifiedAcc.size()>0)
					{
						isVerAcctsCalled	= "Y";
						custProAccId		= providerAccountId;
						verAccApiStatus 	= respVerifiedAcc.get("status") == null ? ""  : respVerifiedAcc.get("status").trim();
						accountState 		= respVerifiedAcc.get("accountState") == null ? ""  : respVerifiedAcc.get("accountState").trim();
						verifiedAccount 	= respVerifiedAcc.get("verifiedAccount") == null ? ""  : respVerifiedAcc.get("verifiedAccount").trim();

						Logger.log("verifiedAccount :"+verifiedAccount , "API_Account.java", "AccountEP", null, Logger.INFO, requestDto.getGroupId());
					}
					Logger.log("getVerifiedAccounts API Status :"+verAccApiStatus+","+accountState , "API_Account.java", "AccountEP", null, Logger.INFO, requestDto.getGroupId());

					if (null != verifiedAccount && !"".equals(verifiedAccount))
					{
						JSONArray ary1 = new JSONArray(verifiedAccount);
						
						for (int j = 0; j < ary1.length(); j++) 
						{
							JSONObject jsonobject1 = ary1.getJSONObject(j);
							
							accountNumber		= jsonobject1.getString("accountNumber").trim();
							//yodleeAcctName			= jsonobject1.getString("accountName");
							verificationStatus	= jsonobject1.getString("verificationStatus");
							accountType			= jsonobject1.getString("accountType");
							
							Logger.log("Parse accountNumber :"+accountNumber+"DB Account Number,"+accNo , "API_Account.java", "AccountEP", null, Logger.INFO, requestDto.getGroupId());

							if (null != accountNumber && !"".equals(accountNumber))
							{
								boolean acctMatchFlag=false;
								
								if (accountNumber.contains("x"))
								{
									acctMatchFlag=accountNumber.substring(accountNumber.length() - 4).equals(accNo.substring(accNo.length() - 4));
								}
								else
								{
									acctMatchFlag=accountNumber.equals(accNo);
								}
								
								if (acctMatchFlag)
								{
									Logger.log("accountNumber Matched :"+accountNumber+","+accNo , "API_Account.java", "AccountEP", null, Logger.INFO, requestDto.getGroupId());
									//call account Details API
									HashMap<String, String> respAccDtls = new HashMap<String, String>();
									if (null !=accountId && !"".equals(accountId))
									{
										isAcctDtlsCalled = "Y";
										tokenReq = new ArrayList();
										
										tokenReq.add(requestDto.getGroupId());
										tokenReq.add(requestDto.getUserId());
										tokenReq.add(requestDto.getAchAccId());
										tokenReq.add(accountId);
										
										try
										{
											respAccDtls = ydObj.getAccountDetails(tokenReq);
										}
										catch(Throwable t)
										{	
											Logger.log( "Error in getVerifiedAccounts ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
										}
										Logger.log(" Account Dtls : " + requestDto.getUserId()+"- "+respAccDtls , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
									}
									if (null!= respAccDtls && respAccDtls.size()>0)
									{
										acctDtlsApiStatus 	= respAccDtls.get("status") == null ? ""  : respAccDtls.get("status").trim();
										accountStatus 		= respAccDtls.get("accountStatus") == null ? ""  : respAccDtls.get("accountStatus").trim();
										balenceAmount 		= respAccDtls.get("balenceAmount") == null ? ""  : respAccDtls.get("balenceAmount").trim();
										rountingNumber 		= respAccDtls.get("routingNumber") == null ? ""  : respAccDtls.get("routingNumber").trim();
										yodleeAcctName 		= respAccDtls.get("accountName") == null ? ""  : respAccDtls.get("accountName").trim();
										
										Logger.log("accountStatus : " + requestDto.getUserId()+",accountStatus:"+accountStatus+",rountingNumber:"+rountingNumber+",balenceAmount:"+balenceAmount , "API_Account.java", "AccountEP", null, Logger.INFO, requestDto.getGroupId());
									}
									
									if (null !=yodleeAcctName && !"".equalsIgnoreCase(yodleeAcctName))
									{
										double defMatchPercentage  = 0.0;
										
										GroupController grpCntrl 	= new GroupController();
										try 
										{
											defMatchPercentage = grpCntrl.getNameMatchPercentage(requestDto.getGroupId());
										}
										catch(Throwable t)
										{	
											Logger.log( "Error in getNameMatchPercentage() for groupId ", "API_Account.java", "AccountEP", t, Logger.CRITICAL,requestDto.getGroupId());
										}
										
										Logger.log("Define Match Percentage for group : "+defMatchPercentage , "API_Account.java", "AccountEP", null, Logger.INFO,requestDto.getGroupId());

										if(defMatchPercentage <= 100)
										{
											try 
											{
												actualMatchPercentage = NameMatch.getMaxPercentMatch(accHolder,yodleeAcctName);
											}
											catch(Throwable t)
											{	
												Logger.log( "4003 Error in getMaxPercentMatch()  ", "API_Account.java", "AccountEP", t, Logger.CRITICAL,requestDto.getGroupId());
											}
											
											Logger.log("Actual Match Percentage between "+accHolder+" & "+yodleeAcctName +" is "+actualMatchPercentage  , "API_Account.java", "AccountEP", null, Logger.INFO,requestDto.getGroupId());

											if (actualMatchPercentage>=defMatchPercentage)
											{
												isNameMatched = "Y";
											}
										}
									}
									
									break;
								}
								else
								{
									accountNumber="";yodleeAcctName="";verificationStatus="";accountType="";
									continue;
								}
							}
						}
					}
				}
			}
		} 
		catch (JSONException t) 
		{
			Logger.log("Error while calling parse callback", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", t, Logger.CRITICAL, requestDto.getGroupId());
		}
	}
	else
	{
		Logger.log(" decodeCallback is blank for userId: " + requestDto.getUserId()+",YodleeId: "+requestDto.getYodleeId() +",decodeCallback:"+decodeCallback , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
	}
	//1.1 update call back response flag
	int updateFlag=-1;
	ArrayList reqData =new ArrayList();
		
	if (null != decodeCallback && !"".equals(decodeCallback))
	{
		reqData.add(requestDto.getGroupId() == null ? "" :requestDto.getGroupId());		//0
		reqData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); 		//1
		reqData.add(requestDto.getAchAccId() == null ? "" :requestDto.getAchAccId());	//2
		reqData.add(requestDto.getYodleeId() == null ? "" :requestDto.getYodleeId());	//3
		reqData.add(decodeCallback); //4
		reqData.add("Y"); //5
		reqData.add(accountNumber); //6
		reqData.add(yodleeAcctName); //7
		reqData.add(verificationStatus); //8
		reqData.add(accountType); //9
		reqData.add(accountStatus); //10
		reqData.add(balenceAmount); //11
		reqData.add(rountingNumber); //12
		reqData.add(isVerAcctsCalled); //13
		reqData.add(isAcctDtlsCalled); //14
		reqData.add(isNameMatched); //15
		reqData.add(""+actualMatchPercentage); //16
		reqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));	//15

		try
		{
			updateFlag  = yodIntgCntrl.updateYodleeCallbackResponseDtls(reqData);
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in updateYodleeRequestResponse ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		Logger.log(" updateFlag userId: " + requestDto.getUserId()+": YodleeId: "+requestDto.getYodleeId() +",updateFlag:"+updateFlag , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());

		int updAccStatusFlag=-1;
		
		if("ACTIVE".equalsIgnoreCase(accountStatus)) 
		{
			ArrayList updAcctStatusReq = new ArrayList<>();
			updAcctStatusReq.add(requestDto.getGroupId() == null ? "" :requestDto.getGroupId());		//0
			updAcctStatusReq.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); 		//1
			updAcctStatusReq.add(requestDto.getAchAccId() == null ? "" :requestDto.getAchAccId());	
			updAcctStatusReq.add("R");	
			
			try
			{
				updAccStatusFlag= accCntrl.updateACHRecordStatus(updAcctStatusReq);
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in updateYodleeRequestResponse ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log(" updateACHRecordStatus userId: " + requestDto.getUserId()+": YodleeId: "+requestDto.getYodleeId() +",updAccStatusFlag:"+updAccStatusFlag , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
		}
		if(updateFlag == -1)
		{
			remitAPIRespDTO.setErrorCode("4005");
			remitAPIRespDTO.setErrorMessage("Record Modification Failed");
			remitAPIRespDTO.setStatus("F");
		}
		else
		{
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setMessage("Record Modified Successfully");
		}
			
	}

	return remitAPIRespDTO;
	}

	public UserDataListResponseDTO getProviderList(UserDataListRequestDTO UserDataListRequestDTO)throws Throwable 
	{
		UserDataListResponseDTO UserDataListResponseDTO = new UserDataListResponseDTO();
		com.api.remitGuru.web.controller.YodleeIntegrationsController yodIntgCntrl = new com.api.remitGuru.web.controller.YodleeIntegrationsController();
		ArrayList<Map<String, String>> errorMapList = new ArrayList<>();
		ArrayList<String[]> result = new ArrayList<String[]>();
	
		UserDataListResponseDTO.setRequestId(UserDataListRequestDTO.getRequestId());
		UserDataListResponseDTO.setResponseType(UserDataListRequestDTO.getRequestType());
		UserDataListResponseDTO.setGroupId(UserDataListRequestDTO.getGroupId());
		UserDataListResponseDTO.setResponseId(UserDataListRequestDTO.getRemitRequestId());
	
		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(UserDataListRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(UserDataListRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(UserDataListRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(UserDataListRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("countryCode", "countryCode", UserDataListRequestDTO.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "countryCode", UserDataListRequestDTO.getCountryCode());
	
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> providerList = new ArrayList<>();
	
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
	
				providerList.add(errorData);
			}
	
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_ErrorDetails.java","SiteValidation", null, Logger.WARNING, UserDataListResponseDTO.getGroupId());
	
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
			EnvProperties.getMessage("message.sitevalidation.fail_" + UserDataListRequestDTO.getGroupId(),SQLRepository.getDBLanguage(UserDataListResponseDTO.getGroupId())));
			siteValidationRespDTO.setErrorList(providerList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		try
		{	
			result = yodIntgCntrl.getProviderList(UserDataListRequestDTO.getGroupId(),UserDataListRequestDTO.getCountryCode(),UserDataListRequestDTO.getKeyword());		
			
			Logger.log("2083 Error in getting ProviderListDetails : " + UserDataListRequestDTO,"Account.java", "AccountEP", null, Logger.ERROR,UserDataListRequestDTO.getGroupId().toUpperCase());
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in getProviderList()  ", "Account.java", "AccountEP", t,Logger.CRITICAL, UserDataListRequestDTO.getGroupId());
		}
	
		Logger.log("getProviderList()  "+result.size(), "Account.java", "AccountEP", null,Logger.INFO, UserDataListRequestDTO.getGroupId());
	
		if (result != null && result.size() > 0)
		{
			for (int i = 0; i < result.size(); i++)
			{
				String[] temp = (String[]) result.get(i);
	
				Map<String, String> resData = new HashMap<String, String>();
				
				resData.put("providerId", temp[0]);
				resData.put("bankName", temp[1]);
				//resData.put("status", temp[2]);
				resData.put("countryCode", temp[3]);
				//resData.put("priority", temp[4]);
				resData.put("loginUrl", temp[5]);
				resData.put("baseUrl", temp[6]);
				resData.put("favicon", temp[7]);
				resData.put("logo", temp[8]);
				//resData.put("isactive", temp[9]);
				resData.put("displayOrder", temp[10]);
				resData.put("last4digitFlag", temp[11]);
				//resData.put("retryAttApplicable", temp[12]);
				resData.put("maxRetryAttempt", temp[13]);
							
				providerList.add(resData);
			}
	
			UserDataListResponseDTO.setHasNext("0");
			UserDataListResponseDTO.setResponseData(providerList);
			UserDataListResponseDTO.setStatus("S");
			UserDataListResponseDTO.setMessage("Success");
		}
		else
		{
			UserDataListResponseDTO.setErrorCode("4003");
			UserDataListResponseDTO.setErrorMessage("No Records Found");
			UserDataListResponseDTO.setStatus("F");
		}
	
		return UserDataListResponseDTO;
	}


	public YodleeResponseDTO getYodleeVeriLinkV3(YodleeRequestDTO yodleeRequestDTO) throws Throwable{
		
		YodleeResponseDTO yodleeRespDTO = new YodleeResponseDTO();
		
		ArrayList<Map<String,String>> yodleeData = new ArrayList<>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(yodleeRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(yodleeRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(yodleeRequestDTO.getGroupId());
		siteValidationRespDTO.setResponseId(yodleeRequestDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", yodleeRequestDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", yodleeRequestDTO.getUserId());
		siteValidation.checkNumberValue("userId", "userId", yodleeRequestDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("providerId", "providerId", yodleeRequestDTO.getProviderId());
		siteValidation.checkSpaceValueEntered("providerId", "providerId", yodleeRequestDTO.getProviderId());
		siteValidation.checkNumberValue("providerId", "providerId", yodleeRequestDTO.getProviderId());

		siteValidation.checkMandatoryTxtbox("bankName", "bankName", yodleeRequestDTO.getBankName());
		siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", yodleeRequestDTO.getBankName());
		siteValidation.validateBankName("bankName", "label.common.bankName", yodleeRequestDTO.getBankName());
		siteValidation.validateLength("bankName", "label.common.bankName", yodleeRequestDTO.getBankName(),1,100);
		
		siteValidation.checkMandatoryTxtbox("countryCode", "label.common.countryCode", yodleeRequestDTO.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "label.common.countryCode", yodleeRequestDTO.getCountryCode());
		siteValidation.checkStringValue("countryCode", "label.common.countryCode", yodleeRequestDTO.getCountryCode());
		siteValidation.validateLength("countryCode", "label.common.countryCode", yodleeRequestDTO.getCountryCode(), 2 ,2);
		
		siteValidation.checkMandatoryTxtbox("currencyCode", "label.common.currencyCode", yodleeRequestDTO.getCurrencyCode());
		siteValidation.checkSpaceValueEntered("currencyCode", "label.common.currencyCode", yodleeRequestDTO.getCurrencyCode());
		siteValidation.checkStringValue("currencyCode", "label.common.currencyCode", yodleeRequestDTO.getCurrencyCode());
		siteValidation.validateLength("currencyCode", "label.common.currencyCode", yodleeRequestDTO.getCurrencyCode(), 3 ,3);
		
		YodleeIntegrationsController yodIntgCntrl = new YodleeIntegrationsController();
		String accProviderId="",last4digitFlag="",accountNumber=null,bankName="";
		int attemptLimit=0;
		ArrayList<String[]> result = new ArrayList<String[]>();
				
		try
		{	
			result = yodIntgCntrl.getYodleeProviderDetails(yodleeRequestDTO.getGroupId(),yodleeRequestDTO.getCountryCode(),yodleeRequestDTO.getProviderId());		
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in getYodleeProviderDetails()  ", "Account.java", "AccountEP", t,Logger.CRITICAL, yodleeRequestDTO.getGroupId());
		}

		Logger.log("getYodleeProviderDetails()  "+result.size(), "Account.java", "AccountEP", null,Logger.INFO, yodleeRequestDTO.getGroupId());

		if (result != null && result.size() > 0)
		{
			String[] temp = (String[]) result.get(0);
					
			accProviderId 	= temp[0] == null ? "" :temp[0];
			last4digitFlag 	= temp[11] == null ? "" :temp[11];
			bankName 		= temp[1] == null ? "" :temp[1];
			attemptLimit 	= temp[13] == null ? 0 : Integer.parseInt(temp[13]) ;
		}
		
		if ("Y".equalsIgnoreCase(last4digitFlag))
		{
			siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", yodleeRequestDTO.getAccountNo());
			siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", yodleeRequestDTO.getAccountNo());
			siteValidation.checkNumericValue("accountNo", "label.common.accountNo", yodleeRequestDTO.getAccountNo());
		}
		
		/*
		siteValidation.checkMandatoryTxtbox("achAccId", "achAccId", yodleeRequestDTO.getAchAccId());
		siteValidation.checkSpaceValueEntered("achAccId", "achAccId", yodleeRequestDTO.getAchAccId());
		siteValidation.checkNumberValue("achAccId", "achAccId", yodleeRequestDTO.getAchAccId());
		siteValidation.validateLength("achAccId", "achAccId", yodleeRequestDTO.getAchAccId(), 1 ,10);
		*/	
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(yodleeRequestDTO.getGroupId());            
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, yodleeRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+yodleeRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		yodleeRespDTO.setRequestId(yodleeRequestDTO.getRequestId());
		yodleeRespDTO.setResponseType(yodleeRequestDTO.getRequestType());
		yodleeRespDTO.setGroupId(yodleeRequestDTO.getGroupId());
		yodleeRespDTO.setResponseId(yodleeRequestDTO.getRemitRequestId());
		
		Logger.log(" accProviderId : " + yodleeRequestDTO.getUserId()+"- "+accProviderId, "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());
		Logger.log(" last4digitFlag: " + yodleeRequestDTO.getUserId()+"- "+last4digitFlag, "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());
		Logger.log(" attemptLimit  : " + yodleeRequestDTO.getUserId()+"- "+attemptLimit, "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());

		//3.1 check YodleeAttemptCount
		YodleeUtil yodUtil = new YodleeUtil();
		ArrayList yodResponse = new ArrayList();
		int attemptCount = 1;
		
		try
		{
			attemptCount = yodIntgCntrl.getYodleeAcctVerAttemptCount(yodleeRequestDTO.getGroupId(), yodleeRequestDTO.getUserId(), yodleeRequestDTO.getProviderId());
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in calling getYodleeAcctVerAttemptCount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
		}
		Logger.log(" attemptCount : " + yodleeRequestDTO.getUserId()+"- "+accProviderId+",attemptCount:"+attemptCount , "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());

		if (attemptCount>=attemptLimit)
		{
			yodleeRespDTO.setErrorCode("4003");
			yodleeRespDTO.setErrorMessage("You have reached the maximum number of attempts");
			yodleeRespDTO.setStatus("F");
			return yodleeRespDTO;
		}
		
		//3.2 get fastlinkURL and callbackURL
		HashMap<String,String> propMap = new HashMap<String,String>();
		String apiName				= "YODLEE_INTEGRATION";
		APIHandler api = new APIHandler(yodleeRequestDTO.getGroupId(), apiName);
		String fastlinkURL="", callbackURL="",configName="";
		
		try
		{
			propMap = yodIntgCntrl.getApiPropDetails(api.getGroupId(),apiName);
		}
		catch(Throwable t)
		{	
			Logger.log( apiName+ " Error in getApiPropDetails() ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
		}
		
		if(null != propMap && propMap.size() > 0)
		{
			fastlinkURL 	= propMap.get("FASTLINK_URL") == null ? "" : propMap.get("FASTLINK_URL");
			callbackURL 	= propMap.get("CALLBACK_URL") == null ? "" : propMap.get("CALLBACK_URL");
			configName 		= propMap.get("CONFIG_NAME") == null ? "" : propMap.get("CONFIG_NAME");
		}
		else
		{
			Logger.log("YODLEE_INTEGRATION url not found :"+yodleeRequestDTO.getUserId(), "API_Account.java", "AccountEP", null, Logger.DEBUG, yodleeRequestDTO.getGroupId());
		}
		
		Logger.log(" fastlinkURL : " + yodleeRequestDTO.getUserId()+"- "+fastlinkURL , "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());
		Logger.log(" callbackURL : " + yodleeRequestDTO.getUserId()+"- "+callbackURL, "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());

		
		//4.get auth token :Call integration - generate token 
		String authToken="";
		if (null !=accProviderId && !"".equals(accProviderId))
		{
			YodleeIntegration ydObj= new YodleeIntegration();
			try
			{
				authToken = ydObj.generateUserToken(yodleeRequestDTO.getGroupId(),yodleeRequestDTO.getUserId(),accProviderId);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
			}
			
			Logger.log(" authToken : " + yodleeRequestDTO.getUserId()+"- "+authToken , "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());
		}
		else
		{
			yodleeRespDTO.setErrorCode("4003");
			yodleeRespDTO.setErrorMessage("Provider ID not found. Please check again");
			yodleeRespDTO.setStatus("F");
			return yodleeRespDTO;
		}
		
		//5. insert token,userid,achid,fastlink,callback,providerId in table and insert id pass as the yodleeId
		if (null != authToken && !"".equals(authToken))
		{
			int insertYodDtls=-1;
			attemptCount++;
			ArrayList yodleeDtls = new ArrayList();
			
			yodleeDtls.add(yodleeRequestDTO.getGroupId());
			yodleeDtls.add(yodleeRequestDTO.getUserId());
			yodleeDtls.add(yodleeRequestDTO.getAccountNo());
			yodleeDtls.add(authToken);
			yodleeDtls.add(accProviderId);
			yodleeDtls.add(fastlinkURL);
			yodleeDtls.add(callbackURL);
			yodleeDtls.add(""+attemptCount);
			yodleeDtls.add(yodleeRequestDTO.getCountryCode());
			yodleeDtls.add(yodleeRequestDTO.getCurrencyCode());
			yodleeDtls.add(bankName); //10
			yodleeDtls.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));	//11
			
			try
			{
				insertYodDtls = yodIntgCntrl.insertYodleeDtls(yodleeDtls);
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in insertYodleeDtls() ", "API_Account.java","AccountEP", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
			}
			
			Logger.log(" insertYodDtls : " + yodleeRequestDTO.getUserId()+": "+insertYodDtls , "API_Account.java","AccountEP", null, Logger.INFO, yodleeRequestDTO.getGroupId());

			
			if(insertYodDtls>0)
			{
				yodleeRespDTO.setYodleeUrl(fastlinkURL);
				yodleeRespDTO.setProviderId(accProviderId);
				yodleeRespDTO.setAccessToken(authToken);
				yodleeRespDTO.setCallbackUrl(callbackURL);
				yodleeRespDTO.setYodleeId(""+insertYodDtls);
				yodleeRespDTO.setStatus("S");
				yodleeRespDTO.setMessage("Success");
				yodleeRespDTO.setAttemptCount(""+attemptCount);
				yodleeRespDTO.setConfigName(configName);
			}
			else
			{
				yodleeRespDTO.setErrorCode("4003");
				yodleeRespDTO.setErrorMessage("Failed to generate token. Please try again later.");
				yodleeRespDTO.setStatus("F");
				return yodleeRespDTO;
			}
		}
		else
		{
			yodleeRespDTO.setErrorCode("4003");
			yodleeRespDTO.setErrorMessage("Failed to generate token. Please try again later.");
			yodleeRespDTO.setStatus("F");
		}
		return yodleeRespDTO;
	}

	public RemitAPIResponseDTO updateYodlleCallbackResponseV3(YodleeCallbackRequestDTO requestDto) throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		YodleeIntegrationsController yodIntgCntrl = new YodleeIntegrationsController();
		YodleeIntegration ydObj= new YodleeIntegration();
	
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
		siteValidation.checkSpaceValueEntered("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		
		siteValidation.checkMandatoryTxtbox("yodleeId", "yodleeId", requestDto.getYodleeId());
		siteValidation.checkSpaceValueEntered("yodleeId", "yodleeId", requestDto.getYodleeId());
		siteValidation.checkNumberValue("yodleeId", "yodleeId", requestDto.getYodleeId());
		siteValidation.validateLength("yodleeId", "yodleeId", requestDto.getYodleeId(), 1 ,10);
	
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
		//1. base64 Decoding 
		String decodeCallback="";	
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		try
		{
			decodeCallback = base64.decodeString(requestDto.getCallBackResponse());
		}
		catch(Throwable t)
		{
			Logger.log("4003 Error in decodeString ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		Logger.log(" base64.decodeString callback: " + requestDto.getUserId()+": YodleeId: "+requestDto.getYodleeId() +"decodeCallback:"+decodeCallback , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
	
		//check Yodlee Id in System
		String accProviderId="",countryCode="",enterAcctNumber="",currencyCode="",bankName="";
		int attemptLimit=0;
		ArrayList<String[]> resultProvDtls = new ArrayList<String[]>();
				
		try
		{	
			resultProvDtls = yodIntgCntrl.getYodleeIdDetails(requestDto.getGroupId(),requestDto.getUserId(),requestDto.getYodleeId());		
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in getYodleeProviderDetails()  ", "Account.java", "AccountEP", t,Logger.CRITICAL, requestDto.getGroupId());
		}
	
		Logger.log("getYodleeProviderDetails()  "+resultProvDtls.size(), "Account.java", "AccountEP", null,Logger.INFO, requestDto.getGroupId());
	
		if (resultProvDtls != null && resultProvDtls.size() > 0)
		{
			String[] temp = (String[]) resultProvDtls.get(0);
			accProviderId 	= temp[0] == null ? "" :temp[0];
			countryCode 	= temp[1] == null ? "" :temp[1];
			enterAcctNumber	= temp[2] == null ? "" :temp[2];
			currencyCode 	= temp[3] == null ? "" :temp[3];
			bankName	 	= temp[4] == null ? "" :temp[4];
		}
		else
		{
			remitAPIRespDTO.setErrorCode("4005");
			remitAPIRespDTO.setErrorMessage("Details not Found. Please check again");
			remitAPIRespDTO.setStatus("F");
			return remitAPIRespDTO;
		}
		
		// Find Customer Details like Name
		RGUserController rgUserCntrl= new RGUserController();
		String fullName="", loginId="";
		ArrayList senderResult = new ArrayList();
		try
		{
			senderResult  = rgUserCntrl.getSenderDetails(requestDto.getGroupId(), "", requestDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getSenderDetails()  ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
		}
	
		if(senderResult != null && senderResult.size() > 0)
		{	
			String [] temp	= (String [])senderResult.get(0);	
				
			loginId = temp[65] == null ? "" : temp[65];
				
			Integrations intg = new Integrations();
			
			fullName = intg.getFullName(temp[0] == null ? "" : temp[0], temp[1] == null ? "" : temp[1], temp[2] == null ? "" : temp[2], " ");
			
		}
	
		String accountNumber="", yodleeAcctName="",verificationStatus="",accountType="",balenceAmount="",rountingNumber="",accountStatus="",acctDtlsApiStatus="";
		String isNameMatched="N";
		double actualMatchPercentage = 0.0;
	
		//2. parse call back response & update
		int result = -1;
		String isVerAcctsCalled="N",isAcctDtlsCalled="N",custProAccId="",yodleeStatus = "";
		if(null != decodeCallback && !"".equals(decodeCallback))
		{
			try 
			{
				JSONArray ary = new JSONArray(decodeCallback);
											
				for (int i = 0; i < ary.length(); i++) 
				{
					JSONObject jsonobject = ary.getJSONObject(i);
					
					String status				= jsonobject.getString("status");
					String additionalStatus		= jsonobject.getString("additionalStatus");
					Boolean isAlreadyVerified	= jsonobject.getBoolean("isAlreadyVerified");
					String accountId			= jsonobject.getString("accountId");
					String providerAccountId	= jsonobject.getString("providerAccountId").trim();
					String providerName			= jsonobject.getString("providerName");
					int providerId				= jsonobject.getInt("providerId");
					
					Logger.log(" Callback Parse : "+i+")" + requestDto.getUserId()+",yodleeId-"+requestDto.getYodleeId()+",accountId-"+accountId+",providerAccountId-"+ providerAccountId+",status-"+status, "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
	
					if (custProAccId.equalsIgnoreCase(providerAccountId)) //check duplicate providerAccountId to avoid calling verified accout integration twice
					{
						Logger.log(" Duplicate Provider Acct Id Parse : "+i+")" + requestDto.getUserId()+",yodleeId-"+requestDto.getYodleeId()+",providerAccountId-"+providerAccountId+",providerAccountId-"+ providerAccountId+",status-"+status, "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
	
						continue;
					}
					
					yodleeStatus = status;
					
					if(!"SUCCESS".equals(status))
					{
						Logger.log(" Duplicate Provider Acct Id Parse : "+i+")" + requestDto.getUserId()+",yodleeId-"+requestDto.getYodleeId()+",providerAccountId-"+providerAccountId+",providerAccountId-"+ providerAccountId+",status-"+status, "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
						
						continue;
					}
					
					if (providerId != Integer.parseInt(accProviderId))
					{
						remitAPIRespDTO.setErrorCode("4005");
						remitAPIRespDTO.setErrorMessage("ProviderId not matched. Please check again");
						remitAPIRespDTO.setStatus("F");
						return remitAPIRespDTO;
					}
					
					if (null != accountId && !"".equalsIgnoreCase(accountId) && null !=providerAccountId && !"".equalsIgnoreCase(providerAccountId))
					{
						//call verified Accounts API
						HashMap<String, String> respVerifiedAcc = new HashMap<String, String>();
						ArrayList tokenReq = new ArrayList();
						
						tokenReq.add(requestDto.getGroupId());
						tokenReq.add(requestDto.getUserId());
						tokenReq.add(requestDto.getYodleeId());
						tokenReq.add(providerAccountId);
						
						try
						{
							respVerifiedAcc = ydObj.getVerifiedAccounts(tokenReq);
						}
						catch(Throwable t)
						{	
							Logger.log( "Error in getVerifiedAccounts ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						Logger.log(" Verified Acc Dtls : "+i+")" + requestDto.getUserId() +"- "+respVerifiedAcc , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
	
						String accountState="",verifiedAccount="",verAccApiStatus="";
						
						if (null!= respVerifiedAcc && respVerifiedAcc.size()>0)
						{
							isVerAcctsCalled	= "Y";
							custProAccId		= providerAccountId;
							verAccApiStatus 	= respVerifiedAcc.get("status") == null ? ""  : respVerifiedAcc.get("status").trim();
							accountState 		= respVerifiedAcc.get("accountState") == null ? ""  : respVerifiedAcc.get("accountState").trim();
							verifiedAccount 	= respVerifiedAcc.get("verifiedAccount") == null ? ""  : respVerifiedAcc.get("verifiedAccount").trim();
	
							Logger.log("verifiedAccount :"+verifiedAccount , "API_Account.java", "AccountEP", null, Logger.INFO, requestDto.getGroupId());
						}
						Logger.log("getVerifiedAccounts API Status :"+verAccApiStatus+","+accountState , "API_Account.java", "AccountEP", null, Logger.INFO, requestDto.getGroupId());
	
						if (null != verifiedAccount && !"".equals(verifiedAccount))
						{
							JSONArray ary1 = new JSONArray(verifiedAccount);
							
							for (int j = 0; j < ary1.length(); j++) 
							{
								JSONObject jsonobject1 = ary1.getJSONObject(j);
								
								accountId			= jsonobject1.getString("accountId") == null ? ""  : jsonobject1.getString("accountId").trim();
								accountNumber		= jsonobject1.getString("accountNumber").trim();
								verificationStatus	= jsonobject1.getString("verificationStatus");
								accountType			= jsonobject1.getString("accountType");
								
								if (null != enterAcctNumber && !"".equals(enterAcctNumber))
								{
									boolean acctMatchFlag=false;
									
									if (accountNumber.contains("x") || accountNumber.contains("X") || accountNumber.contains("*"))
									{
										acctMatchFlag=accountNumber.substring(accountNumber.length() - 4).equals(enterAcctNumber.substring(enterAcctNumber.length() - 4));
									}
									else
									{
										acctMatchFlag=accountNumber.equals(enterAcctNumber);
									}
									
									Logger.log("enterAcctNumber :"+ enterAcctNumber+ " accountNumber :"+accountNumber+" acctMatchFlag :" + acctMatchFlag, "API_Account.java", "AccountEP", null, Logger.INFO, requestDto.getGroupId());

									if(!acctMatchFlag)
									{
										continue;
									}
								}
								
								HashMap<String, String> respAccDtls = new HashMap<String, String>();
								if (null !=accountId && !"".equals(accountId))
								{
									isAcctDtlsCalled = "Y";
									tokenReq = new ArrayList();
									
									tokenReq.add(requestDto.getGroupId());
									tokenReq.add(requestDto.getUserId());
									tokenReq.add(requestDto.getYodleeId());
									tokenReq.add(accountId);
									
									try
									{
										respAccDtls = ydObj.getAccountDetails(tokenReq);
									}
									catch(Throwable t)
									{	
										Logger.log( "Error in getVerifiedAccounts ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
									}
									Logger.log(" Account Dtls : " + requestDto.getUserId()+"- "+respAccDtls , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
								}
								if (null!= respAccDtls && respAccDtls.size()>0)
								{
									acctDtlsApiStatus 	= respAccDtls.get("status") == null ? ""  : respAccDtls.get("status").trim();
									accountStatus 		= respAccDtls.get("accountStatus") == null ? ""  : respAccDtls.get("accountStatus").trim();
									balenceAmount 		= respAccDtls.get("balenceAmount") == null ? ""  : respAccDtls.get("balenceAmount").trim();
									rountingNumber 		= respAccDtls.get("routingNumber") == null ? ""  : respAccDtls.get("routingNumber").trim();
									yodleeAcctName 		= respAccDtls.get("accountName") == null ? ""  : respAccDtls.get("accountName").trim();
									
									Logger.log("accountStatus : " + requestDto.getUserId()+",accountStatus:"+accountStatus+",rountingNumber:"+rountingNumber+",balenceAmount:"+balenceAmount , "API_Account.java", "AccountEP", null, Logger.INFO, requestDto.getGroupId());
								}
	
								if (null !=yodleeAcctName && !"".equalsIgnoreCase(yodleeAcctName) && null !=fullName && !"".equalsIgnoreCase(fullName))
								{
									double defMatchPercentage  = 0.0;
									GroupController grpCntrl 	= new GroupController();
									
									try 
									{
										defMatchPercentage = grpCntrl.getNameMatchPercentage(requestDto.getGroupId());
									}
									catch(Throwable t)
									{	
										Logger.log( "Error in getNameMatchPercentage() for groupId ", "API_Account.java", "AccountEP", t, Logger.CRITICAL,requestDto.getGroupId());
									}
									
									Logger.log("Define Match Percentage for group : "+defMatchPercentage , "API_Account.java", "AccountEP", null, Logger.INFO,requestDto.getGroupId());
	
									if(defMatchPercentage <= 100)
									{
										try 
										{
											actualMatchPercentage = NameMatch.getMaxPercentMatch(fullName,yodleeAcctName);
										}
										catch(Throwable t)
										{	
											Logger.log( "4003 Error in getMaxPercentMatch()  ", "API_Account.java", "AccountEP", t, Logger.CRITICAL,requestDto.getGroupId());
										}
										
										Logger.log("Actual Match Percentage between "+fullName+" & "+yodleeAcctName +" is "+actualMatchPercentage  , "API_Account.java", "AccountEP", null, Logger.INFO,requestDto.getGroupId());
	
										if (actualMatchPercentage>=defMatchPercentage)
										{
											isNameMatched = "Y";
										}
									}
								}
							}
						}
					}
				}
			} 
			catch (JSONException t) 
			{
				Logger.log("Error while calling parse callback", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", t, Logger.CRITICAL, requestDto.getGroupId());
			}
		}
		else
		{
			Logger.log(" decodeCallback is blank for userId: " + requestDto.getUserId()+",YodleeId: "+requestDto.getYodleeId() +",decodeCallback:"+decodeCallback , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
		}
		//1.1 update call back response flag
		int updateFlag=-1;
		ArrayList reqData =new ArrayList();
			
		if (null != decodeCallback && !"".equals(decodeCallback))
		{
			reqData.add(requestDto.getGroupId() == null ? "" : requestDto.getGroupId()); 	//0
			reqData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); 		//1
			reqData.add("-7");	//2
			reqData.add(requestDto.getYodleeId() == null ? "" :requestDto.getYodleeId());	//3
			reqData.add(decodeCallback); //4
			reqData.add("Y"); //5
			reqData.add(accountNumber); //6
			reqData.add(yodleeAcctName); //7
			reqData.add(verificationStatus); //8
			reqData.add(accountType); //9
			reqData.add(accountStatus); //10
			reqData.add(balenceAmount); //11
			reqData.add(rountingNumber); //12
			reqData.add(isVerAcctsCalled); //13
			reqData.add(isAcctDtlsCalled); //14
			reqData.add(isNameMatched); //15
			reqData.add(""+actualMatchPercentage); //16
			reqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));	//15
	
			try
			{
				updateFlag  = yodIntgCntrl.updateYodleeCallbackResponseDtls(reqData);
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in updateYodleeRequestResponse ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log(" updateFlag userId: " + requestDto.getUserId()+": YodleeId: "+requestDto.getYodleeId() +",updateFlag:"+updateFlag , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
	
			int updAccStatusFlag=-1,achId = 0;
			
			if("ACTIVE".equalsIgnoreCase(accountStatus)  && "SUCCESS".equalsIgnoreCase(yodleeStatus) && updateFlag > 0) 
			{
				com.api.remitGuru.component.util.RGUtil rgUtil = new com.api.remitGuru.component.util.RGUtil();
				String nickname= ""+rgUtil.generateOtp(6);
				reqData = new ArrayList();
				
				reqData.add(requestDto.getGroupId());//0
				reqData.add(requestDto.getUserId());//1
				reqData.add(loginId); // 2
				reqData.add("2"); // 3
				reqData.add("SEND"); // 4
				reqData.add(fullName);//5
				reqData.add(bankName); // 6
				reqData.add(rountingNumber);//7
				if (null !=enterAcctNumber && !"".equalsIgnoreCase(enterAcctNumber))
				{
					reqData.add(enterAcctNumber);//8 customer entered account number
				}
				else
				{
					reqData.add(accountNumber);//8 yodlee account number
				}
				if ("CURRENT".equalsIgnoreCase(accountType))
				{
					reqData.add("C");//9
				}
				else
				{
					reqData.add("S");//9
				}
				reqData.add(countryCode);//10
				reqData.add(currencyCode);//11
				reqData.add("Y");//12
				reqData.add("");//13 getSSN
				reqData.add("YODLEE");//14
				reqData.add("");//15 getSin
				reqData.add(nickname);//16 nickname
				reqData.add("");//17 ViAmerica Token
				reqData.add("");//18 ViAmercia Account Id
				reqData.add("");//19 ViAmercia Id Payment
				reqData.add("");//20
	
				int[] addResult = new int[2];
				
				addResult[0] = -1;
				addResult[1] = -1;
						
				try
				{
					addResult  = accCntrl.addAccount(reqData);
				}
				catch(Throwable t)
				{
					Logger.log("4003 Error in addAchAccount ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
				}
					
				achId= addResult[1];
				
				Logger.log("addSenderACHAccount  addResult[0]:"+addResult[0] +" addResult[1] : " +addResult[1], "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
				
				if (achId>0)
				{
					ArrayList updAcctStatusReq = new ArrayList<>();
					updAcctStatusReq.add(requestDto.getGroupId() == null ? "" :requestDto.getGroupId());		//0
					updAcctStatusReq.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); 		//1
					updAcctStatusReq.add(""+achId);	
					
					if ("Y".equalsIgnoreCase(isNameMatched))
					{
						updAcctStatusReq.add("R");
					}
					else
					{
						updAcctStatusReq.add("P");
					}
						
					try
					{
						updAccStatusFlag= accCntrl.updateACHRecordStatus(updAcctStatusReq);
					}
					catch(Throwable t)
					{
						Logger.log("4003 Error in updateYodleeRequestResponse ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					Logger.log(" updateACHRecordStatus userId: " + requestDto.getUserId()+": YodleeId: "+requestDto.getYodleeId() +",updAccStatusFlag:"+updAccStatusFlag , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
				
					//update achId in yodleefastlinkDtls
					int updateAchIdFlag=-1;
					ArrayList updAchIdReq = new ArrayList<>();
					
					updAchIdReq.add(requestDto.getGroupId() == null ? "" : requestDto.getGroupId()); 	//0
					updAchIdReq.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); 		//1
					updAchIdReq.add(requestDto.getYodleeId() == null ? "" :requestDto.getYodleeId());	//3
					updAchIdReq.add(""+achId); //3
					updAchIdReq.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//4
					
					try
					{
						updateAchIdFlag  = yodIntgCntrl.updateAchIdAgaintsYodleeId(updAchIdReq);
					}
					catch(Throwable t)
					{
						Logger.log("4003 Error in updateAchIdAgaintsYodleeId ", "API_Account.java","AccountEP", t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					Logger.log(" updateAchIdFlag userId: " + requestDto.getUserId()+": YodleeId: "+requestDto.getYodleeId() +",updateFlag:"+updateAchIdFlag , "API_Account.java","AccountEP", null, Logger.INFO, requestDto.getGroupId());
					
					if("Y".equalsIgnoreCase(isNameMatched) && updAccStatusFlag > 0)
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId(requestDto.getGroupId());
						eh.setLoginId(requestDto.getUserId());
						eh.setUserId(requestDto.getUserId());
						eh.setSendAccountId(""+achId);
						eh.setEventName(Constants.YODLEE_ACC_ADD_MAIL);
						//eh.setSubject("ACH Account Added");
						eh.raiseEvent();
						
						//Send Registration SMS
						eh.setEventName(Constants.YODLEE_ACC_ADD_SMS);
						eh.raiseEvent();
					}
				}
			}
			else
			{
				remitAPIRespDTO.setErrorCode("4007");
				remitAPIRespDTO.setErrorMessage("Bank Account cannot be added online. Kindly click on continue to proceed with Offline / Sub Dollar process");
				remitAPIRespDTO.setStatus("F");
				return remitAPIRespDTO;
			}
			
			if(updAccStatusFlag == -1)
			{
				remitAPIRespDTO.setErrorCode("4005");
				remitAPIRespDTO.setErrorMessage("Bank Account cannot be added online. Kindly click on continue to proceed with Offline / Sub Dollar process");
				remitAPIRespDTO.setStatus("F");
			}
			else if(achId > 0 && "Y".equalsIgnoreCase(isNameMatched))
			{
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setMessage("Yodlee Account added and Verified Successfully");
			}
			else if(achId > 0 && "N".equalsIgnoreCase(isNameMatched))
			{
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setMessage("The account has been added and is currently under verification.");
			}
			else
			{
				remitAPIRespDTO.setStatus("S");
				remitAPIRespDTO.setMessage("Record Modified Successfully");
			}
		}
		else
		{
			remitAPIRespDTO.setErrorCode("4006");
			remitAPIRespDTO.setErrorMessage("invalid Callback response");
			remitAPIRespDTO.setStatus("F");
		}
		
		return remitAPIRespDTO;
	}
	
	public SenderAccountNumberRespDTO getSenderAccountBalance(SenderAccountNumberReqDTO senderAchAccAddReqDTO) throws Throwable {
		
		SenderAccountNumberRespDTO remitAPIRespDTO = new SenderAccountNumberRespDTO();
		com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
		com.api.remitGuru.web.controller.RGUserController rgUserCntrl = new com.api.remitGuru.web.controller.RGUserController();
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		//****************** Verify Data in requestHandlerDataObject ******************
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(senderAchAccAddReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(senderAchAccAddReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(senderAchAccAddReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(senderAchAccAddReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "label.common.userId", senderAchAccAddReqDTO.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId",senderAchAccAddReqDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId",senderAchAccAddReqDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("sendAccId", "sendAccId", senderAchAccAddReqDTO.getSendAccId());
		siteValidation.checkSpaceValueEntered("sendAccId", "sendAccId", senderAchAccAddReqDTO.getSendAccId());
		siteValidation.checkNumberValue("sendAccId", "sendAccId", senderAchAccAddReqDTO.getSendAccId());
		siteValidation.validateLength("sendAccId", "sendAccId", senderAchAccAddReqDTO.getSendAccId(), 1 ,10);
		
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(senderAchAccAddReqDTO.getGroupId());                         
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
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Account.java", "SiteValidation", null, Logger.WARNING, senderAchAccAddReqDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+senderAchAccAddReqDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		
		//****************** Verify Data in requestHandlerDataObject ******************
		
		remitAPIRespDTO.setRequestId(senderAchAccAddReqDTO.getRequestId());
		remitAPIRespDTO.setResponseType(senderAchAccAddReqDTO.getRequestType());
		remitAPIRespDTO.setGroupId(senderAchAccAddReqDTO.getGroupId());
		remitAPIRespDTO.setResponseId(senderAchAccAddReqDTO.getRemitRequestId());
		
		String recordToken = "",accNumber="",accBalance="",accBranchCode="";
		String apiStatus="";
		Integrations integrations = new Integrations();
		ArrayList<String> finalResponse = new ArrayList<String>();	
		
		try
		{
			result  = accCntrl.getSenderAccountData(senderAchAccAddReqDTO.getGroupId(), senderAchAccAddReqDTO.getUserId(), senderAchAccAddReqDTO.getSendAccId());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getSenderAccountData ", "API_Account.java","AccountEP", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
		}

		if(result != null && result.size() > 0)
		{
			String [] temp	= (String [])result.get(0);
				
			accNumber 		= temp[11] == null ? "" : temp[11];
			accBranchCode 	= temp[21] == null ? "" : temp[21];
		}
		else
		{
			remitAPIRespDTO.setErrorCode("4003");
			remitAPIRespDTO.setErrorMessage("No Record Found");
			remitAPIRespDTO.setStatus("F");
			return remitAPIRespDTO;
		}
		
		if ("DTBK".equalsIgnoreCase(senderAchAccAddReqDTO.getGroupId()) ||"DTBU".equalsIgnoreCase(senderAchAccAddReqDTO.getGroupId()) || "BCP".equalsIgnoreCase(senderAchAccAddReqDTO.getGroupId()) )
		{
			ArrayList dtbBalenceReq = new ArrayList<>();
			com.api.remitGuru.component.util.DTBIntegration dtbInt = new com.api.remitGuru.component.util.DTBIntegration();
			HashMap< String, String> dtbBalenceRes = new HashMap<>();
			
			dtbBalenceReq.add(senderAchAccAddReqDTO.getGroupId());
			dtbBalenceReq.add(senderAchAccAddReqDTO.getUserId());
			dtbBalenceReq.add(senderAchAccAddReqDTO.getSendAccId());
			dtbBalenceReq.add(accNumber);
			dtbBalenceReq.add(accBranchCode);
			
			try
			{
				dtbBalenceRes = dtbInt.dtbBalanceInquiry(dtbBalenceReq);	
			}
			catch(Throwable t)
			{
				Logger.log("Error in dtbBalanceInquiry " +dtbBalenceRes ,"APIUser.java", "AccountEP", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
			}
			
			if (null !=dtbBalenceRes && dtbBalenceRes.size()>0)
			{
				apiStatus = dtbBalenceRes.get("apiStatus") == null ? "" : dtbBalenceRes.get("apiStatus") ;

				if ("S".equalsIgnoreCase(apiStatus))
				{
					accBalance = dtbBalenceRes.get("availableBalence") == null ? "0.0" : dtbBalenceRes.get("availableBalence") ;
				
					remitAPIRespDTO.setStatus("S");
					remitAPIRespDTO.setAccBalance(accBalance);
					remitAPIRespDTO.setMessage("Balance fetched successfully");
					return remitAPIRespDTO;
				}
				else
				{
					remitAPIRespDTO.setStatus("F");
					remitAPIRespDTO.setStatus("4004");
					remitAPIRespDTO.setErrorMessage("Unable to fetch account balance");
					return remitAPIRespDTO;
				}
			}
			else
			{
				remitAPIRespDTO.setErrorCode("4004");
				remitAPIRespDTO.setErrorMessage("Unable to fetch account balance");
				remitAPIRespDTO.setStatus("F");
				return remitAPIRespDTO;
			}
		}
		
		return remitAPIRespDTO;
	}
}
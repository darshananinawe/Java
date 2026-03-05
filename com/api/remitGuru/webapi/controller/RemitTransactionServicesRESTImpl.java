package com.api.remitGuru.webapi.controller;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.api.remitGuru.component.util.AlfaNowIntegrations;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.entity.AgencyBalanceRequestDTO;
import com.api.remitGuru.webapi.entity.BranchPaymentModeReqDTO;
import com.api.remitGuru.webapi.entity.BranchPaymentModeRespDTO;
import com.api.remitGuru.webapi.entity.CheckTxnIntiateRequestDTO;
import com.api.remitGuru.webapi.entity.CompanyReceiverReviewResponseDTO;
import com.api.remitGuru.webapi.entity.CorrBankRequestDTO;
import com.api.remitGuru.webapi.entity.CredenceExRateRequestDTO;
import com.api.remitGuru.webapi.entity.CustomerCIPTraceNoRequestDTO;
import com.api.remitGuru.webapi.entity.DealDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.DeleteUserExchangeRateRequestDTO;
import com.api.remitGuru.webapi.entity.DenominationRequestDTO;
import com.api.remitGuru.webapi.entity.DenominationResponseDTO;
import com.api.remitGuru.webapi.entity.DuplicateTxnRequestDTO;
import com.api.remitGuru.webapi.entity.DuplicateTxnResDTO;
import com.api.remitGuru.webapi.entity.EmailWithAttachmentDTO;
import com.api.remitGuru.webapi.entity.ExchangeRateRequestDTO;
import com.api.remitGuru.webapi.entity.ExchnageRateResponseDTO;
import com.api.remitGuru.webapi.entity.ExpectedDeliveryDateRequestDTO;
import com.api.remitGuru.webapi.entity.ExpectedDeliveryDateResponseDTO;
import com.api.remitGuru.webapi.entity.FavouriteRequestDTO;
import com.api.remitGuru.webapi.entity.GlobalPayDataRequestDTO;
import com.api.remitGuru.webapi.entity.IBLAccountEnquiry;
import com.api.remitGuru.webapi.entity.InvoiceDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.InvoicePendingListResponseDTO;
import com.api.remitGuru.webapi.entity.InvoiceReviewResponseDTO;
import com.api.remitGuru.webapi.entity.LastTxnResponseDTO;
import com.api.remitGuru.webapi.entity.LoyaltyPointResponseDTO;
import com.api.remitGuru.webapi.entity.LRSTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.LRSTransactionResponseDTO;
import com.api.remitGuru.webapi.entity.MasterCardPaymentResponseDTO;
import com.api.remitGuru.webapi.entity.MastercardPaymentRequestDTO;
import com.api.remitGuru.webapi.entity.OneRemitTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.OneTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.OneTransactionResponseDTO;
import com.api.remitGuru.webapi.entity.PayInvoiceTxnRequestDTO;
import com.api.remitGuru.webapi.entity.PayInvoiceTxnResponseDTO;
import com.api.remitGuru.webapi.entity.PaymentDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.PaymentModeListResponseDTO;
import com.api.remitGuru.webapi.entity.PaymentModeRequestDTO;
import com.api.remitGuru.webapi.entity.PaymentTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.PaymentTransactionResponseDTO;
import com.api.remitGuru.webapi.entity.PromoListRequestDTO;
import com.api.remitGuru.webapi.entity.PurposeDeclarationRequestDTO;
import com.api.remitGuru.webapi.entity.PurposeListRequestDTO;
import com.api.remitGuru.webapi.entity.RRSTypeRequestDTO;
import com.api.remitGuru.webapi.entity.RRSTypeResponseDTO;
import com.api.remitGuru.webapi.entity.RateFetchRequestDTO;
import com.api.remitGuru.webapi.entity.ReceiverRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RepeatTxnRequestDTO;
import com.api.remitGuru.webapi.entity.RepeatTxnResponseDTO;
import com.api.remitGuru.webapi.entity.RoutingEngineRuleRequestDTO;
import com.api.remitGuru.webapi.entity.RoutingEngineRuleResponseDTO;
import com.api.remitGuru.webapi.entity.RoutingRulesReqDTO;
import com.api.remitGuru.webapi.entity.ScheduleTransactionCancelRequestDTO;
import com.api.remitGuru.webapi.entity.ScheduleTransactionListRequestDTO;
import com.api.remitGuru.webapi.entity.ScheduleTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.ScheduleTxnAddResponseDTO;
import com.api.remitGuru.webapi.entity.ScheduleTxnDataRequestDTO;
import com.api.remitGuru.webapi.entity.ScheduleTxnDataResponseDTO;
import com.api.remitGuru.webapi.entity.ScheduleTxnReceiptDataResponseDTO;
import com.api.remitGuru.webapi.entity.SendModeProgramChannelReqDTO;
import com.api.remitGuru.webapi.entity.SendModeRequestDTO;
import com.api.remitGuru.webapi.entity.SendProgramCodeRequestDTO;
import com.api.remitGuru.webapi.entity.SendProgramFeeRequestDTO;
import com.api.remitGuru.webapi.entity.SetUserExchangeRateRequestDTO;
import com.api.remitGuru.webapi.entity.SofotTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.SofotTransactionResponseDTO;
import com.api.remitGuru.webapi.entity.TrackTransferRequestDTO;
import com.api.remitGuru.webapi.entity.TrackTransferResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionDataResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionListRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionReceiptDataResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionRefNoRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionStatementRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionTypeRequestDTO;
import com.api.remitGuru.webapi.entity.TransfastTxnRequestDTO;
import com.api.remitGuru.webapi.entity.TransfastTxnResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataListRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.UserTransactionLimitDTO;
import com.api.remitGuru.webapi.entity.ViAmericaCalculateCostResponseDTO;
import com.api.remitGuru.webapi.entity.ViAmericaCountryRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaResponseDTO;
import com.api.remitGuru.webapi.entity.ViAmericaTxnVerifyRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaTxnVerifyResponseDTO;
import com.api.remitGuru.webapi.entity.VolumeVelocityResponseDTO;
import com.api.remitGuru.webapi.entity.WiseBankDepositeDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.WiseBankDepositeDetailsResponseDTO;
import com.api.remitGuru.webapi.entity.WiseIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.WiseIntegrationResponseDTO;
import com.api.remitGuru.webapi.entity.WiseTransactionStatusRequestDTO;
import com.api.remitGuru.webapi.entity.WiseTransactionStatusResponseDTO;
import com.api.remitGuru.webapi.entity.TransfFetchRateRespDTO;
import com.api.remitGuru.webapi.entity.TransfastStatusRequestDTO;
import com.api.remitGuru.webapi.entity.TransfastStatusResponseDTO;
import com.api.remitGuru.webapi.entity.TransfFetchRateReqDTO;
import com.api.remitGuru.webapi.entity.PutInvoiceTxnRequestDTO;
import com.api.remitGuru.webapi.entity.PutInvoiceTxnResponseDTO;
import com.api.remitGuru.webapi.entity.OneRemitTransactionResponseDTO;
import com.api.remitGuru.webapi.entity.RegulatoryPurposeRequestDTO;
import com.api.remitGuru.webapi.entity.CustomercareComplaintRequestDTO;
import com.api.remitGuru.webapi.entity.CustomercareComplaintResponseDTO;
import com.api.remitGuru.webapi.entity.StaleRefundStopPaymentRequestDTO;
import com.api.remitGuru.webapi.entity.StaleRefundStopPaymentRespDTO;
import com.api.remitGuru.webapi.entity.StateRequestDTO;
import com.api.remitGuru.webapi.entity.CommissionDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.ReferralExtraDocRequestDTO;
import com.api.remitGuru.webapi.entity.ReferralExtraDocResponseDTO;
import com.api.remitGuru.webapi.entity.TransfastCatalogRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionStatusTrackerResponseDTO;
import com.api.remitGuru.webapi.entity.TxnAdditionalDtlsRequestDTO;
import com.api.remitGuru.webapi.entity.TxnAdditionalDtlsResponseDTO;
import com.api.remitGuru.webapi.entity.OpenBankingRequestDTO;
import com.api.remitGuru.webapi.entity.OpenBankingDataResponseDTO;
import com.api.remitGuru.webapi.entity.BookExtTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.FlinksSessionResponseRequestDTO;
import com.api.remitGuru.webapi.entity.FlinksSessionRequestDTO;
import com.api.remitGuru.webapi.entity.FlinksSessionDataResponseDTO;

import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution;
import com.api.remitGuru.webapi.service.ExchangeRate2;
import com.api.remitGuru.webapi.service.Transactions;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;


//@io.swagger.annotations.Api(value = "Transaction Service APIs")
@Path("/")
public class RemitTransactionServicesRESTImpl {
	
	@POST
	@Path("/txn/compute-exchange-rates")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getExchangeRate(@Valid ExchangeRateRequestDTO exRateAPIReqDto) throws Throwable{
		
		
		ExchnageRateResponseDTO exRateAPIRespDTO = new ExchnageRateResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(exRateAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				
			}
			
			exRateAPIRespDTO.setStatus("F");
			exRateAPIRespDTO.setErrorCode("2073");
			exRateAPIRespDTO.setErrorMessage(errorMessage);
			
			
			Logger.log("2073 Error in Server Side Validation ExchangeRateRequestDTO :" + exRateAPIReqDto + "\n exRateAPIRespDTO : " + exRateAPIRespDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, exRateAPIRespDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(exRateAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + exRateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, exRateAPIRespDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			exRateAPIRespDTO.setStatus("F");
			exRateAPIRespDTO.setErrorCode("2083");
			exRateAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + exRateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, exRateAPIRespDTO.getGroupId());
		}
		else
		{
			exRateAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == exRateAPIRespDTO.getErrorCode())
		{
			//ExchangeRate exRate = new ExchangeRate();
			//remitAPIRespDTO = exRate.getExchangeRate(exRateAPIReqDto);	
			//countryListRespDTO.setStatus("S");
			
			ExchangeRate2 exRate = new ExchangeRate2();
			exRateAPIRespDTO = exRate.calculateTxnValue(exRateAPIReqDto, exRateAPIRespDTO);

			Logger.log("after calling calculateTxnValue() ::" +exRateAPIRespDTO.getErrorCode()+"::", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIRespDTO.getGroupId());
			
			if ("ALN".equals(exRateAPIReqDto.getGroupId()) && (null == exRateAPIRespDTO.getErrorCode() || "".equals(exRateAPIRespDTO.getErrorCode()) || "null".equals(exRateAPIRespDTO.getErrorCode()))) {
				ArrayList commissionReqData = new ArrayList();
				commissionReqData.add(exRateAPIReqDto.getAgencyId());
				commissionReqData.add(exRateAPIReqDto.getSendCountryCode());
				commissionReqData.add(exRateAPIReqDto.getSendCurrencyCode());
				commissionReqData.add(exRateAPIReqDto.getRecvCountryCode());
				commissionReqData.add(exRateAPIReqDto.getRecvCurrencyCode());
				commissionReqData.add(exRateAPIReqDto.getProcessingPartner());
				commissionReqData.add(exRateAPIReqDto.getRecvModeCode());
				commissionReqData.add(exRateAPIReqDto.getGroupId());
				commissionReqData.add(exRateAPIReqDto.getUserId());
				commissionReqData.add(exRateAPIRespDTO.getSendAmount());
				commissionReqData.add(exRateAPIRespDTO.getRecvAmount());
				
				RGUserController usrCntrl = new RGUserController();
				String txnBlockFlag = "Y",txnBlockErrCode = "4054", txnBlockErrMsg = "103 - Transaction not allowed, Account under verification. Please contact Alfanow Support";
				ArrayList resultAccessFlags = new ArrayList();

				Logger.log("before calling getAccessFlagsForSender() : " +exRateAPIReqDto.getUserId(),  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIRespDTO.getGroupId());

				try
				{
					resultAccessFlags = usrCntrl.getAccessFlagsForSender(exRateAPIReqDto.getGroupId(), exRateAPIReqDto.getUserId(), "");//loginId); //rgUserCntrl

					if(resultAccessFlags != null && resultAccessFlags.size() > 0)
					{
						String [] temp	= (String [])resultAccessFlags.get(0);
						txnBlockFlag	= temp[3];
					}
				}
				catch(Throwable t)
				{
					Logger.log("getAccessFlagsForSender ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,exRateAPIReqDto.getGroupId());
				}
				
				if("Y".equals(txnBlockFlag))
				{
					exRateAPIRespDTO.setStatus("F");
					exRateAPIRespDTO.setErrorCode(txnBlockErrCode);
					exRateAPIRespDTO.setErrorMessage(txnBlockErrMsg);
					return Response.status(200).entity(exRateAPIRespDTO).build();
				}
				
				Logger.log("2021 commissionReqData : " + commissionReqData, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIReqDto.getGroupId());
				ComissionManagemrntThreadExecution comissionManagemrntThreadExecution = new ComissionManagemrntThreadExecution();
				String checkCommissionRes = comissionManagemrntThreadExecution.checkForCommissionDefination(commissionReqData, exRateAPIReqDto);

				Logger.log("checkCommissionRes : " + checkCommissionRes, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIReqDto.getGroupId());
				
				if("NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes) && !"".equals(exRateAPIReqDto.getProcessingPartner()==null?"":exRateAPIReqDto.getProcessingPartner()) &&  !"".equals(exRateAPIReqDto.getRecvModeCode()==null?"":exRateAPIReqDto.getRecvModeCode()) )
				{
					Logger.log("\n 281 exRateAPIReqDto.getSendAgentCommDefFlag() : " + exRateAPIReqDto.getSendAgentCommDefFlag(), "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIReqDto.getGroupId());
					String checkAmountAndCountDef = comissionManagemrntThreadExecution.checkAmountAndCountDef(commissionReqData, exRateAPIReqDto);
					if("NO_DEFINATION_FOUND".equalsIgnoreCase(checkAmountAndCountDef) && !"".equals(exRateAPIReqDto.getProcessingPartner()==null?"":exRateAPIReqDto.getProcessingPartner()) &&  !"".equals(exRateAPIReqDto.getRecvModeCode()==null?"":exRateAPIReqDto.getRecvModeCode()) )
					{
						exRateAPIRespDTO.setStatus("F");
						exRateAPIRespDTO.setErrorCode("2021");
						exRateAPIRespDTO.setErrorMessage("Commission Error, please contact Alfanow Support");		
						Logger.log("2021 Error in Commission Defination Not Found In Compute rate api: " + exRateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, exRateAPIReqDto.getGroupId());
					}					
				}
			}
			
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(exRateAPIRespDTO).build();
	}
	
	@POST
	@Path("/txn/exchange-rate-md")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getComputeExchangeRatePrelogin(@Valid ExchangeRateRequestDTO exRateAPIReqDto) throws Throwable{
				
		ExchnageRateResponseDTO exRateAPIRespDTO = new ExchnageRateResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(exRateAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				
			}
			
			exRateAPIRespDTO.setStatus("F");
			exRateAPIRespDTO.setErrorCode("2073");
			exRateAPIRespDTO.setErrorMessage(errorMessage);
			
			
			Logger.log("2073 Error in Server Side Validation ExchangeRateRequestDTO :" + exRateAPIReqDto + "\n exRateAPIRespDTO : " + exRateAPIRespDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, exRateAPIRespDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(exRateAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + exRateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, exRateAPIRespDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			exRateAPIRespDTO.setStatus("F");
			exRateAPIRespDTO.setErrorCode("2083");
			exRateAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + exRateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, exRateAPIRespDTO.getGroupId());
		}
		else
		{
			exRateAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == exRateAPIRespDTO.getErrorCode())
		{
			//ExchangeRate exRate = new ExchangeRate();
			//remitAPIRespDTO = exRate.getExchangeRate(exRateAPIReqDto);	
			//countryListRespDTO.setStatus("S");
			exRateAPIReqDto.setExRateMdIdentifier("ExRateMdAPI");
						
			ExchangeRate2 exRate = new ExchangeRate2();
			exRateAPIRespDTO = exRate.calculateTxnValue(exRateAPIReqDto, exRateAPIRespDTO);

			Logger.log("after calling calculateTxnValue() ::" +exRateAPIRespDTO.getErrorCode()+"::", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIRespDTO.getGroupId());
			
			if(false) {	//no need to check commission while providing quote rates.
				
			if ("ALN".equals(exRateAPIReqDto.getGroupId()) && (null == exRateAPIRespDTO.getErrorCode() || "".equals(exRateAPIRespDTO.getErrorCode()) || "null".equals(exRateAPIRespDTO.getErrorCode()))) {
				ArrayList commissionReqData = new ArrayList();
				commissionReqData.add(exRateAPIReqDto.getAgencyId());
				commissionReqData.add(exRateAPIReqDto.getSendCountryCode());
				commissionReqData.add(exRateAPIReqDto.getSendCurrencyCode());
				commissionReqData.add(exRateAPIReqDto.getRecvCountryCode());
				commissionReqData.add(exRateAPIReqDto.getRecvCurrencyCode());
				commissionReqData.add(exRateAPIReqDto.getProcessingPartner());
				commissionReqData.add(exRateAPIReqDto.getRecvModeCode());
				commissionReqData.add(exRateAPIReqDto.getGroupId());
				commissionReqData.add(exRateAPIReqDto.getUserId());
				commissionReqData.add(exRateAPIRespDTO.getSendAmount());
				commissionReqData.add(exRateAPIRespDTO.getRecvAmount());
				
				RGUserController usrCntrl = new RGUserController();
				String txnBlockFlag = "Y",txnBlockErrCode = "4054", txnBlockErrMsg = "103 - Transaction not allowed, Account under verification. Please contact Alfanow Support";
				ArrayList resultAccessFlags = new ArrayList();

				Logger.log("before calling getAccessFlagsForSender() : " +exRateAPIReqDto.getUserId(),  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIRespDTO.getGroupId());

				try
				{
					resultAccessFlags = usrCntrl.getAccessFlagsForSender(exRateAPIReqDto.getGroupId(), exRateAPIReqDto.getUserId(), "");//loginId); //rgUserCntrl

					if(resultAccessFlags != null && resultAccessFlags.size() > 0)
					{
						String [] temp	= (String [])resultAccessFlags.get(0);
						txnBlockFlag	= temp[3];
					}
				}
				catch(Throwable t)
				{
					Logger.log("getAccessFlagsForSender ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,exRateAPIReqDto.getGroupId());
				}
				
				if("Y".equals(txnBlockFlag))
				{
					exRateAPIRespDTO.setStatus("F");
					exRateAPIRespDTO.setErrorCode(txnBlockErrCode);
					exRateAPIRespDTO.setErrorMessage(txnBlockErrMsg);
					return Response.status(200).entity(exRateAPIRespDTO).build();
				}
				
				Logger.log("2021 commissionReqData : " + commissionReqData, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIReqDto.getGroupId());
				ComissionManagemrntThreadExecution comissionManagemrntThreadExecution = new ComissionManagemrntThreadExecution();
				String checkCommissionRes = comissionManagemrntThreadExecution.checkForCommissionDefination(commissionReqData, exRateAPIReqDto);

				Logger.log("checkCommissionRes : " + checkCommissionRes, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIReqDto.getGroupId());
				
				if("NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes) && !"".equals(exRateAPIReqDto.getProcessingPartner()==null?"":exRateAPIReqDto.getProcessingPartner()) &&  !"".equals(exRateAPIReqDto.getRecvModeCode()==null?"":exRateAPIReqDto.getRecvModeCode()) )
				{
					Logger.log("\n 281 exRateAPIReqDto.getSendAgentCommDefFlag() : " + exRateAPIReqDto.getSendAgentCommDefFlag(), "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, exRateAPIReqDto.getGroupId());
					String checkAmountAndCountDef = comissionManagemrntThreadExecution.checkAmountAndCountDef(commissionReqData, exRateAPIReqDto);
					if("NO_DEFINATION_FOUND".equalsIgnoreCase(checkAmountAndCountDef) && !"".equals(exRateAPIReqDto.getProcessingPartner()==null?"":exRateAPIReqDto.getProcessingPartner()) &&  !"".equals(exRateAPIReqDto.getRecvModeCode()==null?"":exRateAPIReqDto.getRecvModeCode()) )
					{
						exRateAPIRespDTO.setStatus("F");
						exRateAPIRespDTO.setErrorCode("2021");
						exRateAPIRespDTO.setErrorMessage("Commission Error, please contact Alfanow Support");		
						Logger.log("2021 Error in Commission Defination Not Found In Compute rate api: " + exRateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, exRateAPIReqDto.getGroupId());
					}					
				}
			}
		}
			
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(exRateAPIRespDTO).build();
	}
	
	@POST
	@Path("/txn/exchange-rate") 
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPreLoginExchangeRate(@Valid ExchangeRateRequestDTO exRateAPIReqDto) throws Throwable{
		
		
		ExchnageRateResponseDTO exRateAPIRespDTO = new ExchnageRateResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(exRateAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				
			}
			
			exRateAPIRespDTO.setStatus("F");
			exRateAPIRespDTO.setErrorCode("2073");
			exRateAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation ExchangeRateRequestDTO : " + exRateAPIReqDto + "\n exRateAPIRespDTO : " + exRateAPIRespDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, exRateAPIRespDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(exRateAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + exRateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, exRateAPIRespDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			exRateAPIRespDTO.setStatus("F");
			exRateAPIRespDTO.setErrorCode("2083");
			exRateAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + exRateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, exRateAPIRespDTO.getGroupId());
		}
		else
		{
			exRateAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == exRateAPIRespDTO.getErrorCode())
		{
			//ExchangeRate exRate = new ExchangeRate();
			//remitAPIRespDTO = exRate.getExchangeRate(exRateAPIReqDto);	
			//countryListRespDTO.setStatus("S");
			
			ExchangeRate2 exRate = new ExchangeRate2();
			exRateAPIRespDTO = exRate.preLoginCalculateTxnValue(exRateAPIReqDto, exRateAPIRespDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(exRateAPIRespDTO).build();
	}
	
	@POST
	@Path("/txn/last-transactions")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderLastTxnDetail(@Valid TransactionListRequestDTO remitAPIReqDto) throws Throwable {
		
		LastTxnResponseDTO lastTxnRespDTO = new LastTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2073");
			lastTxnRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, lastTxnRespDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, lastTxnRespDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2083");
			lastTxnRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, lastTxnRespDTO.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == lastTxnRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			lastTxnRespDTO = txn.getSenderLastTxnDetail(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(lastTxnRespDTO).build();
	}
	
	@POST
	@Path("/txn/default-transactions")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderDefaultTxnDetail(@Valid TransactionListRequestDTO remitAPIReqDto) throws Throwable {
		
		LastTxnResponseDTO lastTxnRespDTO = new LastTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2073");
			lastTxnRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, lastTxnRespDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, lastTxnRespDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2083");
			lastTxnRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, lastTxnRespDTO.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == lastTxnRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			lastTxnRespDTO = txn.getSenderDefaultTxnDetail(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(lastTxnRespDTO).build();
	}
	
	@POST
	@Path("/txn/transaction-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionList(@Valid TransactionListRequestDTO txnListReqDto ) {
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionListRequestDTO>> violations = validator.validate(txnListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnListReqDto.getGroupId());
		}
		else
		{
			txnListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			usrDataListRespDTO = txn.getTransactionList(txnListReqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/txn/transaction-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionDtl(@Valid TransactionRefNoRequestDTO txnRefNoReqDto ) throws Throwable {
		
		TransactionDataResponseDTO txnDataRespDTO = new TransactionDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionRefNoRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionRefNoRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.getTransactionDtl(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/txn/transaction-receipt-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionReceiptDtl(@Valid TransactionRefNoRequestDTO txnRefNoReqDto ) throws Throwable {
		
		TransactionReceiptDataResponseDTO txnDataRespDTO = new TransactionReceiptDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionRefNoRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionRefNoRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.getTransactionReceiptDtl(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/txn/get-transaction-receipt-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionReceiptDetails(@Valid TransactionRefNoRequestDTO txnRefNoReqDto ) throws Throwable {
		
		TransactionReceiptDataResponseDTO txnDataRespDTO = new TransactionReceiptDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionRefNoRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionRefNoRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.getTransactionReceiptDetails(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/txn/cancel-transactions")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response cancelTransaction(@Valid TransactionRefNoRequestDTO txnRefNoReqDto ) throws Throwable {
		
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionRefNoRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionRefNoRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.cancelTransaction(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/sendmode-program-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getGroupCountryCurrencySendModeProgramList(@Valid SendModeRequestDTO sendModeAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO sendModeRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendModeRequestDTO>> violations = validator.validate(sendModeAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendModeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendModeRespDTO.setStatus("F");
			sendModeRespDTO.setErrorCode("2073");
			sendModeRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + sendModeAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, sendModeAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(sendModeAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + sendModeAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, sendModeAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendModeRespDTO.setStatus("F");
			sendModeRespDTO.setErrorCode("2083");
			sendModeRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + sendModeAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, sendModeAPIReqDto.getGroupId());
		}
		else
		{
			sendModeAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendModeRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			sendModeRespDTO = txn.getGroupCountryCurrencySendModeProgramList(sendModeAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendModeRespDTO).build();	
	}
	
	@POST
	@Path("/txn/sendmode-program-lists-md")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getGroupCountryCurrencySendModeProgramListMD(@Valid SendModeRequestDTO sendModeAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO sendModeRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendModeRequestDTO>> violations = validator.validate(sendModeAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendModeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendModeRespDTO.setStatus("F");
			sendModeRespDTO.setErrorCode("2073");
			sendModeRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + sendModeAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, sendModeAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(sendModeAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + sendModeAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, sendModeAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendModeRespDTO.setStatus("F");
			sendModeRespDTO.setErrorCode("2083");
			sendModeRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + sendModeAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, sendModeAPIReqDto.getGroupId());
		}
		else
		{
			sendModeAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendModeRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			sendModeRespDTO = txn.getGroupCountryCurrencySendModeProgramList(sendModeAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendModeRespDTO).build();	
	}
	
	@POST
	@Path("/txn/purpose-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPurposeList(@Valid PurposeListRequestDTO purposeListReqDto ) throws Throwable{
		
		UserDataListResponseDTO purposeListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PurposeListRequestDTO>> violations = validator.validate(purposeListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PurposeListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			purposeListRespDTO.setStatus("F");
			purposeListRespDTO.setErrorCode("2073");
			purposeListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + purposeListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, purposeListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(purposeListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + purposeListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, purposeListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			purposeListRespDTO.setStatus("F");
			purposeListRespDTO.setErrorCode("2083");
			purposeListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + purposeListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, purposeListReqDto.getGroupId());
		}
		else
		{
			purposeListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == purposeListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			purposeListRespDTO = txn.getGroupPurpose(purposeListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(purposeListRespDTO).build();	
	}
	
	
	@POST
	@Path("/txn/purpose-lists-md")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPurposeListMD(@Valid PurposeListRequestDTO purposeListReqDto ) throws Throwable{
		
		UserDataListResponseDTO purposeListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PurposeListRequestDTO>> violations = validator.validate(purposeListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PurposeListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			purposeListRespDTO.setStatus("F");
			purposeListRespDTO.setErrorCode("2073");
			purposeListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + purposeListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, purposeListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(purposeListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + purposeListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, purposeListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			purposeListRespDTO.setStatus("F");
			purposeListRespDTO.setErrorCode("2083");
			purposeListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + purposeListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, purposeListReqDto.getGroupId());
		}
		else
		{
			purposeListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == purposeListRespDTO.getErrorCode())
		{
			Logger.log("\n 1051 purposeListReqDto: " + purposeListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.DEBUG, purposeListReqDto.getGroupId());
			Transactions txn = new Transactions();
			purposeListRespDTO = txn.getGroupPurpose(purposeListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(purposeListRespDTO).build();	
	}
	
	@POST
	@Path("/txn/regulatory-purpose")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRegulatoryPurposeList(@Valid RegulatoryPurposeRequestDTO regulatoryPurposeReqDto ) throws Throwable{
		
		UserDataListResponseDTO regulatoryPurposeListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RegulatoryPurposeRequestDTO>> violations = validator.validate(regulatoryPurposeReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RegulatoryPurposeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			regulatoryPurposeListRespDTO.setStatus("F");
			regulatoryPurposeListRespDTO.setErrorCode("2073");
			regulatoryPurposeListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regulatoryPurposeReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, regulatoryPurposeReqDto	.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(regulatoryPurposeReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + regulatoryPurposeReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, regulatoryPurposeReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			regulatoryPurposeListRespDTO.setStatus("F");
			regulatoryPurposeListRespDTO.setErrorCode("2083");
			regulatoryPurposeListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + regulatoryPurposeReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, regulatoryPurposeReqDto.getGroupId());
		}
		else
		{
			regulatoryPurposeReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == regulatoryPurposeListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			regulatoryPurposeListRespDTO = txn.getGroupRegulatoryPurpose(regulatoryPurposeReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(regulatoryPurposeListRespDTO).build();	
	}
	
	@POST
	@Path("/txn/transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response processTransaction(@Valid TransactionRequestDTO txnReqDto, @Context HttpServletRequest request) throws Throwable{
		
		TransactionResponseDTO txnRespDto = new TransactionResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(txnReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2073");
			txnRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation TransactionRequestDTO : " + txnReqDto + "\n exRateAPIRespDTO : " + txnRespDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}		
		
		
		// get browser details and ip address while performing transaction 
		if ("HDFC".equals(txnReqDto.getGroupId())) {
			try {
				String ipAddress = "";
				String deviceDetails = "";
				// x-forwarded-for , X-Forwarded-For, User-Agent
				Enumeration<String> headerNames = request.getHeaderNames();
				while (headerNames.hasMoreElements()) {
					String key = headerNames.nextElement();
					if (key.equalsIgnoreCase("x-forwarded-for")) {
						ipAddress = request.getHeader(key);
					} else if (key.equalsIgnoreCase("User-Agent")) {
						deviceDetails = request.getHeader(key);
					}
				}

				if (ipAddress == null || ipAddress.isEmpty()) {
					ipAddress = request.getRemoteAddr();
				}

				txnReqDto.setIpAddress(ipAddress);
				txnReqDto.setDeviceDetails(deviceDetails);
			} catch (Throwable t) {
				Logger.log("Error occurred while getting cleint details ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnReqDto.getGroupId());
			}
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2083");
			txnRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRespDto.getGroupId());
		}
		else
		{
			txnReqDto.setRemitRequestId("" +insertResult);
		}
		
		String ip = "";
		
		if ("ICA".equals(txnReqDto.getGroupId()) || "IUK".equals(txnReqDto.getGroupId()) || "OEQ".equals(txnReqDto.getGroupId()))
		{
			try
			{
				 ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");
					
				Logger.log("ip :" +ip , "RemitTransactionServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
				
				if(ip != null && !"".equals(ip))
				{
					ip = ip.split(",")[0];
				}
			}
			catch (Throwable t) {
				Logger.log("Error occurred while getting IpAddress cleint details ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnReqDto.getGroupId());
			}
		}
		
		if(ip !=null && !ip.isEmpty())  
			txnReqDto.setIpAddress(ip);
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnRespDto.getErrorCode())
		{

			ExchangeRate2 exRate = ExchangeRate2.getExchangeRate2Object(txnReqDto.getGroupId());
			txnRespDto = exRate.processTransaction(txnReqDto, txnRespDto);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(txnRespDto).build();
	}

	
	
	@POST
	@Path("/txn/repeat-transactions")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response repeatTransaction(@Valid RepeatTxnRequestDTO repeatTxnReqDto ) {
		
		RepeatTxnResponseDTO repeatTxnRespDTO = new RepeatTxnResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RepeatTxnRequestDTO>> violations = validator.validate(repeatTxnReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RepeatTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			repeatTxnRespDTO.setStatus("F");
			repeatTxnRespDTO.setErrorCode("2073");
			repeatTxnRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation repeatTxnReqDto : " + repeatTxnReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, repeatTxnReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}		
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(repeatTxnReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + repeatTxnReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, repeatTxnReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			repeatTxnRespDTO.setStatus("F");
			repeatTxnRespDTO.setErrorCode("2083");
			repeatTxnRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + repeatTxnReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, repeatTxnReqDto.getGroupId());
		}
		else
		{
			repeatTxnReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == repeatTxnRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			repeatTxnRespDTO = txn.repeatTransaction(repeatTxnReqDto);		
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(repeatTxnRespDTO).build();	
	}
	
	@POST
	@Path("/txn/sub-purpose-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSubPurposeList(@Valid PurposeListRequestDTO purposeListReqDto ) throws Throwable{
		
		UserDataListResponseDTO purposeListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PurposeListRequestDTO>> violations = validator.validate(purposeListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PurposeListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			purposeListRespDTO.setStatus("F");
			purposeListRespDTO.setErrorCode("2073");
			purposeListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + purposeListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, purposeListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(purposeListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + purposeListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, purposeListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			purposeListRespDTO.setStatus("F");
			purposeListRespDTO.setErrorCode("2083");
			purposeListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + purposeListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, purposeListReqDto.getGroupId());
		}
		else
		{
			purposeListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == purposeListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			purposeListRespDTO = txn.getSubPurposeList(purposeListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(purposeListRespDTO).build();	
	}
	
	@POST
	@Path("/txn/sub-purpose-lists-md")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSubPurposeListMD(@Valid PurposeListRequestDTO purposeListReqDto ) throws Throwable{
		
		UserDataListResponseDTO purposeListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PurposeListRequestDTO>> violations = validator.validate(purposeListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PurposeListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			purposeListRespDTO.setStatus("F");
			purposeListRespDTO.setErrorCode("2073");
			purposeListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + purposeListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, purposeListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(purposeListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + purposeListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, purposeListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			purposeListRespDTO.setStatus("F");
			purposeListRespDTO.setErrorCode("2083");
			purposeListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + purposeListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, purposeListReqDto.getGroupId());
		}
		else
		{
			purposeListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == purposeListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			purposeListRespDTO = txn.getSubPurposeList(purposeListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(purposeListRespDTO).build();	
	}
	
	@POST
	@Path("/txn/promo-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getEligiblePromoList(@Valid PromoListRequestDTO requestDto) throws Throwable{
		
		UserDataListResponseDTO responseDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PromoListRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PromoListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			responseDTO = txn.getEligiblePromoList(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	

	}
	
	

	@POST
	@Path("/txn/category-promo-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCategoryPromoList(@Valid PromoListRequestDTO requestDto) throws Throwable{
		
		UserDataListResponseDTO responseDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PromoListRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PromoListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			responseDTO = txn.getCategoryPromoList(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	

	}
	
	@POST
	@Path("/usr/txn/faviorate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyFavourite(@Valid FavouriteRequestDTO favouriteReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<FavouriteRequestDTO>> violations = validator.validate(favouriteReqDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<FavouriteRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation favouriteReqDto : " + favouriteReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(favouriteReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + favouriteReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + favouriteReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,favouriteReqDto.getGroupId().toUpperCase());
		}
		else
		{
			favouriteReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.modifyFavourite(favouriteReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/track-transactions")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response trackTransactions(@Valid TransactionRefNoRequestDTO txnRefNoReqDto ) throws Throwable {
		
		TransactionDataResponseDTO txnDataRespDTO = new TransactionDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionRefNoRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionRefNoRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.trackTransactions(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/txn/corr-bank-details")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCorrespondenceBankAccDetails(@Valid CorrBankRequestDTO corrBankReqDto ) throws Throwable {
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CorrBankRequestDTO>> violations = validator.validate(corrBankReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CorrBankRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation corrBankReqDto : " + corrBankReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, corrBankReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(corrBankReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + corrBankReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, corrBankReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + corrBankReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, corrBankReqDto.getGroupId());
		}
		else
		{
			corrBankReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			usrDataListRespDTO = txn.getCorrespondenceBankAccDetails(corrBankReqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/txn/add-purpose-declaration")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addPurposeDeclaration(@Valid PurposeDeclarationRequestDTO purposeDeclReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PurposeDeclarationRequestDTO>> violations = validator.validate(purposeDeclReqDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<PurposeDeclarationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation PurposeDeclarationRequestDTO : " + purposeDeclReqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,purposeDeclReqDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(purposeDeclReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + purposeDeclReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,purposeDeclReqDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + purposeDeclReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,purposeDeclReqDTO.getGroupId().toUpperCase());
		}
		else
		{
			purposeDeclReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.addPurposeDeclaration(purposeDeclReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/credence-exrate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCredenceExRate(@Valid CredenceExRateRequestDTO exRateReqDto ) throws Throwable {
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CredenceExRateRequestDTO>> violations = validator.validate(exRateReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CredenceExRateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + exRateReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, exRateReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			
		
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(exRateReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + exRateReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, exRateReqDto.getGroupId());		
		}
		
		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + exRateReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, exRateReqDto.getGroupId());
		}
		else
		{
			exRateReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			usrDataListRespDTO = txn.getCredenceExRate(exRateReqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/txn/get-globalpay-data")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getGlobalPayData(@Valid GlobalPayDataRequestDTO globalPayDataRequestDTO ) throws Throwable {
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<GlobalPayDataRequestDTO>> violations = validator.validate(globalPayDataRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<GlobalPayDataRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation globalPayDataRequestDTO : " + globalPayDataRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, globalPayDataRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(globalPayDataRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + globalPayDataRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, globalPayDataRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + globalPayDataRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, globalPayDataRequestDTO.getGroupId());
		}
		else
		{
			globalPayDataRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			usrDataListRespDTO = txn.getGlobalPayData(globalPayDataRequestDTO);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/txn/validate-transaction-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateTxnReceiver(@Valid ReceiverRequestDTO recvAPIReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReceiverRequestDTO>> violations = validator.validate(recvAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ReceiverRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation ReceiverRequestDTO : " + recvAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, recvAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(recvAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, recvAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, recvAPIReqDto.getGroupId());
		}
		else
		{
			recvAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.validateTxnReceiver(recvAPIReqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(remitAPIResponseDTO).build();
	}
	
	@POST
	@Path("/txn/schedule-transaction-flag")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getScheduleTransactionFlag(@Valid RemitAPIRequestDTO reqDTO ) throws Throwable {
		
		RemitAPIResponseDTO resDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			resDTO.setStatus("F");
			resDTO.setErrorCode("2073");
			resDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			resDTO.setStatus("F");
			resDTO.setErrorCode("2083");
			resDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == resDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			resDTO = txn.getScheduleTransactionFlag(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(resDTO).build();	
	}
	
	@POST
	@Path("/txn/globalpay-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateGlobalPayResponse(@Valid GlobalPayDataRequestDTO globalPayDataRequestDTO ) throws Throwable {
		
		RemitAPIResponseDTO usrDataListRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<GlobalPayDataRequestDTO>> violations = validator.validate(globalPayDataRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<GlobalPayDataRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation globalPayDataRequestDTO : " + globalPayDataRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, globalPayDataRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(globalPayDataRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + globalPayDataRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, globalPayDataRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + globalPayDataRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, globalPayDataRequestDTO.getGroupId());
		}
		else
		{
			globalPayDataRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			usrDataListRespDTO = txn.updateGlobalPayResponse(globalPayDataRequestDTO);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/txn/schedule-transaction-reminder")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response scheduleTransactionReminder(@Valid ScheduleTransactionRequestDTO reqDTO ) throws Throwable {
		
		RemitAPIResponseDTO resDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			resDTO.setStatus("F");
			resDTO.setErrorCode("2073");
			resDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation ScheduleTransactionRequestDTO : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			resDTO.setStatus("F");
			resDTO.setErrorCode("2083");
			resDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == resDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			resDTO = txn.scheduleTransactionReminder(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(resDTO).build();	
	}
	
	@POST
	@Path("/txn/schedule-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response scheduleTransaction(@Valid ScheduleTransactionRequestDTO reqDTO ) throws Throwable {
		
		ScheduleTxnAddResponseDTO resDTO = new ScheduleTxnAddResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			resDTO.setStatus("F");
			resDTO.setErrorCode("2073");
			resDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation ScheduleTransactionRequestDTO : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			resDTO.setStatus("F");
			resDTO.setErrorCode("2083");
			resDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == resDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			resDTO = txn.scheduleTransaction(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(resDTO).build();	
	}
	
	@POST
	@Path("/txn/schedule-transaction-list")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getScheduleTxnList(@Valid ScheduleTransactionListRequestDTO reqDTO ) throws Throwable{
		
		UserDataListResponseDTO scheduleTxnList = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			scheduleTxnList.setStatus("F");
			scheduleTxnList.setErrorCode("2073");
			scheduleTxnList.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			scheduleTxnList.setStatus("F");
			scheduleTxnList.setErrorCode("2083");
			scheduleTxnList.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == scheduleTxnList.getErrorCode())
		{
			Transactions txn = new Transactions();
			scheduleTxnList = txn.getScheduleTxnList(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(scheduleTxnList).build();	
	}
	
	@POST
	@Path("/txn/schedule-transaction-reminder-list")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getScheduleReminderList(@Valid UserDataListRequestDTO reqDTO ) throws Throwable{
		
		UserDataListResponseDTO scheduleTxnList = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			scheduleTxnList.setStatus("F");
			scheduleTxnList.setErrorCode("2073");
			scheduleTxnList.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			scheduleTxnList.setStatus("F");
			scheduleTxnList.setErrorCode("2083");
			scheduleTxnList.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == scheduleTxnList.getErrorCode())
		{
			Transactions txn = new Transactions();
			scheduleTxnList = txn.getScheduleReminderList(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(scheduleTxnList).build();	
	}
	
	@POST
	@Path("/txn/add-rate-alert")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addUserExchangeRate(@Valid SetUserExchangeRateRequestDTO setAlertReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SetUserExchangeRateRequestDTO>> violations = validator.validate(setAlertReqDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<SetUserExchangeRateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation favouriteReqDto : " + setAlertReqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,setAlertReqDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(setAlertReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + setAlertReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,setAlertReqDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + setAlertReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,setAlertReqDTO.getGroupId().toUpperCase());
		}
		else
		{
			setAlertReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.addUserExchangeRate(setAlertReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/get-rate-alert-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRateAlertList(@Valid SetUserExchangeRateRequestDTO setAlertReqDTO) throws Throwable{
		
		UserDataListResponseDTO rateAlertListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SetUserExchangeRateRequestDTO>> violations = validator.validate(setAlertReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SetUserExchangeRateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			rateAlertListRespDTO.setStatus("F");
			rateAlertListRespDTO.setErrorCode("2073");
			rateAlertListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + setAlertReqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, setAlertReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(setAlertReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + setAlertReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, setAlertReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			rateAlertListRespDTO.setStatus("F");
			rateAlertListRespDTO.setErrorCode("2083");
			rateAlertListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + setAlertReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, setAlertReqDTO.getGroupId());
		}
		else
		{
			setAlertReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == rateAlertListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			rateAlertListRespDTO = txn.getRateAlertList(setAlertReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(rateAlertListRespDTO).build();	
	}
	
	@POST
	@Path("/txn/delete-rate-alert")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteRateAlert(@Valid DeleteUserExchangeRateRequestDTO deleteAlertReqDTO) throws Throwable{
		
		RemitAPIResponseDTO remitApiRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<DeleteUserExchangeRateRequestDTO>> violations = validator.validate(deleteAlertReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<DeleteUserExchangeRateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + deleteAlertReqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, deleteAlertReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(deleteAlertReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + deleteAlertReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, deleteAlertReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + deleteAlertReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, deleteAlertReqDTO.getGroupId());
		}
		else
		{
			deleteAlertReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitApiRespDTO = txn.userExchangeRateisActiveStatusUpdate(deleteAlertReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();	
	}
	
	@POST
	@Path("/txn/get-loyalty-points")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getLoyaltyPoints(@Valid RemitAPIRequestDTO reqDTO) throws Throwable{
		
		LoyaltyPointResponseDTO loyaltyPointsRespDTO = new LoyaltyPointResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			loyaltyPointsRespDTO.setStatus("F");
			loyaltyPointsRespDTO.setErrorCode("2073");
			loyaltyPointsRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(LoyaltyPointResponseDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			loyaltyPointsRespDTO.setStatus("F");
			loyaltyPointsRespDTO.setErrorCode("2083");
			loyaltyPointsRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == loyaltyPointsRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			loyaltyPointsRespDTO = txn.getLoyaltyPoints(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(loyaltyPointsRespDTO).build();	
	}
	
	@POST
	@Path("/txn/get-loyalty-points-breakup")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getLoyaltyPointsBreakup(@Valid RemitAPIRequestDTO reqDTO) throws Throwable{
		
		UserDataListResponseDTO loyaltyPointsRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			loyaltyPointsRespDTO.setStatus("F");
			loyaltyPointsRespDTO.setErrorCode("2073");
			loyaltyPointsRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(LoyaltyPointResponseDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			loyaltyPointsRespDTO.setStatus("F");
			loyaltyPointsRespDTO.setErrorCode("2083");
			loyaltyPointsRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == loyaltyPointsRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			loyaltyPointsRespDTO = txn.getLoyaltyPointsBreakup(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(loyaltyPointsRespDTO).build();	
	}
	
	@POST
	@Path("/txn/cancel-schedule-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response cancelScheduleTransaction(@Valid ScheduleTransactionCancelRequestDTO reqDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ScheduleTransactionCancelRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ScheduleTransactionCancelRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.cancelScheduleTransaction(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/cancel-schedule-transaction-reminder")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response cancelScheduleTransactionReminder(@Valid ScheduleTransactionCancelRequestDTO reqDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ScheduleTransactionCancelRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ScheduleTransactionCancelRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.cancelScheduleTransactionReminder(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/user-sendmode-program-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSendModeProgramCodeList(@Valid SendProgramCodeRequestDTO sendProgramReqDTO ) throws Throwable{
		
		UserDataListResponseDTO sendProgramResDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendProgramCodeRequestDTO>> violations = validator.validate(sendProgramReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendProgramCodeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendProgramResDTO.setStatus("F");
			sendProgramResDTO.setErrorCode("2073");
			sendProgramResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + sendProgramReqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, sendProgramReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(sendProgramReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + sendProgramReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, sendProgramReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendProgramResDTO.setStatus("F");
			sendProgramResDTO.setErrorCode("2083");
			sendProgramResDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + sendProgramReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, sendProgramReqDTO.getGroupId());
		}
		else
		{
			sendProgramReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendProgramResDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			sendProgramResDTO = txn.getSendModeProgramCodeList(sendProgramReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendProgramResDTO).build();	
	}
	
	@POST
	@Path("/txn/check-txn-intitate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkTxnIntiate(@Valid CheckTxnIntiateRequestDTO reqDTO ) throws Throwable {
		
		RemitAPIResponseDTO resDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			resDTO.setStatus("F");
			resDTO.setErrorCode("2073");
			resDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			resDTO.setStatus("F");
			resDTO.setErrorCode("2083");
			resDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == resDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			resDTO = txn.checkTxnIntiate(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(resDTO).build();	
	}
	
	@POST
	@Path("/txn/user-send-program-fee-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSendProgramFeeList(@Valid SendProgramFeeRequestDTO reqDTO ) throws Throwable{
		
		UserDataListResponseDTO sendProgramFeeList = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendProgramFeeRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendProgramFeeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendProgramFeeList.setStatus("F");
			sendProgramFeeList.setErrorCode("2073");
			sendProgramFeeList.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendProgramFeeList.setStatus("F");
			sendProgramFeeList.setErrorCode("2083");
			sendProgramFeeList.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendProgramFeeList.getErrorCode())
		{
			Transactions txn = new Transactions();
			sendProgramFeeList = txn.getSendProgramFeeList(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendProgramFeeList).build();	
	}
	
	@POST
	@Path("/txn/track-my-transfer")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStatusCodeDetails(@Valid TrackTransferRequestDTO trackTransferRequestDTO ) throws Throwable {
		
		TrackTransferResponseDTO trackTransferResponseDTO = new TrackTransferResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TrackTransferRequestDTO>> violations = validator.validate(trackTransferRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TrackTransferRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			trackTransferResponseDTO.setStatus("F");
			trackTransferResponseDTO.setErrorCode("2073");
			trackTransferResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation trackTransferRequestDTO : " + trackTransferRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, trackTransferRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(trackTransferRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + trackTransferRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, trackTransferRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			trackTransferResponseDTO.setStatus("F");
			trackTransferResponseDTO.setErrorCode("2083");
			trackTransferResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + trackTransferRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, trackTransferRequestDTO.getGroupId());
		}
		else
		{
			trackTransferRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == trackTransferResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			trackTransferResponseDTO = txn.getStatusCodeDetails(trackTransferRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(trackTransferResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/schedule-transaction-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getScheduleTransactionDtl(@Valid ScheduleTxnDataRequestDTO reqDto ) throws Throwable {
		
		ScheduleTxnDataResponseDTO txnDataRespDTO = new ScheduleTxnDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ScheduleTxnDataRequestDTO>> violations = validator.validate(reqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ScheduleTxnDataRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDto.getGroupId());
		}
		else
		{
			reqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.getScheduleTransactionDtl(reqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/usr/txn/favourite-schedule-txn")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addFavouriteScheduleTxn(@Valid FavouriteRequestDTO favouriteReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<FavouriteRequestDTO>> violations = validator.validate(favouriteReqDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<FavouriteRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation favouriteReqDto : " + favouriteReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(favouriteReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + favouriteReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + favouriteReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,favouriteReqDto.getGroupId().toUpperCase());
		}
		else
		{
			favouriteReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.addFavouriteScheduleTxn(favouriteReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/scedule-transaction-receipt-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getScheduleTransactionReceiptDtl(@Valid ScheduleTxnDataRequestDTO txnReqDto ) throws Throwable {
		
		ScheduleTxnReceiptDataResponseDTO txnDataRespDTO = new ScheduleTxnReceiptDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ScheduleTxnDataRequestDTO>> violations = validator.validate(txnReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ScheduleTxnDataRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnReqDto + "\n errorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, txnReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnReqDto.getGroupId());
		}
		else
		{
			txnReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.getScheduleTransactionReceiptDtl(txnReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	
	@POST
	@Path("/txn/email-with-attachment")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response emailWithAttachment(@Valid EmailWithAttachmentDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EmailWithAttachmentDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EmailWithAttachmentDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : transaction-statement : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.emailWithAttachment(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/txn/post-track-my-transfer")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPostStatusCodeDetails(@Valid TrackTransferRequestDTO trackTransferRequestDTO ) throws Throwable 
	{
		
		TrackTransferResponseDTO trackTransferResponseDTO = new TrackTransferResponseDTO();		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TrackTransferRequestDTO>> violations = validator.validate(trackTransferRequestDTO);
		
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<TrackTransferRequestDTO> violation : violations) {
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			trackTransferResponseDTO.setStatus("F");
			trackTransferResponseDTO.setErrorCode("2073");
			trackTransferResponseDTO.setErrorMessage(errorMessage);
			
			
			Logger.log("2073 Error in Server Side Validation trackTransferRequestDTO : " + trackTransferRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, trackTransferRequestDTO.getGroupId());
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		APIAuditManager apiAuditManager = new APIAuditManager();
		
		int insertResult = -1;			
		
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(trackTransferRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + trackTransferRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, trackTransferRequestDTO.getGroupId());		
		}
		
		if(insertResult == -1)
		{
			trackTransferResponseDTO.setStatus("F");
			trackTransferResponseDTO.setErrorCode("2083");
			trackTransferResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + trackTransferRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, trackTransferRequestDTO.getGroupId());
		}
		else
		{
			trackTransferRequestDTO.setRemitRequestId("" +insertResult);
		}
		
		if(null == trackTransferResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			trackTransferResponseDTO = txn.getPostStatusCodeDetails(trackTransferRequestDTO);	
		}
		
		return Response.status(200).entity(trackTransferResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/txn-statement")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionStatement(@Valid TransactionStatementRequestDTO reqDTO ) throws Throwable 
	{
		
		RemitAPIResponseDTO resDTO = new RemitAPIResponseDTO();		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			resDTO.setStatus("F");
			resDTO.setErrorCode("2073");
			resDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation TransactionStatementRequestDTO : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		APIAuditManager apiAuditManager = new APIAuditManager();
		
		int insertResult = -1;			
		
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}
		
		if(insertResult == -1)
		{
			resDTO.setStatus("F");
			resDTO.setErrorCode("2083");
			resDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		
		if(null == resDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			resDTO = txn.getTransactionStatement(reqDTO);	
		}
		return Response.status(200).entity(resDTO).build();	
	}
	
	@POST
	@Path("/txn/user-limits")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserTransactionLimits(@Valid ExchangeRateRequestDTO remitAPIReqDto) throws Throwable{
		
		UserTransactionLimitDTO lastTxnRespDTO = new UserTransactionLimitDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ExchangeRateRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ExchangeRateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2073");
			lastTxnRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, lastTxnRespDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, lastTxnRespDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2083");
			lastTxnRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, lastTxnRespDTO.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == lastTxnRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			lastTxnRespDTO = txn.getUserTransactionLimits(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(lastTxnRespDTO).build();
	}
	
	@POST
	@Path("/txn/user-pending-limits")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserTransactionPendingLimits(@Valid ExchangeRateRequestDTO remitAPIReqDto) throws Throwable{
		
		UserTransactionLimitDTO lastTxnRespDTO = new UserTransactionLimitDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ExchangeRateRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ExchangeRateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2073");
			lastTxnRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, lastTxnRespDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, lastTxnRespDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2083");
			lastTxnRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, lastTxnRespDTO.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == lastTxnRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			lastTxnRespDTO = txn.getUserTransactionPendingLimits(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(lastTxnRespDTO).build();
	}
	
	@POST
	@Path("/txn/payment-mode-list")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPaymentModeList(@Valid PaymentModeRequestDTO reqDTO) throws Throwable {
		
		PaymentModeListResponseDTO paymentModeListRespDTO = new PaymentModeListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			paymentModeListRespDTO.setStatus("F");
			paymentModeListRespDTO.setErrorCode("2073");
			paymentModeListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation reqDTO : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			paymentModeListRespDTO.setStatus("F");
			paymentModeListRespDTO.setErrorCode("2083");
			paymentModeListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == paymentModeListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			paymentModeListRespDTO = txn.getPaymentModeList(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(paymentModeListRespDTO).build();	
	}
	
	@POST
	@Path("/txn/denomination")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDenomination(@Valid DenominationRequestDTO reqDTO) throws Throwable {
		
		DenominationResponseDTO denominationRespDTO = new DenominationResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			denominationRespDTO.setStatus("F");
			denominationRespDTO.setErrorCode("2073");
			denominationRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation DenominationRequestDTO : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			denominationRespDTO.setStatus("F");
			denominationRespDTO.setErrorCode("2083");
			denominationRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == denominationRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			denominationRespDTO = txn.getDenomination(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(denominationRespDTO).build();	
	}
		
	@POST
	@Path("/txn/payment-details-confirm")
	@RemitAPIAudit 
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPaymentDetails(@Valid PaymentDetailsRequestDTO paymentDetailsRequestDTO, @Context HttpServletRequest httpServletRequest) throws Throwable{
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PaymentDetailsRequestDTO>> violations = validator.validate(paymentDetailsRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PaymentDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + paymentDetailsRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, paymentDetailsRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(paymentDetailsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + paymentDetailsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, paymentDetailsRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + paymentDetailsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, paymentDetailsRequestDTO.getGroupId());
		}
		else
		{
			paymentDetailsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();

			String ip = httpServletRequest.getHeader("x-forwarded-for");      
		   if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {      
			   ip = httpServletRequest.getHeader("Proxy-Client-IP");      
		   }      
		   if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {      
			   ip = httpServletRequest.getHeader("WL-Proxy-Client-IP");      
		   }      
		   if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {      
			   ip = httpServletRequest.getRemoteAddr();      
		   }   
		   
		   ip = (ip == null ? "" : ip); 
		   
		   
		   remitAPIResponseDTO = txn.confirmPaymentDetails(paymentDetailsRequestDTO, ip);
		   
			if("ALN".equals(paymentDetailsRequestDTO.getGroupId()) && "S".equals(remitAPIResponseDTO.getStatus()))
			{
				CommissionDetailsRequestDTO commissionDetailsRequestDTO = new CommissionDetailsRequestDTO();
				commissionDetailsRequestDTO.setRgtn(paymentDetailsRequestDTO.getRgtn());
				commissionDetailsRequestDTO.setGroupId(paymentDetailsRequestDTO.getGroupId());
				commissionDetailsRequestDTO.setRemitType("SEND");
				
				Logger.log("3806 Inside if getPayMode1 : " + paymentDetailsRequestDTO.getPayMode1() + "\n getPayMode2 : " + paymentDetailsRequestDTO.getPayMode2() + "\n getPayMode3 : " + paymentDetailsRequestDTO.getPayMode3() + "\n getPayMode4 : " + paymentDetailsRequestDTO.getPayMode4() + "\n getPayMode5 : " +  paymentDetailsRequestDTO.getPayMode5(), "RemitTransactionServicesRESTImpl.java", "CommisssionCalculationResponseRestImpl", null, Logger.INFO, paymentDetailsRequestDTO.getGroupId());
				
				if("CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode1()) || "CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode2()) || "CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode3()) || "CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode4()) || "CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode5()))
				{
					Logger.log(" Inside if getPayMode1 : " + paymentDetailsRequestDTO.getPayMode1() + "\n getPayMode2 : " + paymentDetailsRequestDTO.getPayMode2() + "\n getPayMode3 : " + paymentDetailsRequestDTO.getPayMode3() + "\n getPayMode4 : " + paymentDetailsRequestDTO.getPayMode4() + "\n getPayMode5 : " +  paymentDetailsRequestDTO.getPayMode5(), "RemitTransactionServicesRESTImpl.java", "CommisssionCalculationResponseRestImpl", null, Logger.INFO, paymentDetailsRequestDTO.getGroupId());
				}
				else
				{
					ComissionManagemrntThreadExecution commissionMgmtExecution = new ComissionManagemrntThreadExecution();
					String commissionCalResponse = commissionMgmtExecution.AllModesOfCommissionCalculation(commissionDetailsRequestDTO);
					
					Logger.log("2081 Commission Calculation Response After ProcessTransaction : " + commissionCalResponse, "RemitTransactionServicesRESTImpl.java", "CommisssionCalculationResponseRestImpl", null, Logger.INFO, paymentDetailsRequestDTO.getGroupId());
				}
			}
		
			
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}

	@POST
	@Path("/txn/payment-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPaymentDetails(@Valid PaymentDetailsRequestDTO paymentDetailsRequestDTO ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PaymentDetailsRequestDTO>> violations = validator.validate(paymentDetailsRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PaymentDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + paymentDetailsRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, paymentDetailsRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(paymentDetailsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + paymentDetailsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, paymentDetailsRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + paymentDetailsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, paymentDetailsRequestDTO.getGroupId());
		}
		else
		{
			paymentDetailsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getPaymentDetails(paymentDetailsRequestDTO);
			
			if("ALN".equals(paymentDetailsRequestDTO.getGroupId()) && "S".equals(remitAPIResponseDTO.getStatus()))
			{
				CommissionDetailsRequestDTO commissionDetailsRequestDTO = new CommissionDetailsRequestDTO();
				commissionDetailsRequestDTO.setRgtn(paymentDetailsRequestDTO.getRgtn());
				commissionDetailsRequestDTO.setGroupId(paymentDetailsRequestDTO.getGroupId());
				commissionDetailsRequestDTO.setRemitType("SEND");
				
				Logger.log("3806 Inside if getPayMode1 : " + paymentDetailsRequestDTO.getPayMode1() + "\n getPayMode2 : " + paymentDetailsRequestDTO.getPayMode2() + "\n getPayMode3 : " + paymentDetailsRequestDTO.getPayMode3() + "\n getPayMode4 : " + paymentDetailsRequestDTO.getPayMode4() + "\n getPayMode5 : " +  paymentDetailsRequestDTO.getPayMode5(), "RemitTransactionServicesRESTImpl.java", "CommisssionCalculationResponseRestImpl", null, Logger.INFO, paymentDetailsRequestDTO.getGroupId());
				
				if("CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode1()) || "CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode2()) || "CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode3()) || "CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode4()) || "CHEQUE".equalsIgnoreCase(paymentDetailsRequestDTO.getPayMode5()))
				{
					Logger.log(" Inside if getPayMode1 : " + paymentDetailsRequestDTO.getPayMode1() + "\n getPayMode2 : " + paymentDetailsRequestDTO.getPayMode2() + "\n getPayMode3 : " + paymentDetailsRequestDTO.getPayMode3() + "\n getPayMode4 : " + paymentDetailsRequestDTO.getPayMode4() + "\n getPayMode5 : " +  paymentDetailsRequestDTO.getPayMode5(), "RemitTransactionServicesRESTImpl.java", "CommisssionCalculationResponseRestImpl", null, Logger.INFO, paymentDetailsRequestDTO.getGroupId());
				}
				else
				{
					ComissionManagemrntThreadExecution commissionMgmtExecution = new ComissionManagemrntThreadExecution();
					String commissionCalResponse = commissionMgmtExecution.AllModesOfCommissionCalculation(commissionDetailsRequestDTO);
					
					Logger.log("2081 Commission Calculation Response After ProcessTransaction : " + commissionCalResponse, "RemitTransactionServicesRESTImpl.java", "CommisssionCalculationResponseRestImpl", null, Logger.INFO, paymentDetailsRequestDTO.getGroupId());
				}
			}
			
			
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/commission-mgmt")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCommissionPaymentsDetails(@Valid CommissionDetailsRequestDTO  commissionDetailsRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CommissionDetailsRequestDTO>> violations = validator.validate(commissionDetailsRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CommissionDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + commissionDetailsRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, commissionDetailsRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Process Request ******************************
			ComissionManagemrntThreadExecution commissionMgmtExecution = new ComissionManagemrntThreadExecution();
			String commisssionApiResponse = commissionMgmtExecution.AllModesOfCommissionCalculation(commissionDetailsRequestDTO);	
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/transfast-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transfastTransaction(@Valid TransfastTxnRequestDTO transfastTxnRequestDTO) throws Throwable {
		

		TransfastTxnResponseDTO remitAPIRespDTO = new TransfastTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastTxnRequestDTO>> violations = validator.validate(transfastTxnRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastTxnRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,transfastTxnRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastTxnRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastTxnRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,transfastTxnRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastTxnRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,transfastTxnRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			transfastTxnRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.transfastTransaction(transfastTxnRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/release-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response releaseTransaction(@Valid TransfastTxnRequestDTO transfastTxnRequestDTO) throws Throwable {
		
		TransfastTxnResponseDTO remitAPIRespDTO = new TransfastTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastTxnRequestDTO>> violations = validator.validate(transfastTxnRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastTxnRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,transfastTxnRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastTxnRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastTxnRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,transfastTxnRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastTxnRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,transfastTxnRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			transfastTxnRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.releaseTransaction(transfastTxnRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/transaction-details-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionDetailsList(@Valid TransactionListRequestDTO txnListReqDto ) {
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionListRequestDTO>> violations = validator.validate(txnListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnListReqDto.getGroupId());
		}
		else
		{
			txnListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			usrDataListRespDTO = txn.getTransactionDetailsList(txnListReqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/txn/get-rate-fetch")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRateFetchDtls(@Valid RateFetchRequestDTO rateFetchRequestDTO ) throws Throwable{
		
		UserDataListResponseDTO remitAPIResponseDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RateFetchRequestDTO>> violations = validator.validate(rateFetchRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RateFetchRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + rateFetchRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, rateFetchRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(rateFetchRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + rateFetchRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, rateFetchRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + rateFetchRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, rateFetchRequestDTO.getGroupId());
		}
		else
		{
			rateFetchRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getRateFetchDetails(rateFetchRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/get-rate-country-wise")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRateCountryWise(@Valid RateFetchRequestDTO rateFetchRequestDTO) throws Throwable{
		
		UserDataListResponseDTO remitAPIResponseDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RateFetchRequestDTO>> violations = validator.validate(rateFetchRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RateFetchRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + rateFetchRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, rateFetchRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(rateFetchRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + rateFetchRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, rateFetchRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + rateFetchRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, rateFetchRequestDTO.getGroupId());
		}
		else
		{
			rateFetchRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getRateCountryWise(rateFetchRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/payment-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response paymentTransaction(@Valid PaymentTransactionRequestDTO requestDto) throws Throwable {
		
		PaymentTransactionResponseDTO remitAPIRespDTO = new PaymentTransactionResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PaymentTransactionRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<PaymentTransactionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation favouriteReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.paymentTransaction(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/vi-america")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaIntegration(@Valid ViAmericaRequestDTO requestDto, @Context HttpServletRequest httpServletRequest) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		// get browser header details and ip address while performing viamericas api 
		
		Map<String, String> result = new HashMap<>();
		
		try
		{
			String ipAddress = "";
			// x-forwarded-for , X-Forwarded-For, User-Agent
			Enumeration<String> headerNames = httpServletRequest.getHeaderNames();
			
			while (headerNames.hasMoreElements()) {
				String key = (String) headerNames.nextElement();
				String value = httpServletRequest.getHeader(key);
				if (key.equalsIgnoreCase("x-forwarded-for")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else if (key.equalsIgnoreCase("True-Client-IP")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else
				{
					result.put(key, value);
				}
			}

			if (ipAddress == null || ipAddress.isEmpty()) {
				ipAddress = httpServletRequest.getRemoteAddr();

				if(httpServletRequest.getLocalAddr().toUpperCase().startsWith("QA"))
					ipAddress = "101.223.255.255"; 
			}

			result.put("Remote-Address", ipAddress);
			
			if(null != result && result.size() > 0)
				requestDto.setHeaderData(result);
		}
		catch(Throwable t)
		{
			Logger.log("error in getting headers ", "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}		
		
		Logger.log("header result : " + result.toString() + "\n requestDto.getHeaderData() : " + requestDto.getHeaderData().toString(), "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.INFO,requestDto.getGroupId().toUpperCase());	
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaIntegration(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/txn/expected-delivery-date")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response computeExpectedDeliveryDate(@Valid ExpectedDeliveryDateRequestDTO expDelDateReqDto) throws Throwable{
		
		ExpectedDeliveryDateResponseDTO expDelDateRespDTO = new ExpectedDeliveryDateResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(expDelDateReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			expDelDateRespDTO.setStatus("F");
			expDelDateRespDTO.setErrorCode("2073");
			expDelDateRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + expDelDateReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, expDelDateReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(expDelDateReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + expDelDateReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, expDelDateReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			expDelDateRespDTO.setStatus("F");
			expDelDateRespDTO.setErrorCode("2083");
			expDelDateRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + expDelDateReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, expDelDateReqDto.getGroupId());
		}
		else
		{
			expDelDateReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == expDelDateRespDTO.getErrorCode())
		{
			//ExchangeRate exRate = new ExchangeRate();
			//remitAPIRespDTO = exRate.getExchangeRate(exRateAPIReqDto);	
			//countryListRespDTO.setStatus("S");
			
			ExchangeRate2 exRate = new ExchangeRate2();
			expDelDateRespDTO = exRate.computeExpectedDeliveryDate(expDelDateReqDto, expDelDateRespDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(expDelDateRespDTO).build();
	}
		

	@POST
	@Path("/txn/wise-create-quote")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseCretaeQuote(@Valid WiseIntegrationRequestDTO wiseIntegrationRequestDTO) throws Throwable{
		
		WiseIntegrationResponseDTO wiseIntegrationResponseDTO = new WiseIntegrationResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseIntegrationRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			wiseIntegrationResponseDTO.setStatus("F");
			wiseIntegrationResponseDTO.setErrorCode("2073");
			wiseIntegrationResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseIntegrationRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseIntegrationRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseIntegrationRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			wiseIntegrationResponseDTO.setStatus("F");
			wiseIntegrationResponseDTO.setErrorCode("2083");
			wiseIntegrationResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseIntegrationRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, wiseIntegrationRequestDTO.getGroupId());
		}
		else
		{
			wiseIntegrationRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == wiseIntegrationResponseDTO.getErrorCode())
		{
			ExchangeRate2 exRate = new ExchangeRate2();
			wiseIntegrationResponseDTO = exRate.wiseCreateQuotes(wiseIntegrationRequestDTO, wiseIntegrationResponseDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(wiseIntegrationResponseDTO).build();
	}	
	
	@POST
	@Path("/txn/getWiseTransactionStatus")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getWiseTransactionStatus(@Valid WiseTransactionStatusRequestDTO wiseTransactionStatusRequestDTO) throws Throwable{
		
		WiseTransactionStatusResponseDTO wiseTransactionStatusResponseDTO = new WiseTransactionStatusResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseTransactionStatusRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			wiseTransactionStatusResponseDTO.setStatus("F");
			wiseTransactionStatusResponseDTO.setErrorCode("2073");
			wiseTransactionStatusResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseTransactionStatusRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, wiseTransactionStatusRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseTransactionStatusRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseTransactionStatusRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, wiseTransactionStatusRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			wiseTransactionStatusResponseDTO.setStatus("F");
			wiseTransactionStatusResponseDTO.setErrorCode("2083");
			wiseTransactionStatusResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseTransactionStatusRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, wiseTransactionStatusRequestDTO.getGroupId());
		}
		else
		{
			wiseTransactionStatusRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == wiseTransactionStatusResponseDTO.getErrorCode())
		{
			ExchangeRate2 exRate = new ExchangeRate2();
			wiseTransactionStatusResponseDTO = exRate.getWiseTransactionStatus(wiseTransactionStatusRequestDTO, wiseTransactionStatusResponseDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(wiseTransactionStatusResponseDTO).build();
	}
	
	@POST
	@Path("/txn/getBankDepositeDetails")
	@RemitAPIAudit
	
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBankDepositeDetails(@Valid WiseBankDepositeDetailsRequestDTO wiseBankDepositeDetailsRequesDTO) throws Throwable{
		
		WiseBankDepositeDetailsResponseDTO wiseBankDepositeDetailsResponseDTO = new WiseBankDepositeDetailsResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseBankDepositeDetailsRequesDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			wiseBankDepositeDetailsResponseDTO.setStatus("F");
			wiseBankDepositeDetailsResponseDTO.setErrorCode("2073");
			wiseBankDepositeDetailsResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseBankDepositeDetailsRequesDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, wiseBankDepositeDetailsRequesDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseBankDepositeDetailsRequesDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseBankDepositeDetailsRequesDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, wiseBankDepositeDetailsRequesDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			wiseBankDepositeDetailsResponseDTO.setStatus("F");
			wiseBankDepositeDetailsResponseDTO.setErrorCode("2083");
			wiseBankDepositeDetailsResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseBankDepositeDetailsRequesDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, wiseBankDepositeDetailsRequesDTO.getGroupId());
		}
		else
		{
			wiseBankDepositeDetailsRequesDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == wiseBankDepositeDetailsResponseDTO.getErrorCode())
		{
			ExchangeRate2 exRate = new ExchangeRate2();
			wiseBankDepositeDetailsResponseDTO = exRate.getBankDepositeDetails(wiseBankDepositeDetailsRequesDTO, wiseBankDepositeDetailsResponseDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(wiseBankDepositeDetailsResponseDTO).build();
	}
	
	@POST
	@Path("/txn/wiseTransferReceipt")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseTransferReceipt(@Valid WiseTransactionStatusRequestDTO wiseTransactionStatusRequestDTO) throws Throwable{
		
		WiseTransactionStatusResponseDTO wiseTransactionStatusResponseDTO = new WiseTransactionStatusResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseTransactionStatusRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			wiseTransactionStatusResponseDTO.setStatus("F");
			wiseTransactionStatusResponseDTO.setErrorCode("2073");
			wiseTransactionStatusResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseTransactionStatusRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, wiseTransactionStatusRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseTransactionStatusRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseTransactionStatusRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, wiseTransactionStatusRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			wiseTransactionStatusResponseDTO.setStatus("F");
			wiseTransactionStatusResponseDTO.setErrorCode("2083");
			wiseTransactionStatusResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseTransactionStatusRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, wiseTransactionStatusRequestDTO.getGroupId());
		}
		else
		{
			wiseTransactionStatusRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == wiseTransactionStatusResponseDTO.getErrorCode())
		{
			ExchangeRate2 exRate = new ExchangeRate2();
			wiseTransactionStatusResponseDTO = exRate.wiseTransferReceipt(wiseTransactionStatusRequestDTO, wiseTransactionStatusResponseDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(wiseTransactionStatusResponseDTO).build();
	}
	
	@POST
	@Path("/txn/sofortTransaction")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response sofortTransaction(@Valid SofotTransactionRequestDTO sofotTransactionRequestDTO) throws Throwable{
		
		SofotTransactionResponseDTO sofotTransactionResponseDTO = new SofotTransactionResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(sofotTransactionRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sofotTransactionResponseDTO.setStatus("F");
			sofotTransactionResponseDTO.setErrorCode("2073");
			sofotTransactionResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + sofotTransactionRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, sofotTransactionRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(sofotTransactionRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + sofotTransactionRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, sofotTransactionRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			sofotTransactionResponseDTO.setStatus("F");
			sofotTransactionResponseDTO.setErrorCode("2083");
			sofotTransactionResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + sofotTransactionRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, sofotTransactionRequestDTO.getGroupId());
		}
		else
		{
			sofotTransactionRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sofotTransactionResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			sofotTransactionResponseDTO = txn.sofortTransaction(sofotTransactionRequestDTO, sofotTransactionResponseDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(sofotTransactionResponseDTO).build();
	}
	
	@POST
	@Path("/txn/viAmericaTransactionValidate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaTransactionValidate(@Valid ViAmericaTxnVerifyRequestDTO viAmericaTxnVerifyRequestDTO) throws Throwable{
		
		ViAmericaTxnVerifyResponseDTO viAmericaTxnVerifyResponseDTO = new ViAmericaTxnVerifyResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(viAmericaTxnVerifyRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			viAmericaTxnVerifyResponseDTO.setStatus("F");
			viAmericaTxnVerifyResponseDTO.setErrorCode("2073");
			viAmericaTxnVerifyResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + viAmericaTxnVerifyRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, viAmericaTxnVerifyRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(viAmericaTxnVerifyRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + viAmericaTxnVerifyRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, viAmericaTxnVerifyRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			viAmericaTxnVerifyResponseDTO.setStatus("F");
			viAmericaTxnVerifyResponseDTO.setErrorCode("2083");
			viAmericaTxnVerifyResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + viAmericaTxnVerifyRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, viAmericaTxnVerifyRequestDTO.getGroupId());
		}
		else
		{
			viAmericaTxnVerifyRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == viAmericaTxnVerifyResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			viAmericaTxnVerifyResponseDTO = txn.viAmericaTransactionValidate(viAmericaTxnVerifyRequestDTO, viAmericaTxnVerifyResponseDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(viAmericaTxnVerifyResponseDTO).build();
	}
	
	@POST
	@Path("/txn/txn-trace-update")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateCustomerCIPTraceNo(@Valid CustomerCIPTraceNoRequestDTO customerCIPTraceNoRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO customerCIPTraceNoResponseDTO = new ViAmericaTxnVerifyResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(customerCIPTraceNoRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			customerCIPTraceNoResponseDTO.setStatus("F");
			customerCIPTraceNoResponseDTO.setErrorCode("2073");
			customerCIPTraceNoResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + customerCIPTraceNoRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, customerCIPTraceNoRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(customerCIPTraceNoRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + customerCIPTraceNoRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, customerCIPTraceNoRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			customerCIPTraceNoResponseDTO.setStatus("F");
			customerCIPTraceNoResponseDTO.setErrorCode("2083");
			customerCIPTraceNoResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + customerCIPTraceNoRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, customerCIPTraceNoRequestDTO.getGroupId());
		}
		else
		{
			customerCIPTraceNoRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == customerCIPTraceNoResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			customerCIPTraceNoResponseDTO = txn.updateCustomerCIPTraceNo(customerCIPTraceNoRequestDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(customerCIPTraceNoResponseDTO).build();
	}
	
	@POST
	@Path("/txn/get-status-list")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStatusList(@Valid RemitAPIRequestDTO remitAPIRequestDTO) throws Throwable{
		
		UserDataListResponseDTO userDataListResponseDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDataListResponseDTO.setStatus("F");
			userDataListResponseDTO.setErrorCode("2073");
			userDataListResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDataListResponseDTO.setStatus("F");
			userDataListResponseDTO.setErrorCode("2083");
			userDataListResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDataListResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			userDataListResponseDTO = txn.getStatusList(remitAPIRequestDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(userDataListResponseDTO).build();
	}
	
	@POST
	@Path("/txn/get-txn-sofort-status")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTxnSofortStatus(@Valid SofotTransactionRequestDTO remitAPIRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getTxnSofortStatus(remitAPIRequestDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIResponseDTO).build();
	}
	
	@POST
	@Path("/txn/validate-ibl-account")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateIBLAccount(@Valid IBLAccountEnquiry remitAPIRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.validateIBLAccount(remitAPIRequestDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIResponseDTO).build();
	}
	
	@POST
	@Path("/txn/sendmode-program-channel-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getGroupCountryCurrencySendModeProgramChannelList(@Valid SendModeProgramChannelReqDTO sendModeProgramChannelReqDto ) throws Throwable{
		
		UserDataListResponseDTO sendModeRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendModeProgramChannelReqDTO>> violations = validator.validate(sendModeProgramChannelReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendModeProgramChannelReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendModeRespDTO.setStatus("F");
			sendModeRespDTO.setErrorCode("2073");
			sendModeRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + sendModeProgramChannelReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, sendModeProgramChannelReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(sendModeProgramChannelReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + sendModeProgramChannelReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, sendModeProgramChannelReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendModeRespDTO.setStatus("F");
			sendModeRespDTO.setErrorCode("2083");
			sendModeRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + sendModeProgramChannelReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, sendModeProgramChannelReqDto.getGroupId());
		}
		else
		{
			sendModeProgramChannelReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendModeRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			sendModeRespDTO = txn.getGroupCountryCurrencySendModeProgramChannelList(sendModeProgramChannelReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendModeRespDTO).build();	
	}

	@POST
	@Path("/txn/get-vi-america-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getViAmericDetails(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.getViAmericDetails(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
		
	@POST
	@Path("/txn/get-RRS-type")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRRSType(@Valid RRSTypeRequestDTO txnReqDto) throws Throwable{
		
		RRSTypeResponseDTO txnRespDto = new RRSTypeResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(txnReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2073");
			txnRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2083");
			txnRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRespDto.getGroupId());
		}
		else
		{
			txnReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnRespDto.getErrorCode())
		{
			ExchangeRate2 exRate = new ExchangeRate2();
			txnRespDto = exRate.getRRSType(txnReqDto);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(txnRespDto).build();
	}
		
	@POST
	@Path("/txn/get-vloume-velocity")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getVloumeVelocityDetails(@Valid RRSTypeRequestDTO txnReqDto) throws Throwable{
		
		VolumeVelocityResponseDTO txnRespDto = new VolumeVelocityResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(txnReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2073");
			txnRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2083");
			txnRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRespDto.getGroupId());
		}
		else
		{
			txnReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnRespDto.getErrorCode())
		{
			ExchangeRate2 exRate = new ExchangeRate2();
			txnRespDto = exRate.getVloumeVelocityDetails(txnReqDto);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(txnRespDto).build();
	}
	
	@POST
	@Path("/txn/vi-america-signup")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaSignup(@Valid ViAmericaRequestDTO requestDto, @Context HttpServletRequest httpServletRequest) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		// get browser header details and ip address while performing viamericas api 
		
		Map<String, String> result = new HashMap<>();
		
		try
		{
			String ipAddress = "";
			// x-forwarded-for , X-Forwarded-For, User-Agent
			Enumeration<String> headerNames = httpServletRequest.getHeaderNames();
			
			while (headerNames.hasMoreElements()) {
				String key = (String) headerNames.nextElement();
				String value = httpServletRequest.getHeader(key);
				if (key.equalsIgnoreCase("x-forwarded-for")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else if (key.equalsIgnoreCase("True-Client-IP")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else
				{
					result.put(key, value);
				}
			}
	
			if (ipAddress == null || ipAddress.isEmpty()) {
				ipAddress = httpServletRequest.getRemoteAddr();
				
				if(httpServletRequest.getLocalAddr().toUpperCase().startsWith("QA"))
					ipAddress = "101.223.255.255"; 
			}
	
			result.put("Remote-Address", ipAddress);
			
			if(null != result && result.size() > 0)
				requestDto.setHeaderData(result);
		}
		catch(Throwable t)
		{
			Logger.log("error in getting headers ", "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}		
		
		Logger.log("header result : " + result.toString() + "\n requestDto.getHeaderData() : " + requestDto.getHeaderData().toString(), "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.INFO,requestDto.getGroupId().toUpperCase());	
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaSignup(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/vi-america-signin")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaSignin(@Valid ViAmericaRequestDTO requestDto, @Context HttpServletRequest httpServletRequest) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller_signin", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller_signin", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller_signin", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		// get browser header details and ip address while performing viamericas api 
		
		Map<String, String> result = new HashMap<>();
		
		try
		{
			String ipAddress = "";
			// x-forwarded-for , X-Forwarded-For, User-Agent
			Enumeration<String> headerNames = httpServletRequest.getHeaderNames();
			
			while (headerNames.hasMoreElements()) {
				String key = (String) headerNames.nextElement();
				String value = httpServletRequest.getHeader(key);
				if (key.equalsIgnoreCase("x-forwarded-for")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else if (key.equalsIgnoreCase("True-Client-IP")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else
				{
					result.put(key, value);
				}
			}

			if (ipAddress == null || ipAddress.isEmpty()) {
				ipAddress = httpServletRequest.getRemoteAddr();

				if(httpServletRequest.getLocalAddr().toUpperCase().startsWith("QA"))
					ipAddress = "101.223.255.255"; 
			}

			result.put("Remote-Address", ipAddress);
			
			if(null != result && result.size() > 0)
				requestDto.setHeaderData(result);
		}
		catch(Throwable t)
		{
			Logger.log("error in getting headers ", "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}		
		
		Logger.log("header result : " + result.toString() + "\n requestDto.getHeaderData() : " + requestDto.getHeaderData().toString(), "RemitTransactionServicesRESTImpl.java", "vi_america_Controller_signin", null, Logger.INFO,requestDto.getGroupId().toUpperCase());	
						
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaSignin(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/vi-america-createlinktoken")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaCreateLinkToken(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaCreateLinkToken(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/vi-america-linktokenexchange")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaLinkTokenExchange(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaLinkTokenExchange(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/vi-america-add-get-bank-accounts")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaAddGetBankAccounts(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaAddGetBankAccounts(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/wise-get-delivery-estimate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDeliveryEstimate(@Valid WiseTransactionStatusRequestDTO wiseTransactionStatusRequestDTO) throws Throwable{
		
		WiseTransactionStatusResponseDTO wiseTransactionStatusResponseDTO = new WiseTransactionStatusResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseTransactionStatusRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			wiseTransactionStatusResponseDTO.setStatus("F");
			wiseTransactionStatusResponseDTO.setErrorCode("2073");
			wiseTransactionStatusResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseTransactionStatusRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, wiseTransactionStatusRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseTransactionStatusRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseTransactionStatusRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, wiseTransactionStatusRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			wiseTransactionStatusResponseDTO.setStatus("F");
			wiseTransactionStatusResponseDTO.setErrorCode("2083");
			wiseTransactionStatusResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseTransactionStatusRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, wiseTransactionStatusRequestDTO.getGroupId());
		}
		else
		{
			wiseTransactionStatusRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == wiseTransactionStatusResponseDTO.getErrorCode())
		{
			ExchangeRate2 exRate = new ExchangeRate2();
			wiseTransactionStatusResponseDTO = exRate.getDeliveryEstimate(wiseTransactionStatusRequestDTO, wiseTransactionStatusResponseDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(wiseTransactionStatusResponseDTO).build();
	}
	
	@POST
	@Path("txn/branch-payment-mode-list")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBranchPaymentModeList(@Valid BranchPaymentModeReqDTO reqDTO) throws Throwable {
		
		BranchPaymentModeRespDTO branchPaymentModeRespDTO = new BranchPaymentModeRespDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			branchPaymentModeRespDTO.setStatus("F");
			branchPaymentModeRespDTO.setErrorCode("2073");
			branchPaymentModeRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			branchPaymentModeRespDTO.setStatus("F");
			branchPaymentModeRespDTO.setErrorCode("2083");
			branchPaymentModeRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == branchPaymentModeRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			branchPaymentModeRespDTO = txn.getBranchPaymentModeList(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(branchPaymentModeRespDTO).build();	
	}

	
	@POST
	@Path("/txn/wise-transfer-receipt-token")
	@RemitAPIAudit
//	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseTransferReceiptToken(@Valid WiseTransactionStatusRequestDTO wiseTransactionStatusRequestDTO) throws Throwable{
		
		WiseTransactionStatusResponseDTO wiseTransactionStatusResponseDTO = new WiseTransactionStatusResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseTransactionStatusRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			wiseTransactionStatusResponseDTO.setStatus("F");
			wiseTransactionStatusResponseDTO.setErrorCode("2073");
			wiseTransactionStatusResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseTransactionStatusRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, wiseTransactionStatusRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseTransactionStatusRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseTransactionStatusRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, wiseTransactionStatusRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			wiseTransactionStatusResponseDTO.setStatus("F");
			wiseTransactionStatusResponseDTO.setErrorCode("2083");
			wiseTransactionStatusResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseTransactionStatusRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, wiseTransactionStatusRequestDTO.getGroupId());
		}
		else
		{
			wiseTransactionStatusRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == wiseTransactionStatusResponseDTO.getErrorCode())
		{
			ExchangeRate2 exRate = new ExchangeRate2();
			wiseTransactionStatusResponseDTO = exRate.wiseTransferReceiptToken(wiseTransactionStatusRequestDTO, wiseTransactionStatusResponseDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(wiseTransactionStatusResponseDTO).build();
	}
	
	@POST
	@Path("/txn/get-routing-rule-agent")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRoutingRuleAgent(@Valid RoutingEngineRuleRequestDTO routingEngineRuleRequestDTO) throws Throwable{
		
		RoutingEngineRuleResponseDTO routingEngineRuleResponseDTO = new RoutingEngineRuleResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(routingEngineRuleRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			routingEngineRuleResponseDTO.setStatus("F");
			routingEngineRuleResponseDTO.setErrorCode("2073");
			routingEngineRuleResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + routingEngineRuleRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, routingEngineRuleRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(routingEngineRuleRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + routingEngineRuleRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, routingEngineRuleRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			routingEngineRuleResponseDTO.setStatus("F");
			routingEngineRuleResponseDTO.setErrorCode("2083");
			routingEngineRuleResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + routingEngineRuleRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, routingEngineRuleRequestDTO.getGroupId());
		}
		else
		{
			routingEngineRuleRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == routingEngineRuleResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			routingEngineRuleResponseDTO = txn.getRoutingRuleAgent(routingEngineRuleRequestDTO);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(routingEngineRuleResponseDTO).build();
	}
	
	@POST
	@Path("/txn/vi-america-sender-balance-chcek")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaSenderBalanceCheck(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaSenderBalanceCheck(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/vi-america-best-rates")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaBestRates(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		ViAmericaCalculateCostResponseDTO remitAPIRespDTO = new ViAmericaCalculateCostResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaBestRates(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@PermitAll
	@Path("/txn/one-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response oneTransaction(@Valid OneTransactionRequestDTO txnReqDto, @Context HttpServletRequest request) throws Throwable{
		
		OneTransactionResponseDTO txnRespDto = new OneTransactionResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(txnReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2073");
			txnRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation TransactionRequestDTO : " + txnReqDto + "\n exRateAPIRespDTO : " + txnRespDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}		
		
		
		// get browser details and ip address while performing transaction 
		if ("HDFC".equals(txnReqDto.getGroupId())) {
			try {
				String ipAddress = "";
				String deviceDetails = "";
				// x-forwarded-for , X-Forwarded-For, User-Agent
				Enumeration<String> headerNames = request.getHeaderNames();
				while (headerNames.hasMoreElements()) {
					String key = headerNames.nextElement();
					if (key.equalsIgnoreCase("x-forwarded-for")) {
						ipAddress = request.getHeader(key);
					} else if (key.equalsIgnoreCase("User-Agent")) {
						deviceDetails = request.getHeader(key);
					}
				}

				if (ipAddress == null || ipAddress.isEmpty()) {
					ipAddress = request.getRemoteAddr();
				}

				txnReqDto.setIpAddress(ipAddress);
				txnReqDto.setDeviceDetails(deviceDetails);
			} catch (Throwable t) {
				Logger.log("Error occurred while getting cleint details ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnReqDto.getGroupId());
			}
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2083");
			txnRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRespDto.getGroupId());
		}
		else
		{
			txnReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnRespDto.getErrorCode())
		{
			ExchangeRate2 exRate = ExchangeRate2.getExchangeRate2Object(txnReqDto.getGroupId());
			txnRespDto = exRate.oneTransaction(txnReqDto, txnRespDto);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(txnRespDto).build();
	}
	
	@POST
	@PermitAll
	@Path("/txn/one-transactionV2")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response oneTransactionV2(@Valid OneTransactionRequestDTO txnReqDto, @Context HttpServletRequest request) throws Throwable{
		
		OneTransactionResponseDTO txnRespDto = new OneTransactionResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(txnReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2073");
			txnRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation TransactionRequestDTO : " + txnReqDto + "\n exRateAPIRespDTO : " + txnRespDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}		
			
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2083");
			txnRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRespDto.getGroupId());
		}
		else
		{
			txnReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnRespDto.getErrorCode())
		{
			ExchangeRate2 exRate = ExchangeRate2.getExchangeRate2Object(txnReqDto.getGroupId());
			txnRespDto = exRate.oneTransaction2(txnReqDto, txnRespDto);
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(txnRespDto).build();
	}
	
	@POST
	@Path("/txn/agency-locator-List")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAgencyLocatorList(@Valid RoutingRulesReqDTO reqDto ) throws Throwable {
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RoutingRulesReqDTO>> violations = validator.validate(reqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RoutingRulesReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDto.getGroupId());
		}
		else
		{
			reqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			usrDataListRespDTO = txn.getAgencyLocatorList(reqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	

	@POST
	@Path("/txn/agency-locator-List-md")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAgencyLocatorListForCashPayoutPartner(@Valid RoutingRulesReqDTO reqDto ) throws Throwable {
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RoutingRulesReqDTO>> violations = validator.validate(reqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RoutingRulesReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDto.getGroupId());
		}
		else
		{
			reqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
		//	reqDto.setAgencyId("NA");
			usrDataListRespDTO = txn.getAgencyLocatorList(reqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/txn/add-invoice-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addInvoiceDetails(@Valid InvoiceDetailsRequestDTO invoiceDtlsRequestDTO ) throws Throwable{	
		
		//RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		RemitAPIResponseDTO invoiceResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<InvoiceDetailsRequestDTO>> violations = validator.validate(invoiceDtlsRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<InvoiceDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			invoiceResponseDTO.setStatus("F");
			invoiceResponseDTO.setErrorCode("2073");
			invoiceResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + invoiceDtlsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,invoiceDtlsRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(invoiceDtlsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + invoiceDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,invoiceDtlsRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			invoiceResponseDTO.setStatus("F");
			invoiceResponseDTO.setErrorCode("2083");
			invoiceResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + invoiceDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,invoiceDtlsRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			invoiceDtlsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == invoiceResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			invoiceResponseDTO = txn.addInvoiceDetails(invoiceDtlsRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(invoiceResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/mastercard-payment")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response masterCardPaymentAPI(@Valid MastercardPaymentRequestDTO masterCardDtlsRequestDTO ) throws Throwable{	
		
		//RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		MasterCardPaymentResponseDTO remitAPIResponseDTO = new MasterCardPaymentResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<MastercardPaymentRequestDTO>> violations = validator.validate(masterCardDtlsRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<MastercardPaymentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + masterCardDtlsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(masterCardDtlsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			masterCardDtlsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getMastercardPaymentDetails(masterCardDtlsRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/mastercard-quote")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response masterCardQuoteAPI(@Valid MastercardPaymentRequestDTO masterCardDtlsRequestDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		//RemitAPIResponseDTO invoiceResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<MastercardPaymentRequestDTO>> violations = validator.validate(masterCardDtlsRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<MastercardPaymentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + masterCardDtlsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(masterCardDtlsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			masterCardDtlsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getMastercardQuoteDetails(masterCardDtlsRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/mastercard-trans-ref")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response masterCardPaymentByTransRefNumber(@Valid MastercardPaymentRequestDTO masterCardDtlsRequestDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		//RemitAPIResponseDTO invoiceResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<MastercardPaymentRequestDTO>> violations = validator.validate(masterCardDtlsRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<MastercardPaymentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + masterCardDtlsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(masterCardDtlsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			masterCardDtlsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getMastercardPaymentByTransRefNumber(masterCardDtlsRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/mastercard-trans-id")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response masterCardPaymentByTransId(@Valid MastercardPaymentRequestDTO masterCardDtlsRequestDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		//RemitAPIResponseDTO invoiceResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<MastercardPaymentRequestDTO>> violations = validator.validate(masterCardDtlsRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<MastercardPaymentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + masterCardDtlsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(masterCardDtlsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			masterCardDtlsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getMastercardPaymentByTransId(masterCardDtlsRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/mastercard-pull-rate")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response masterCardPullRateAPI(@Valid MastercardPaymentRequestDTO masterCardDtlsRequestDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		//RemitAPIResponseDTO invoiceResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<MastercardPaymentRequestDTO>> violations = validator.validate(masterCardDtlsRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<MastercardPaymentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + masterCardDtlsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(masterCardDtlsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			masterCardDtlsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getMastercardPullRate(masterCardDtlsRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/mastercard-push-rate")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response masterCardPushRateAPI(@Valid MastercardPaymentRequestDTO masterCardDtlsRequestDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		//RemitAPIResponseDTO invoiceResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<MastercardPaymentRequestDTO>> violations = validator.validate(masterCardDtlsRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<MastercardPaymentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + masterCardDtlsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(masterCardDtlsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,masterCardDtlsRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + masterCardDtlsRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,masterCardDtlsRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			masterCardDtlsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.getMastercardPushRate(masterCardDtlsRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/usr-invoice-review-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getInvoiceReviewDetail(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		InvoiceReviewResponseDTO invReviewRespDto = new InvoiceReviewResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			invReviewRespDto.setStatus("F");
			invReviewRespDto.setErrorCode("2073");
			invReviewRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, invReviewRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, invReviewRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			invReviewRespDto.setStatus("F");
			invReviewRespDto.setErrorCode("2083");
			invReviewRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, invReviewRespDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == invReviewRespDto.getErrorCode())
		{
			Transactions txn = new Transactions();
			invReviewRespDto = txn.getInvoiceReviewDetail(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(invReviewRespDto).build();
	}

	@POST
	@Path("/txn/vi-america-send-otp")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaSendOtp(@Valid ViAmericaRequestDTO requestDto, @Context HttpServletRequest httpServletRequest) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_sendotp_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_sendotp_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_sendotp_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		// get browser header details and ip address while performing viamericas api 
		
		Map<String, String> result = new HashMap<>();
		
		try
		{
			String ipAddress = "";
			// x-forwarded-for , X-Forwarded-For, User-Agent
			Enumeration<String> headerNames = httpServletRequest.getHeaderNames();
			
			while (headerNames.hasMoreElements()) {
				String key = (String) headerNames.nextElement();
				String value = httpServletRequest.getHeader(key);
				if (key.equalsIgnoreCase("x-forwarded-for")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else if (key.equalsIgnoreCase("True-Client-IP")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else
				{
					result.put(key, value);
				}
			}

			if (ipAddress == null || ipAddress.isEmpty()) {
				ipAddress = httpServletRequest.getRemoteAddr();
				
				if(httpServletRequest.getLocalAddr().toUpperCase().startsWith("QA"))
					ipAddress = "101.223.255.255"; 
			}

			result.put("Remote-Address", ipAddress);
			
			if(null != result && result.size() > 0)
				requestDto.setHeaderData(result);
		}
		catch(Throwable t)
		{
			Logger.log("error in getting headers ", "RemitTransactionServicesRESTImpl.java", "vi_america_sendotp_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}		
		
		Logger.log("header result : " + result.toString() + "\n requestDto.getHeaderData() : " + requestDto.getHeaderData().toString(), "RemitTransactionServicesRESTImpl.java", "vi_america_sendotp_Controller", null, Logger.INFO,requestDto.getGroupId().toUpperCase());	
					
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaSendOtp(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}

	@POST
	@Path("/txn/vi-america-verify-otp")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaVerifyOtp(@Valid ViAmericaRequestDTO requestDto, @Context HttpServletRequest httpServletRequest) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_verifyotp_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_verifyotp_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_verifyotp_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		// get browser header details and ip address while performing viamericas api 
		
		Map<String, String> result = new HashMap<>();
		
		try
		{
			String ipAddress = "";
			// x-forwarded-for , X-Forwarded-For, User-Agent
			Enumeration<String> headerNames = httpServletRequest.getHeaderNames();
			
			while (headerNames.hasMoreElements()) {
				String key = (String) headerNames.nextElement();
				String value = httpServletRequest.getHeader(key);
				if (key.equalsIgnoreCase("x-forwarded-for")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else if (key.equalsIgnoreCase("True-Client-IP")) {
					ipAddress = httpServletRequest.getHeader(key);
				}
				else
				{
					result.put(key, value);
				}
			}

			if (ipAddress == null || ipAddress.isEmpty()) {
				ipAddress = httpServletRequest.getRemoteAddr();
				
				if(httpServletRequest.getLocalAddr().toUpperCase().startsWith("QA"))
					ipAddress = "101.223.255.255"; 
			}

			result.put("Remote-Address", ipAddress);
			
			if(null != result && result.size() > 0)
				requestDto.setHeaderData(result);
		}
		catch(Throwable t)
		{
			Logger.log("error in getting headers ", "RemitTransactionServicesRESTImpl.java", "vi_america_verifyotp_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}		
		
		Logger.log("header result : " + result.toString() + "\n requestDto.getHeaderData() : " + requestDto.getHeaderData().toString(), "RemitTransactionServicesRESTImpl.java", "vi_america_verifyotp_Controller", null, Logger.INFO,requestDto.getGroupId().toUpperCase());	
				
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaVerifyOtp(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
		
	@POST
	@Path("/txn/company-receiver-review-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRecvCompanyReviewDetail(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		CompanyReceiverReviewResponseDTO compRecvReviewRespDto = new CompanyReceiverReviewResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			compRecvReviewRespDto.setStatus("F");
			compRecvReviewRespDto.setErrorCode("2073");
			compRecvReviewRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, compRecvReviewRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, compRecvReviewRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			compRecvReviewRespDto.setStatus("F");
			compRecvReviewRespDto.setErrorCode("2083");
			compRecvReviewRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, compRecvReviewRespDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == compRecvReviewRespDto.getErrorCode())
		{
			Transactions txn = new Transactions();
			compRecvReviewRespDto = txn.getCompanyRecvReviewDetail(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(compRecvReviewRespDto).build();
	}


	@POST
	@Path("/txn/vi-america-calculate-cost")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaCalculatecost(@Valid ViAmericaCountryRequestDTO requestDto) throws Throwable {
		
		ViAmericaCalculateCostResponseDTO remitAPIRespDTO = new ViAmericaCalculateCostResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaCalculateCost(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}

	@POST
	@Path("/txn/vi-america-get-funding-accounts")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaGetFundingAccounts(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		ViAmericaResponseDTO remitAPIRespDTO = new ViAmericaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaGetFundingAccounts(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-agency-transaction-type")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAgencyTransactionType(@Valid TransactionTypeRequestDTO transactionTypeAPIReqDto) throws Throwable{
		
 		UserDataListResponseDTO	transactionTypeRespDTO =new UserDataListResponseDTO();
 		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionTypeRequestDTO>> violations = validator.validate(transactionTypeAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionTypeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			transactionTypeRespDTO.setStatus("F");
			transactionTypeRespDTO.setErrorCode("2073");
			transactionTypeRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transactionTypeAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, transactionTypeAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transactionTypeAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transactionTypeAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, transactionTypeAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			transactionTypeRespDTO.setStatus("F");
			transactionTypeRespDTO.setErrorCode("2083");
			transactionTypeRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transactionTypeAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, transactionTypeAPIReqDto.getGroupId());
		}
		else
		{
			transactionTypeAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == transactionTypeRespDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			transactionTypeRespDTO = txn.getTransactionType(transactionTypeAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(transactionTypeRespDTO).build();	
	}

	@POST
	@Path("/txn/viamerica-transaction-activity")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaTransactionActivity(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaTransactionActivity(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/vi-america-price-quote")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viAmericaPriceQuote(@Valid ViAmericaCountryRequestDTO requestDto) throws Throwable {
		
		ViAmericaCalculateCostResponseDTO remitAPIRespDTO = new ViAmericaCalculateCostResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "vi_america_Controller", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.viAmericaPriceQuote(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("txn/duplicate-txn-check")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkDuplicateTxnExist(@Valid DuplicateTxnRequestDTO reqDTO) throws Throwable {
		
		DuplicateTxnResDTO dupTxnResDTO = new DuplicateTxnResDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			dupTxnResDTO.setStatus("F");
			dupTxnResDTO.setErrorCode("2073");
			dupTxnResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			dupTxnResDTO.setStatus("F");
			dupTxnResDTO.setErrorCode("2083");
			dupTxnResDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == dupTxnResDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			dupTxnResDTO = txn.checkDuplicateTxnExist(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(dupTxnResDTO).build();	
	}
	
	@POST
	@Path("/txn/usr-pending-invoice-list")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserPendingInvoiceList(@Valid InvoiceDetailsRequestDTO remitAPIReqDto) throws Throwable {
		
		InvoicePendingListResponseDTO invReviewRespDto = new InvoicePendingListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			invReviewRespDto.setStatus("F");
			invReviewRespDto.setErrorCode("2073");
			invReviewRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, invReviewRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, invReviewRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			invReviewRespDto.setStatus("F");
			invReviewRespDto.setErrorCode("2083");
			invReviewRespDto.setErrorMessage("Invoice Details Not Found");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, invReviewRespDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == invReviewRespDto.getErrorCode())
		{
			Transactions txn = new Transactions();
			invReviewRespDto = txn.getUserPendingInvoiceList(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(invReviewRespDto).build();
	}
	
	@POST
	@Path("/txn/usr-pending-invoice-data")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserPendingInvoiceData(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		InvoiceReviewResponseDTO compRecvReviewRespDto = new InvoiceReviewResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			compRecvReviewRespDto.setStatus("F");
			compRecvReviewRespDto.setErrorCode("2073");
			compRecvReviewRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, compRecvReviewRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, compRecvReviewRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			compRecvReviewRespDto.setStatus("F");
			compRecvReviewRespDto.setErrorCode("2083");
			compRecvReviewRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, compRecvReviewRespDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == compRecvReviewRespDto.getErrorCode())
		{
			Transactions txn = new Transactions();
			compRecvReviewRespDto = txn.getUserInvPendingData(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(compRecvReviewRespDto).build();
	}
		
	@POST
	@Path("/txn/rfx-cancel-deal")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response rfxCancelDeal(@Valid TransactionRefNoRequestDTO txnRefNoReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionRefNoRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionRefNoRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.rfxCancelDeal(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}	
	
	
	
	@POST
	@Path("/txn/get-deal-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDealDeatils(@Valid DealDetailsRequestDTO DealDetailsRequestDTO) throws Throwable{
		
 		UserDataListResponseDTO	DealDetailsRespDTO =new UserDataListResponseDTO();
 		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<DealDetailsRequestDTO>> violations = validator.validate(DealDetailsRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<DealDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			DealDetailsRespDTO.setStatus("F");
			DealDetailsRespDTO.setErrorCode("2073");
			DealDetailsRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + DealDetailsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, DealDetailsRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(DealDetailsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + DealDetailsRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, DealDetailsRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			DealDetailsRespDTO.setStatus("F");
			DealDetailsRespDTO.setErrorCode("2083");
			DealDetailsRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + DealDetailsRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, DealDetailsRequestDTO.getGroupId());
		}
		else
		{
			DealDetailsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == DealDetailsRespDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			DealDetailsRespDTO = txn.getDealDetails(DealDetailsRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(DealDetailsRespDTO).build();	
	}
	
	
	@POST
	@Path("/txn/get-agent-cover-fund-balance")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAgencyBalanceDeatils(@Valid AgencyBalanceRequestDTO AgencyBalanceRequestDTO) throws Throwable{
		
 		UserDataListResponseDTO	AgencyBalDetailsRespDTO =new UserDataListResponseDTO();
 		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AgencyBalanceRequestDTO>> violations = validator.validate(AgencyBalanceRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AgencyBalanceRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			AgencyBalDetailsRespDTO.setStatus("F");
			AgencyBalDetailsRespDTO.setErrorCode("2073");
			AgencyBalDetailsRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + AgencyBalanceRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, AgencyBalanceRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(AgencyBalanceRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + AgencyBalanceRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, AgencyBalanceRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			AgencyBalDetailsRespDTO.setStatus("F");
			AgencyBalDetailsRespDTO.setErrorCode("2083");
			AgencyBalDetailsRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + AgencyBalanceRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, AgencyBalanceRequestDTO.getGroupId());
		}
		else
		{
			AgencyBalanceRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == AgencyBalDetailsRespDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			AgencyBalDetailsRespDTO = txn.getAgencyBalanceDetails(AgencyBalanceRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(AgencyBalDetailsRespDTO).build();	
	}
	
	@POST
	@PermitAll
	@Path("/txn/one-remit-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response oneRemitTransaction(@Valid OneRemitTransactionRequestDTO txnReqDto, @Context HttpServletRequest request) throws Throwable{
		
		OneRemitTransactionResponseDTO txnRespDto = new OneRemitTransactionResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(txnReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2073");
			txnRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation TransactionRequestDTO : " + txnReqDto + "\n exRateAPIRespDTO : " + txnRespDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}		
		
		
		// get browser details and ip address while performing transaction 
		if ("HDFC".equals(txnReqDto.getGroupId())) {
			try {
				String ipAddress = "";
				String deviceDetails = "";
				// x-forwarded-for , X-Forwarded-For, User-Agent
				Enumeration<String> headerNames = request.getHeaderNames();
				while (headerNames.hasMoreElements()) {
					String key = headerNames.nextElement();
					if (key.equalsIgnoreCase("x-forwarded-for")) {
						ipAddress = request.getHeader(key);
					} else if (key.equalsIgnoreCase("User-Agent")) {
						deviceDetails = request.getHeader(key);
					}
				}

				if (ipAddress == null || ipAddress.isEmpty()) {
					ipAddress = request.getRemoteAddr();
				}

				txnReqDto.setIpAddress(ipAddress);
			} catch (Throwable t) {
				Logger.log("Error occurred while getting cleint details ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnReqDto.getGroupId());
			}
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2083");
			txnRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRespDto.getGroupId());
		}
		else
		{
			txnReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnRespDto.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnRespDto = txn.oneRemitTransaction(txnReqDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(txnRespDto).build();
	}
	
	@POST
	@Path("/txn/get-payinvoice-transaction")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPayInvoiceTxnDtls(@Valid PayInvoiceTxnRequestDTO txnRefNoReqDto ) throws Throwable {
		
		PayInvoiceTxnResponseDTO txnDataRespDTO = new PayInvoiceTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PayInvoiceTxnRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PayInvoiceTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.getPayInvoiceTransactionDtls(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/txn/get-send-txn-status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSendTxnStaus(@Valid TransfastStatusRequestDTO requestDTO) throws Throwable{
		
		TransfastStatusResponseDTO	responseDTO =new TransfastStatusResponseDTO();
 		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastStatusRequestDTO>> violations = validator.validate(requestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastStatusRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDTO.getGroupId());
		}
		else
		{
			requestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			responseDTO = txn.getTransfastTxnSendStatus(requestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/txn/get-recv-txn-status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRevTxnStaus(@Valid TransfastStatusRequestDTO requestDTO) throws Throwable{
		
		TransfastStatusResponseDTO	responseDTO =new TransfastStatusResponseDTO();
 		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastStatusRequestDTO>> violations = validator.validate(requestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastStatusRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDTO.getGroupId());
		}
		else
		{
			requestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			responseDTO = txn.getTransfastTxnRecvStatus(requestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/txn/put-payinvoice-transaction")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response putPayInvoiceTxn(@Valid PutInvoiceTxnRequestDTO txnRefNoReqDto ) throws Throwable {
		
		PutInvoiceTxnResponseDTO txnDataRespDTO = new PutInvoiceTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PutInvoiceTxnRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PutInvoiceTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.putPayInvoiceTransaction(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/txn/delete-payinvoice-transaction")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deletePayInvoiceTxn(@Valid TransfastStatusRequestDTO requestDTO) throws Throwable{
		
		TransfastStatusResponseDTO	responseDTO =new TransfastStatusResponseDTO();
 		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastStatusRequestDTO>> violations = validator.validate(requestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastStatusRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDTO.getGroupId());
		}
		else
		{
			requestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			responseDTO = txn.deletePayInvoiceTxn(requestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/txn/transfast-fetch-rate")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransfastFetchRate(@Valid TransfFetchRateReqDTO requestDto) throws Throwable {
		
		TransfFetchRateRespDTO respDto = new TransfFetchRateRespDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfFetchRateReqDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfFetchRateReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			respDto.setStatus("F");
			respDto.setErrorCode("2073");
			respDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			respDto.setStatus("F");
			respDto.setErrorCode("2083");
			respDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == respDto.getErrorCode())
		{
			Transactions txn = new Transactions();
			respDto = txn.getTransfastFetchRate(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(respDto).build();	
	}
	
	@POST
	@Path("/txn/via-promo-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getViaPromoList(@Valid RemitAPIRequestDTO requestDto) throws Throwable{
		
		RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			responseDTO = txn.getViaPromoList(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	

	}
	
	@POST
	@Path("/txn/reg-customer-complaint")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response customercareComplaints(@Valid CustomercareComplaintRequestDTO requestDTO) throws Throwable{
		
		CustomercareComplaintResponseDTO	responseDTO =new CustomercareComplaintResponseDTO();
 		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CustomercareComplaintRequestDTO>> violations = validator.validate(requestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CustomercareComplaintRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDTO.getGroupId());
		}
		else
		{
			requestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			responseDTO = txn.customercareComplaint(requestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	
	
	@POST
	@Path("/txn/agency-txn-history")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAgencyTransactionHistoryDetailsList(@Valid TransactionListRequestDTO txnListReqDto ) {
		
		
		UserDataListResponseDTO agencyTxnHistRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionListRequestDTO>> violations = validator.validate(txnListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			agencyTxnHistRespDTO.setStatus("F");
			agencyTxnHistRespDTO.setErrorCode("2073");
			agencyTxnHistRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnListReqDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, txnListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			agencyTxnHistRespDTO.setStatus("F");
			agencyTxnHistRespDTO.setErrorCode("2083");
			agencyTxnHistRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnListReqDto.getGroupId());
		}
		else
		{
			txnListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == agencyTxnHistRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			agencyTxnHistRespDTO = txn.getAgencyTxnHistoryDetailsList(txnListReqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(agencyTxnHistRespDTO).build();
	}

	
	@POST
	@Path("/txn/transaction-lookup")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionLookupList(@Valid TransactionListRequestDTO txnListReqDto ) {
		
		
		UserDataListResponseDTO txnLookupListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionListRequestDTO>> violations = validator.validate(txnListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnLookupListRespDTO.setStatus("F");
			txnLookupListRespDTO.setErrorCode("2073");
			txnLookupListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnListReqDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, txnListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnLookupListRespDTO.setStatus("F");
			txnLookupListRespDTO.setErrorCode("2083");
			txnLookupListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnListReqDto.getGroupId());
		}
		else
		{
			txnListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnLookupListRespDTO.getErrorCode())
		{
			Logger.log("before calling getTransactionLookupList() : " +txnListReqDto.getUserId(),  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());
			ArrayList resultAgencyTokan = new ArrayList();
			RGUserController usrCntrl = new RGUserController();
			String agencyToken="";	
			try
			{
				resultAgencyTokan = usrCntrl.getAgencyToken(txnListReqDto.getGroupId(), txnListReqDto.getAgencyToken(),txnListReqDto.getAgencyId());

				if(resultAgencyTokan != null && resultAgencyTokan.size() > 0)
				{
					String [] temp	= (String [])resultAgencyTokan.get(0);
					agencyToken=temp[1];
				}
			}
			catch(Throwable t)
			{
				Logger.log("getAgencyTokan ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,txnListReqDto.getGroupId());
			}

			Logger.log("after calling getTransactionLookupList() agencyToken : " +agencyToken,  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());

			if (agencyToken != null && !agencyToken.equals("")) {
			    Transactions txn = new Transactions();
			    txnLookupListRespDTO = txn.getTransactionLookupList(txnListReqDto);
			}
			else
			{
				txnLookupListRespDTO.setStatus("F");
				txnLookupListRespDTO.setErrorCode("9005");
				txnLookupListRespDTO.setErrorMessage("invalid agency token");
 			} 	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(txnLookupListRespDTO).build();
	}
	
	
	@POST
	@Path("/txn/transaction-lookup_v2")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionLookupListV2(@Valid TransactionListRequestDTO txnListReqDto, @Context HttpServletRequest httpServletRequest) {
		
		
		UserDataListResponseDTO txnLookupListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		AlfaNowIntegrations alfanowIntegrationCntrl = new AlfaNowIntegrations();
		RGUserController usrCntrl = new RGUserController();
		Validator validator = factory.getValidator();
		boolean isTxnAvailable = false;
		Set<ConstraintViolation<TransactionListRequestDTO>> violations = validator.validate(txnListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnLookupListRespDTO.setStatus("F");
			txnLookupListRespDTO.setErrorCode("2073");
			txnLookupListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnListReqDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, txnListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnLookupListRespDTO.setStatus("F");
			txnLookupListRespDTO.setErrorCode("2083");
			txnLookupListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnListReqDto.getGroupId());
		}
		else
		{
			txnListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnLookupListRespDTO.getErrorCode())
		{
			String availableRGTN = "";
			try {
				
				availableRGTN = alfanowIntegrationCntrl.getRgtnFromTxnRefNo(txnListReqDto.getGroupId(),txnListReqDto.getTxnRefNo());
				Logger.log( "\n 9095 getDisbursementPayoutDetails3  \n getRgtnFromTxnRefNo : isTxnAvailable - " + availableRGTN, "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);

				if(availableRGTN != null && !"".equals(availableRGTN))
				{
					isTxnAvailable = true;
				}

			} catch (Throwable t) {
				Logger.log("Error in updateDisbursementPayoutStatus in getRgtnFromTxnRefNo", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
			}
			
			Logger.log("\n 9106 isTxnAvailable : " + isTxnAvailable ,  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());
			if(isTxnAvailable)
			{
					
				Logger.log("\n 9045 before calling getTransactionLookupList() : " +txnListReqDto.getUserId(),  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());
				ArrayList resultAgencyTokan = new ArrayList();
				ArrayList resultAgencyAllowedIPListConf = new ArrayList();
				
				String agencyToken = "", allowedIPListConfigured = "", allowedIPListConfiguredFlag = "N";
				try
				{
					resultAgencyTokan = usrCntrl.getAgencyToken(txnListReqDto.getGroupId(), txnListReqDto.getAgencyToken(),txnListReqDto.getAgencyId());
	
					if(resultAgencyTokan != null && resultAgencyTokan.size() > 0)
					{
						String [] temp	= (String [])resultAgencyTokan.get(0);
						agencyToken=temp[1];
					}
				}
				catch(Throwable t)
				{
					Logger.log("\n 9061 getAgencyTokan ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,txnListReqDto.getGroupId());
				}
				
				Logger.log("\n 9064 after calling updateDisbursementPayoutStatus() requestDto.getIpAddress() : " + txnListReqDto.getIpAddress() + "\n condition :" + (allowedIPListConfigured.indexOf(","+txnListReqDto.getIpAddress()+",")), "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());
				
				String requestHeaderIPAddress = "";
				try
				{				
					// x-forwarded-for , X-Forwarded-For, User-Agent
					Enumeration<String> headerNames = httpServletRequest.getHeaderNames();
					
					while (headerNames.hasMoreElements()) {
						String key = (String) headerNames.nextElement();
						String value = httpServletRequest.getHeader(key);
						if (key.equalsIgnoreCase("x-forwarded-for")) {
							requestHeaderIPAddress = httpServletRequest.getHeader(key);
						}
						else if (key.equalsIgnoreCase("True-Client-IP")) {
							requestHeaderIPAddress = httpServletRequest.getHeader(key);
						} 
					}
					Logger.log("\n 9083 requestHeaderIPAddress : " + requestHeaderIPAddress   ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,txnListReqDto.getGroupId());
	
					if (requestHeaderIPAddress == null || requestHeaderIPAddress.isEmpty()) {
						requestHeaderIPAddress = httpServletRequest.getRemoteAddr(); 
					}
				}
				catch(Throwable t)
				{
					Logger.log("\n 9091 error in getting headers ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,txnListReqDto.getGroupId().toUpperCase());		
				}
				Logger.log("\n 9093 requestHeaderIPAddress : " + requestHeaderIPAddress   ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,txnListReqDto.getGroupId());
				
				ArrayList getTxnDetailsLst4 = new ArrayList();
				try {				
					getTxnDetailsLst4 = alfanowIntegrationCntrl.getCheckReqAgencyCountryCodeAndTxnRecvCountryCode(txnListReqDto.getTxnRefNo(), txnListReqDto.getGroupId(), txnListReqDto.getAgencyId());
					Logger.log( "\n 9144 getCheckReqAgencyCountryCodeAndTxnRecvCountryCode  \n getTxnDetailsLst4 : " + getTxnDetailsLst4.size(), "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);
	
				} catch (Throwable t) {
					Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
				}
				
				try {
					resultAgencyAllowedIPListConf = usrCntrl.getAgencyAllowedIPListConf(txnListReqDto.getGroupId(), txnListReqDto.getAgencyToken(), txnListReqDto.getAgencyId());
	
					if (resultAgencyAllowedIPListConf != null && resultAgencyAllowedIPListConf.size() > 0) {
						String[] temp = (String[]) resultAgencyAllowedIPListConf.get(0);
						allowedIPListConfigured = temp[3];
					}	
					
					//if(allowedIPListConfigured != null && !"".equals(allowedIPListConfigured) && allowedIPListConfigured.indexOf(","+requestHeaderIPAddress+",") >= 0) {
					//	allowedIPListConfiguredFlag = "Y"; 
					//}
					if (allowedIPListConfigured == null || allowedIPListConfigured.isEmpty() || (allowedIPListConfigured.contains(requestHeaderIPAddress))) {
						allowedIPListConfiguredFlag = "Y"; 
					} else {
						allowedIPListConfiguredFlag = "N";
					}
					
				} catch (Throwable t) {
					Logger.log("\n 9078 getAgencyTokan ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());
				}
	
				Logger.log("\n 59081 after calling updateDisbursementPayoutStatus() allowedIPListConfigured : " + allowedIPListConfigured + "\n requestDto.getIpAddress() : " + txnListReqDto.getIpAddress() ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,txnListReqDto.getGroupId());
				
				ArrayList getTxnDetailsLst = new ArrayList();
				int txnStatus = 0;
				try {
					getTxnDetailsLst = alfanowIntegrationCntrl.getDisbursementPayoutDetails4(txnListReqDto.getTxnRefNo(), txnListReqDto.getGroupId());
					Logger.log( "\n 9125 getDisbursementPayoutDetails3  \n getTxnDetailsLst : " + getTxnDetailsLst.size(), "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);
	
					if (getTxnDetailsLst != null && getTxnDetailsLst.size() > 0) {
						String[] temp3 = (String[]) getTxnDetailsLst.get(0);
						txnStatus = temp3[0] == null ? 0 : Integer.parseInt(temp3[0]);
					}
				} catch (Throwable t) {
					Logger.log("\n 9132 Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
				}
				
				ArrayList txnRefInfo6 = new ArrayList();
				String dateDiff = "", statusCode1 = "" ,agencyRemitType = "" ,isLock = "" ,isAgencyActive = "" , agencyRemitTypeCode = "";;
				String actPaidAgencyId = "", actPaidBranchId = "";
				String mobileCountryCode = "", recvMobileNo_verf_minLen = "", recvMobileNo_verf_maxLen = "",
						recvMobileNo_verf = "" ,txnRecvAgencyId = "", txnRecvCountryCode = "";
				try {
	
					txnRefInfo6 = alfanowIntegrationCntrl.getDisbursementPayoutDetails(txnListReqDto.getTxnRefNo(), txnListReqDto.getGroupId(), "");
					Logger.log("\n 9215 txnRefInfo6.size : " + txnRefInfo6.size() , "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
					
					if (txnRefInfo6 != null && txnRefInfo6.size() > 0) {
						String[] temp6 = (String[]) txnRefInfo6.get(0);
	
						dateDiff 			= temp6[40] == null ? "" : temp6[40];
						actPaidAgencyId	 	= temp6[52] == null ? "" : temp6[52];
						txnRecvAgencyId		= temp6[52] == null ? "" : temp6[52];
						mobileCountryCode 	= temp6[10] == null ? "" : temp6[10];
						// rgtn = temp[29] == null ? "" : temp[29];
						statusCode1 		= temp6[31] == null ? "" : temp6[31];
						txnRecvCountryCode	= temp6[24] == null ? "" : temp6[24];
					
					} 
				}catch (Throwable t) {
					Logger.log("\n 9229 Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
				}
				
				String isAnywherePayout = "", branchId = "", resBranchId = "", recvAgencyId = "", tellerBranchCountry = "", receiveModeCode = "", recvBranchId = "", isUserActive = "";
				try { 
					ArrayList alRecvResult = new ArrayList();
					alRecvResult = alfanowIntegrationCntrl.getTellerBranchDtls(txnListReqDto.getGroupId(), txnListReqDto.getUserId());
					Logger.log("\n 1577 alRecvResult " + alRecvResult.size(), "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);
	
					if (null != alRecvResult && alRecvResult.size() > 0) {
						String temp1[] = (String[]) alRecvResult.get(0);
						recvAgencyId = temp1[0] == null ? "" : temp1[0];
						recvBranchId = temp1[1] == null ? "" : temp1[1];
						tellerBranchCountry = temp1[4] == null ? "" : temp1[4];
						isAnywherePayout = temp1[7] == null ? "" : temp1[7];
						isUserActive = temp1[8] == null ? "" : temp1[8];
					}
	
					Logger.log("\n 9221 recvAgencyId :" + recvAgencyId + " recvBranchId : " + recvBranchId + " isAnywherePayout: " + isAnywherePayout +  " recvAgencyId: " + recvAgencyId + " tellerBranchCountry " + tellerBranchCountry + " \n Check User isUserActive ;" + isUserActive  , "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);
				} catch (Throwable t) { 
					Logger.log("\n 9224 Error while getTellerBranchDtls", "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
				}
	
				Logger.log("\n 9208 agencyToken : " + agencyToken + "\n allowedIPListConfiguredFlag :"+ allowedIPListConfiguredFlag + "\n getTxnDetailsLst4.size() :" + getTxnDetailsLst4.size() + "\n txnStatus :" + txnStatus,  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());
				// *** Start of  Check if AgencyLock or isActive && it's RemitType
				
				if("ALN".equalsIgnoreCase(txnListReqDto.getGroupId()))
				{
					try
					{
						ArrayList checkAgncyRemitType = new ArrayList();
						
						checkAgncyRemitType  = usrCntrl.getAgencyRemitTypeDtls(txnListReqDto.getGroupId(), recvAgencyId);
						Logger.log("\n 9745 agncyRemitType Result Size : " + checkAgncyRemitType.size(),  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());
						
						if(checkAgncyRemitType != null && checkAgncyRemitType.size()>0)
						{
							String[] agncyRemitData = (String[]) checkAgncyRemitType.get(0);
							agencyRemitType = agncyRemitData[0] == null ? "" : agncyRemitData[0];
							isLock   		= agncyRemitData[1] == null ? "" : agncyRemitData[1];
							isAgencyActive  = agncyRemitData[2] == null ? "" : agncyRemitData[2];
							
							 agencyRemitTypeCode = (agencyRemitType != null && agencyRemitType.contains("-")) ? agencyRemitType.split("-")[0] : agencyRemitType;
							 Logger.log("\n 9855 agencyRemitType Result Size : " + agencyRemitType + "\n agencyRemitTypeCode :"+ agencyRemitTypeCode +"\n isLock :"+isLock+"\n isAgencyActive :"+isAgencyActive, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());
						}
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in getAgencyRemitTypeDtls() ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());
					}
				}
				
				// *** END of  Check if AgencyLock or isActive && it's RemitType
				if ("ALN".equalsIgnoreCase(txnListReqDto.getGroupId()))
				{	 
					 if ("Y".equals(isLock))
					 {
						 txnLookupListRespDTO.setStatus("F");
						 txnLookupListRespDTO.setErrorCode("4733");
						 txnLookupListRespDTO.setErrorMessage("Agency is locked.");
						 return Response.status(200).entity(txnLookupListRespDTO).build();
					 }
					 
					 if ("N".equals(isAgencyActive))
					 {
						 Logger.log("\n 9778 agency isAgencyActive : " + isAgencyActive , "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());
						 txnLookupListRespDTO.setStatus("F");
						 txnLookupListRespDTO.setErrorCode("4733");
						 txnLookupListRespDTO.setErrorMessage("Agency is In-Active.");
						 return Response.status(200).entity(txnLookupListRespDTO).build(); 
					 }
					 
					 if ("N".equals(isUserActive))
					 {
						 txnLookupListRespDTO.setStatus("F");
						 txnLookupListRespDTO.setErrorCode("4733");
						 txnLookupListRespDTO.setErrorMessage("User is In-Active");
						 return Response.status(200).entity(txnLookupListRespDTO).build(); 
					 }
					 
					 if (("SEND".equals(agencyRemitTypeCode)))	//should accept only RECV && Both remit type
					 {
						 Logger.log("\n 9787 agency agencyRemitTypeCode : " + agencyRemitTypeCode , "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, txnListReqDto.getGroupId());
						 txnLookupListRespDTO.setStatus("F");
						 txnLookupListRespDTO.setErrorCode("4733");
						 txnLookupListRespDTO.setErrorMessage("Invalid Agency Remit Type.");
						 return Response.status(200).entity(txnLookupListRespDTO).build();
					 }
			    }
				/*if ((("RECV".equals(agencyRemitTypeCode) || "BOTH".equals(agencyRemitTypeCode)) && ("N".equals(isLock) || "Y".equals(isAgencyActive)) && "ALN".equalsIgnoreCase(txnListReqDto.getGroupId()))
					|| !"ALN".equalsIgnoreCase(txnListReqDto.getGroupId()))
					{*/
					if (agencyToken != null && !agencyToken.equals("")) {
						if (allowedIPListConfiguredFlag != null && allowedIPListConfiguredFlag.equals("Y")) {
							if(("N".equals(isAnywherePayout) && (txnRecvAgencyId).equals(recvAgencyId)) || ("Y".equals(isAnywherePayout))) {
							if (getTxnDetailsLst4 != null && getTxnDetailsLst4.size() > 0) { // isReqAgencyCountryCodeAndTxnRecvCountryCodeFlag
								if (402 == txnStatus) {
									Transactions txn = new Transactions();
		
									try {
										txnLookupListRespDTO = txn.getTransactionLookupListV2(txnListReqDto);
									} catch (Throwable t) {
										Logger.log("\n 9132 Error in getTransactionLookupListV2", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
									}
								} else {
									txnLookupListRespDTO.setStatus("F");
									if (205 == txnStatus) {
										txnLookupListRespDTO.setErrorCode("40345");
										txnLookupListRespDTO.setErrorMessage("Transaction is in Stale. Contact AlfaNow Support.");
									} else {
										txnLookupListRespDTO.setErrorCode("40344");
										txnLookupListRespDTO.setErrorMessage("Transaction Not Eligible for Payout.");
									}
								}
							} else {
								txnLookupListRespDTO.setErrorCode("40346");
								txnLookupListRespDTO.setErrorMessage("You are not authorized to confirm the transaction, please contact AlfaNow Support.");
								txnLookupListRespDTO.setStatus("F");
							}
							} else {
								txnLookupListRespDTO.setErrorCode("40346");
								txnLookupListRespDTO.setErrorMessage("You are not authorized to confirm the transaction, please contact AlfaNow Support.");
								txnLookupListRespDTO.setStatus("F");
							}
						} else {
							txnLookupListRespDTO.setStatus("F");
							txnLookupListRespDTO.setErrorCode("40343");
							txnLookupListRespDTO.setErrorMessage("Invalid agency IPAddress.");
						}
					} else {
						txnLookupListRespDTO.setStatus("F");
						txnLookupListRespDTO.setErrorCode("9005");
						txnLookupListRespDTO.setErrorMessage("Invalid agency token");
					}
				/*}
				else {
					txnLookupListRespDTO.setStatus("F");
					txnLookupListRespDTO.setErrorCode("4733");
					txnLookupListRespDTO.setErrorMessage("Invalid Remit Type");
				}*/
			}
			else
			{
				txnLookupListRespDTO.setStatus("F");
				txnLookupListRespDTO.setErrorCode("4003");
				txnLookupListRespDTO.setErrorMessage("No records found");
			}
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(txnLookupListRespDTO).build();
	}
	
	@POST
	@Path("/txn/get-group-sendModeCountry-lists")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getGroupCountryCurrencySendModeList(@Valid SendModeRequestDTO sendModeAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO sendModeRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendModeRequestDTO>> violations = validator.validate(sendModeAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendModeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendModeRespDTO.setStatus("F");
			sendModeRespDTO.setErrorCode("2073");
			sendModeRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + sendModeAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, sendModeAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(sendModeAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + sendModeAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, sendModeAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendModeRespDTO.setStatus("F");
			sendModeRespDTO.setErrorCode("2083");
			sendModeRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + sendModeAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, sendModeAPIReqDto.getGroupId());
		}
		else
		{
			sendModeAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendModeRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			sendModeRespDTO = txn.getGroupCountryCurrencySendModeList(sendModeAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendModeRespDTO).build();	
	}
	
	@POST
	@Path("/txn/stop-payment-request")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response stopPaymentRequestDetails(@Valid StaleRefundStopPaymentRequestDTO stopPaymentRequestDTO) throws Throwable{
		
		StaleRefundStopPaymentRespDTO	StopPaymentRespDTO =new StaleRefundStopPaymentRespDTO();
 		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StaleRefundStopPaymentRequestDTO>> violations = validator.validate(stopPaymentRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StaleRefundStopPaymentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			StopPaymentRespDTO.setStatus("F");
			StopPaymentRespDTO.setErrorCode("2073");
			StopPaymentRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation StopPaymentRequestDTO : " + stopPaymentRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, stopPaymentRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(stopPaymentRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + stopPaymentRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, stopPaymentRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			StopPaymentRespDTO.setStatus("F");
			StopPaymentRespDTO.setErrorCode("2083");
			StopPaymentRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + stopPaymentRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, stopPaymentRequestDTO.getGroupId());
		}
		else
		{
			stopPaymentRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == StopPaymentRespDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			StopPaymentRespDTO = txn.stopPaymentRequestDetails(stopPaymentRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(StopPaymentRespDTO).build();	
	}
	
	
	@POST
	@Path("/txn/stale-transaction")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response staleTransactionRequestDetails(@Valid StaleRefundStopPaymentRequestDTO staleTransactionRequestDTO) throws Throwable{
		
		StaleRefundStopPaymentRespDTO	staleTransactionRespDTO =new StaleRefundStopPaymentRespDTO();
 		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StaleRefundStopPaymentRequestDTO>> violations = validator.validate(staleTransactionRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StaleRefundStopPaymentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			staleTransactionRespDTO.setStatus("F");
			staleTransactionRespDTO.setErrorCode("2075");
			staleTransactionRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation StopPaymentRequestDTO : " + staleTransactionRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, staleTransactionRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(staleTransactionRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + staleTransactionRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, staleTransactionRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			staleTransactionRespDTO.setStatus("F");
			staleTransactionRespDTO.setErrorCode("2083");
			staleTransactionRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + staleTransactionRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, staleTransactionRequestDTO.getGroupId());
		}
		else
		{
			staleTransactionRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == staleTransactionRespDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			staleTransactionRespDTO = txn.staleTransactionRequestDetails(staleTransactionRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(staleTransactionRespDTO).build();	
	}
	
	@POST
	@Path("/txn/refund-transaction")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response refundTransactionRequestDetails(@Valid StaleRefundStopPaymentRequestDTO refundTransactionRequestDTO) throws Throwable{
		
		StaleRefundStopPaymentRespDTO	refundTransactionRespDTO =new StaleRefundStopPaymentRespDTO();
 		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StaleRefundStopPaymentRequestDTO>> violations = validator.validate(refundTransactionRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StaleRefundStopPaymentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			refundTransactionRespDTO.setStatus("F");
			refundTransactionRespDTO.setErrorCode("2075");
			refundTransactionRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation refundTransactionRequestDTO : " + refundTransactionRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, refundTransactionRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(refundTransactionRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + refundTransactionRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, refundTransactionRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			refundTransactionRespDTO.setStatus("F");
			refundTransactionRespDTO.setErrorCode("2083");
			refundTransactionRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + refundTransactionRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, refundTransactionRequestDTO.getGroupId());
		}
		else
		{
			refundTransactionRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == refundTransactionRespDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			refundTransactionRespDTO = txn.refundTransactionRequestDetails(refundTransactionRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(refundTransactionRespDTO).build();	
	}
	
	@POST
	@Path("/txn/rate-sheet")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRateSheetList(@Valid TransactionListRequestDTO txnListReqDto ) throws Throwable {
		
		
		UserDataListResponseDTO txnLookupListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionListRequestDTO>> violations = validator.validate(txnListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnLookupListRespDTO.setStatus("F");
			txnLookupListRespDTO.setErrorCode("2073");
			txnLookupListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnListReqDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, txnListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnLookupListRespDTO.setStatus("F");
			txnLookupListRespDTO.setErrorCode("2083");
			txnLookupListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnListReqDto.getGroupId());
		}
		else
		{
			txnListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnLookupListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnLookupListRespDTO = txn.getRateSheetList(txnListReqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(txnLookupListRespDTO).build();
	}
	
	@POST
	@Path("/txn/complaint-codes")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getComplaintCodes(@Valid StateRequestDTO stateAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StateRequestDTO>> violations = validator.validate(stateAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + stateAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, stateAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(stateAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + stateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitAPIRequestFilter", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + stateAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitAPIRequestFilter", null, Logger.ERROR, stateAPIReqDto.getGroupId());
		}
		else
		{
			stateAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.getComplaintCodes(stateAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/lrsPreTxnAdd")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addLRSPrevTxnDetails(@Valid LRSTransactionRequestDTO lrsTxnDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LRSTransactionRequestDTO>> violations = validator.validate(lrsTxnDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<LRSTransactionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + lrsTxnDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,lrsTxnDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(lrsTxnDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + lrsTxnDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,lrsTxnDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + lrsTxnDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,lrsTxnDTO.getGroupId().toUpperCase());
		}
		else
		{
			lrsTxnDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.addLRSPrevTxnDetails(lrsTxnDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/lrsPreTxnModify")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyLRSPrevTxnDetails(@Valid LRSTransactionRequestDTO lrsTxnDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LRSTransactionRequestDTO>> violations = validator.validate(lrsTxnDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<LRSTransactionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + lrsTxnDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,lrsTxnDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(lrsTxnDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + lrsTxnDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,lrsTxnDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + lrsTxnDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,lrsTxnDTO.getGroupId().toUpperCase());
		}
		else
		{
			lrsTxnDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.modifyLRSPrevTxnDetails(lrsTxnDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/lrsPreTxnDelete")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteLRSPrevTxnDetails(@Valid LRSTransactionRequestDTO lrsTxnDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LRSTransactionRequestDTO>> violations = validator.validate(lrsTxnDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<LRSTransactionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + lrsTxnDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,lrsTxnDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(lrsTxnDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + lrsTxnDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,lrsTxnDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + lrsTxnDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,lrsTxnDTO.getGroupId().toUpperCase());
		}
		else
		{
			lrsTxnDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.deleteLRSPrevTxnDetails(lrsTxnDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/lrsTxnList")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response lrsTransactionList(@Valid LRSTransactionRequestDTO remitAPIReqDto) throws Throwable {
		
		LRSTransactionResponseDTO lrsTxnResDTO = new LRSTransactionResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			lrsTxnResDTO.setStatus("F");
			lrsTxnResDTO.setErrorCode("2073");
			lrsTxnResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			lrsTxnResDTO.setStatus("F");
			lrsTxnResDTO.setErrorCode("2083");
			lrsTxnResDTO.setErrorMessage("LRS Txn List Not Found");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == lrsTxnResDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			lrsTxnResDTO = txn.lrsTransactionList(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(lrsTxnResDTO).build();
	}
	
	@POST
	@Path("/txn/lrsTxnAdd")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addLRSTransaction(@Valid LRSTransactionRequestDTO lrsTxnDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LRSTransactionRequestDTO>> violations = validator.validate(lrsTxnDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<LRSTransactionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + lrsTxnDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,lrsTxnDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(lrsTxnDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + lrsTxnDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,lrsTxnDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + lrsTxnDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,lrsTxnDTO.getGroupId().toUpperCase());
		}
		else
		{
			lrsTxnDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.addLRSTransaction(lrsTxnDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/referral-extraDoc-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response referralExtraDoclists(@Valid ReferralExtraDocRequestDTO remitAPIReqDto) throws Throwable {
		
		ReferralExtraDocResponseDTO referalResDto = new ReferralExtraDocResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			referalResDto.setStatus("F");
			referalResDto.setErrorCode("2073");
			referalResDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			referalResDto.setStatus("F");
			referalResDto.setErrorCode("2083");
			referalResDto.setErrorMessage("No Referral Doc List Found");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == referalResDto.getErrorCode())
		{
			Transactions txn = new Transactions();
			referalResDto = txn.referralExtraDoclists(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(referalResDto).build();
	}
	
	@POST
	@Path("/txn/update-referral-extraDoc")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyReferralExtraDoc(@Valid ReferralExtraDocRequestDTO refReqDTO ) throws Throwable{	
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(refReqDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + refReqDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL,refReqDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(refReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + refReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,refReqDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + refReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,refReqDTO.getGroupId().toUpperCase());
		}
		else
		{
			refReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIResponseDTO = txn.modifyReferralExtraDoc(refReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/get-transfast-purpose-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransfastPurposeList(@Valid TransfastCatalogRequestDTO transfastReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastCatalogRequestDTO>> violations = validator.validate(transfastReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastCatalogRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, transfastReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, transfastReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, transfastReqDto.getGroupId());
		}
		else
		{
			transfastReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.getTransfastPurposeList(transfastReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/get-transfast-cancel-reason-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransfastCancelReasonIds(@Valid TransfastCatalogRequestDTO transfastReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastCatalogRequestDTO>> violations = validator.validate(transfastReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastCatalogRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, transfastReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, transfastReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, transfastReqDto.getGroupId());
		}
		else
		{
			transfastReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.getTransfastCancelReasonIds(transfastReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/transfast-cancel-transaction")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransfastCancelTransaction(@Valid TransfastCatalogRequestDTO transfastReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastCatalogRequestDTO>> violations = validator.validate(transfastReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastCatalogRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, transfastReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, transfastReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, transfastReqDto.getGroupId());
		}
		else
		{
			transfastReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.transfastCancelTransaction(transfastReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@PermitAll
	@Path("/txn/amend-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response amendTransaction(@Valid OneRemitTransactionRequestDTO txnReqDto, @Context HttpServletRequest request) throws Throwable{
		
		OneRemitTransactionResponseDTO txnRespDto = new OneRemitTransactionResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(txnReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2073");
			txnRespDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation TransactionRequestDTO : " + txnReqDto + "\n exRateAPIRespDTO : " + txnRespDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRespDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}		
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRespDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnRespDto.setStatus("F");
			txnRespDto.setErrorCode("2083");
			txnRespDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRespDto.getGroupId());
		}
		else
		{
			txnReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnRespDto.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnRespDto = txn.amendTransaction(txnReqDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(txnRespDto).build();
	}
	
	@POST
	@Path("/txn/transaction-status-tracker")
	@PermitAll
	@NoEncryption
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionStatusDtl(@Valid TransactionRefNoRequestDTO txnRefNoReqDto, @Context HttpServletRequest request) throws Throwable {


		String secretKey= EnvProperties.getPropertyValue(txnRefNoReqDto.getGroupId()+"_VIA_Secret_Key");
		TransactionStatusTrackerResponseDTO txnDataRespDTO = new TransactionStatusTrackerResponseDTO();	
		
		Logger.log("HeaderNamaes : " + request.getHeaderNames(), "RemitTransactionServicesRESTImpl.java", "transactionStatusTracker_controller", null, Logger.INFO, txnRefNoReqDto.getGroupId());		
		Logger.log("txnRefNoReqDto : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "transactionStatusTracker_controller", null, Logger.INFO, txnRefNoReqDto.getGroupId());
		Logger.log("queryString : " + request.getQueryString(), "RemitTransactionServicesRESTImpl.java", "transactionStatusTracker_controller", null, Logger.INFO, txnRefNoReqDto.getGroupId());
		Logger.log("request : " + request, "RemitTransactionServicesRESTImpl.java", "transactionStatusTracker_controller", null, Logger.INFO, txnRefNoReqDto.getGroupId());
		
		String apiKey = (String)request.getHeader("apiKey");
		
		if(apiKey!=null && !"".equals(apiKey) && secretKey.equals(apiKey))
		{
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<TransactionRefNoRequestDTO>> violations = validator.validate(txnRefNoReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<TransactionRefNoRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				txnDataRespDTO.setStatus("F");
				txnDataRespDTO.setErrorCode("2073");
				txnDataRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation : transaction-status-tracker : " + txnDataRespDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "transactionStatusTracker_controller", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			
	
			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "transactionStatusTracker_controller", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
			}
	
			if(insertResult == -1)
			{
				txnDataRespDTO.setStatus("F");
				txnDataRespDTO.setErrorCode("2083");
				txnDataRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "transactionStatusTracker_controller", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
			}
			else
			{
				txnRefNoReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			if(null == txnDataRespDTO.getErrorCode())
			{
				Logger.log("Before Call Method txnDataRespDTO : " + txnDataRespDTO, "RemitTransactionServicesRESTImpl.java", "transactionStatusTracker_controller", null, Logger.WARNING, txnRefNoReqDto.getGroupId());
				
				Transactions txn = new Transactions();
				txnDataRespDTO = txn.getTransactionStatusTracker(txnRefNoReqDto);
				
				Logger.log("After Call Method txnDataRespDTO : " + txnDataRespDTO, "RemitTransactionServicesRESTImpl.java", "transactionStatusTracker_controller", null, Logger.WARNING, txnRefNoReqDto.getGroupId());
			}
			
		}
		else
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage("Invalid Api Key");
		}
		
		return Response.status(200).entity(txnDataRespDTO).build();		
	}
	
	@POST
	@Path("/txn/add-txnAdditionalDtls")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addTransactionAdditionalDtls(@Valid TxnAdditionalDtlsRequestDTO txnAdditionalDtlsReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TxnAdditionalDtlsRequestDTO>> violations = validator.validate(txnAdditionalDtlsReqDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<TxnAdditionalDtlsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation TxnAdditionalDtlsRequestDTO : " + txnAdditionalDtlsReqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,txnAdditionalDtlsReqDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnAdditionalDtlsReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnAdditionalDtlsReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,txnAdditionalDtlsReqDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnAdditionalDtlsReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,txnAdditionalDtlsReqDTO.getGroupId().toUpperCase());
		}
		else
		{
			txnAdditionalDtlsReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.addTransactionAdditionalDtls(txnAdditionalDtlsReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/get-txn-additionalDtls")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTxnAdditionalDtls(@Valid TxnAdditionalDtlsRequestDTO remitAPIReqDto) throws Throwable {
		
		TxnAdditionalDtlsResponseDTO txnAddDtlsRespDTO = new TxnAdditionalDtlsResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnAddDtlsRespDTO.setStatus("F");
			txnAddDtlsRespDTO.setErrorCode("2073");
			txnAddDtlsRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnAddDtlsRespDTO.setStatus("F");
			txnAddDtlsRespDTO.setErrorCode("2083");
			txnAddDtlsRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnAddDtlsRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnAddDtlsRespDTO = txn.getTxnAdditionalDtls(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnAddDtlsRespDTO).build();
	}
	
	@POST
	@Path("/txn/initiate-openbanking")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response initiateOpenBanking(@Valid OpenBankingRequestDTO openBankingRequestDTO ) throws Throwable {
		
		OpenBankingDataResponseDTO openBankingDataResponseDTO = new OpenBankingDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<OpenBankingRequestDTO>> violations = validator.validate(openBankingRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<OpenBankingRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			openBankingDataResponseDTO.setStatus("F");
			openBankingDataResponseDTO.setErrorCode("2073");
			openBankingDataResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation openBankingRequestDTO : " + openBankingRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, openBankingRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(openBankingRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + openBankingRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, openBankingRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			openBankingDataResponseDTO.setStatus("F");
			openBankingDataResponseDTO.setErrorCode("2083");
			openBankingDataResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + openBankingRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, openBankingRequestDTO.getGroupId());
		}
		else
		{
			openBankingRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == openBankingDataResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			openBankingDataResponseDTO = txn.initiateOpenBanking(openBankingRequestDTO);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(openBankingDataResponseDTO).build();
	}
	
	@POST
	@Path("/txn/get-openbanking-status")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getOpenBankingStatus(@Valid OpenBankingRequestDTO openBankingRequestDTO ) throws Throwable {
		
		OpenBankingDataResponseDTO openBankingDataResponseDTO = new OpenBankingDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<OpenBankingRequestDTO>> violations = validator.validate(openBankingRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<OpenBankingRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			openBankingDataResponseDTO.setStatus("F");
			openBankingDataResponseDTO.setErrorCode("2073");
			openBankingDataResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation openBankingRequestDTO : " + openBankingRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, openBankingRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(openBankingRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + openBankingRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, openBankingRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			openBankingDataResponseDTO.setStatus("F");
			openBankingDataResponseDTO.setErrorCode("2083");
			openBankingDataResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + openBankingRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, openBankingRequestDTO.getGroupId());
		}
		else
		{
			openBankingRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == openBankingDataResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			openBankingDataResponseDTO = txn.getOpenBankingStatus(openBankingRequestDTO);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(openBankingDataResponseDTO).build();
	}
	
	@POST
	@Path("/exRate/get-partners-rate")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPartnersRate(@Valid ExchangeRateRequestDTO remitAPIReqDTO) throws Throwable {

		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ExchangeRateRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<ExchangeRateRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation getPartnersRate remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing getPartnersRate remitAPIReqDto : " + remitAPIReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting getPartnersRate remitAPIReqDto : " + remitAPIReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ExchangeRate2 exRateObj = new ExchangeRate2();
			remitAPIResDTO = exRateObj.getPartnersRate(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/txn/track-my-transferV1")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTrackTransferStatusDetails(@Valid TrackTransferRequestDTO trackTransferRequestDTO, @Context HttpServletRequest httpServletRequest) throws Throwable {
		
		TrackTransferResponseDTO trackTransferResponseDTO = new TrackTransferResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TrackTransferRequestDTO>> violations = validator.validate(trackTransferRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TrackTransferRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			trackTransferResponseDTO.setStatus("F");
			trackTransferResponseDTO.setErrorCode("2073");
			trackTransferResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation trackTransferRequestDTO : " + trackTransferRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, trackTransferRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(trackTransferRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + trackTransferRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, trackTransferRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			trackTransferResponseDTO.setStatus("F");
			trackTransferResponseDTO.setErrorCode("2083");
			trackTransferResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + trackTransferRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, trackTransferRequestDTO.getGroupId());
		}
		else
		{
			trackTransferRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == trackTransferResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			
			String ip = httpServletRequest.getHeader("x-forwarded-for");      
		   if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {      
		       ip = httpServletRequest.getHeader("Proxy-Client-IP");      
		   }      
		   if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {      
		       ip = httpServletRequest.getHeader("WL-Proxy-Client-IP");      
		   }      
		   if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {      
		       ip = httpServletRequest.getRemoteAddr();      
		   }   
		   
		   ip = (ip == null ? "" : ip); 
		   
			trackTransferResponseDTO = txn.getTrackMyTransferDetails(trackTransferRequestDTO, ip);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(trackTransferResponseDTO).build();	
	}
	
	@POST
	@Path("/txn/book-ext-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addExtTransactionDtls(@Valid BookExtTransactionRequestDTO bookExtTransactionRequestDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BookExtTransactionRequestDTO>> violations = validator.validate(bookExtTransactionRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<BookExtTransactionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation bookExtTransactionRequestDTO : " + bookExtTransactionRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,bookExtTransactionRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(bookExtTransactionRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bookExtTransactionRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,bookExtTransactionRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + bookExtTransactionRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,bookExtTransactionRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			bookExtTransactionRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.addExtTransactionDtls(bookExtTransactionRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/txn/check-power-transfer")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkPowerTranfer(@Valid ExchangeRateRequestDTO remitAPIReqDto) throws Throwable{
		
		UserTransactionLimitDTO lastTxnRespDTO = new UserTransactionLimitDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ExchangeRateRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ExchangeRateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2073");
			lastTxnRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, lastTxnRespDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, lastTxnRespDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2083");
			lastTxnRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, lastTxnRespDTO.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == lastTxnRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			lastTxnRespDTO = txn.checkPowerTransferTxn(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(lastTxnRespDTO).build();
	}
	
	@POST
	@Path("/txn/usertype-payment-options")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserTypePaymentModeOptions(@Valid SendProgramCodeRequestDTO sendProgramReqDTO ) throws Throwable{
		
		UserDataListResponseDTO sendProgramResDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendProgramCodeRequestDTO>> violations = validator.validate(sendProgramReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendProgramCodeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendProgramResDTO.setStatus("F");
			sendProgramResDTO.setErrorCode("2073");
			sendProgramResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + sendProgramReqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, sendProgramReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(sendProgramReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + sendProgramReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, sendProgramReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendProgramResDTO.setStatus("F");
			sendProgramResDTO.setErrorCode("2083");
			sendProgramResDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + sendProgramReqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, sendProgramReqDTO.getGroupId());
		}
		else
		{
			sendProgramReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendProgramResDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			sendProgramResDTO = txn.getUserTypePaymentModeOptions(sendProgramReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendProgramResDTO).build();	
	}
	
	@POST
	@Path("/txn/usertype-express-power-enabled")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserTypePowerandExpressEnabled(@Valid ExchangeRateRequestDTO remitAPIReqDto) throws Throwable{
		
		UserTransactionLimitDTO lastTxnRespDTO = new UserTransactionLimitDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ExchangeRateRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ExchangeRateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2073");
			lastTxnRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, lastTxnRespDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, lastTxnRespDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			lastTxnRespDTO.setStatus("F");
			lastTxnRespDTO.setErrorCode("2083");
			lastTxnRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, lastTxnRespDTO.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == lastTxnRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			lastTxnRespDTO = txn.getUserTypePowerandExpressEnabled(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(lastTxnRespDTO).build();
	}
	
	//getPayInvoiceTransactionNew
	@POST
	@Path("/txn/get-payinvoice-transaction-new")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPayInvoiceTxnDtlsNew(@Valid PayInvoiceTxnRequestDTO txnRefNoReqDto ) throws Throwable {
		
		PayInvoiceTxnResponseDTO txnDataRespDTO = new PayInvoiceTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PayInvoiceTxnRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PayInvoiceTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.getPayInvoiceTransactionDtls(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	//put-payinvoice-transaction-new 
	@POST
	@Path("/txn/put-payinvoice-transaction-new")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response putPayInvoiceTxnCP(@Valid PutInvoiceTxnRequestDTO txnRefNoReqDto ) throws Throwable {
		
		PutInvoiceTxnResponseDTO txnDataRespDTO = new PutInvoiceTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PutInvoiceTxnRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PutInvoiceTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.putPayInvoiceTransactionCP(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	//delete invoice 
	@POST
	@Path("/txn/delete-payinvoice-transaction-new")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deletePayInvoiceTxnCP(@Valid TransfastStatusRequestDTO requestDTO) throws Throwable{
		
		TransfastStatusResponseDTO	responseDTO =new TransfastStatusResponseDTO();
 		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastStatusRequestDTO>> violations = validator.validate(requestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastStatusRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, requestDTO.getGroupId());
		}
		else
		{
			requestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			
			Transactions txn = new Transactions();
			responseDTO = txn.deletePayInvoiceTxnCP(requestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	//TransactionListNew
	@POST
	@Path("/txn/recv-transaction-list")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionListCP(@Valid TransactionListRequestDTO txnListReqDto ) {
		
		PutInvoiceTxnResponseDTO usrDataListRespDTO = new PutInvoiceTxnResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionListRequestDTO>> violations = validator.validate(txnListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnListReqDto.getGroupId());
		}
		else
		{
			txnListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			usrDataListRespDTO = txn.getReceiveFlowTransactionList(txnListReqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	
	//transactiondetails new 
	@POST
	@Path("/txn/recv-transaction-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionDtlCP(@Valid PayInvoiceTxnRequestDTO txnRefNoReqDto ) throws Throwable {
		
		PayInvoiceTxnResponseDTO txnDataRespDTO = new PayInvoiceTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PayInvoiceTxnRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PayInvoiceTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnRefNoReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.getReceiveFlowTransactionDtls(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/txn/initiate-flinks-session")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response initiateFlinksSession(@Valid FlinksSessionRequestDTO flinksSessionRequestDTO ) throws Throwable {
		
		FlinksSessionDataResponseDTO flinksSessionDataResponseDTO = new FlinksSessionDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<FlinksSessionRequestDTO>> violations = validator.validate(flinksSessionRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<FlinksSessionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			flinksSessionDataResponseDTO.setStatus("F");
			flinksSessionDataResponseDTO.setErrorCode("2073");
			flinksSessionDataResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation flinksSessionRequestDTO : " + flinksSessionRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, flinksSessionRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(flinksSessionRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + flinksSessionRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, flinksSessionRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			flinksSessionDataResponseDTO.setStatus("F");
			flinksSessionDataResponseDTO.setErrorCode("2083");
			flinksSessionDataResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + flinksSessionRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, flinksSessionRequestDTO.getGroupId());
		}
		else
		{
			flinksSessionRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == flinksSessionDataResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			flinksSessionDataResponseDTO = txn.initiateFlinksSession(flinksSessionRequestDTO);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(flinksSessionDataResponseDTO).build();
	}
	
	// flinks APis
	@POST
	@Path("/txn/flinks-session-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateFlinksSessionResponse(@Valid FlinksSessionResponseRequestDTO flinksSessionResponseRequestDTO ) throws Throwable {
		
		RemitAPIResponseDTO flinksSessionResponseResponseDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<FlinksSessionResponseRequestDTO>> violations = validator.validate(flinksSessionResponseRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<FlinksSessionResponseRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			flinksSessionResponseResponseDTO.setStatus("F");
			flinksSessionResponseResponseDTO.setErrorCode("2073");
			flinksSessionResponseResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation flinksSessionResponseRequestDTO : " + flinksSessionResponseRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, flinksSessionResponseRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(flinksSessionResponseRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + flinksSessionResponseRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, flinksSessionResponseRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			flinksSessionResponseResponseDTO.setStatus("F");
			flinksSessionResponseResponseDTO.setErrorCode("2083");
			flinksSessionResponseResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + flinksSessionResponseRequestDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, flinksSessionResponseRequestDTO.getGroupId());
		}
		else
		{
			flinksSessionResponseRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == flinksSessionResponseResponseDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			flinksSessionResponseResponseDTO = txn.updateFlinksSessionResponse(flinksSessionResponseRequestDTO);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(flinksSessionResponseResponseDTO).build();
	}
	
	@POST
	@PermitAll
	@Path("/txn/merchant-transaction-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getmerchantTransactionList(@Valid TransactionListRequestDTO txnListReqDto ) {
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionListRequestDTO>> violations = validator.validate(txnListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnListReqDto.getGroupId());
		}
		else
		{
			txnListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			usrDataListRespDTO = txn.getMerchantTransactionList(txnListReqDto);	
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@PermitAll
	@Path("/txn/release-transaction-md")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response releaseTransactionPreLogin(@Valid TransfastTxnRequestDTO transfastTxnRequestDTO) throws Throwable {
		
		TransfastTxnResponseDTO remitAPIRespDTO = new TransfastTxnResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastTxnRequestDTO>> violations = validator.validate(transfastTxnRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastTxnRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,transfastTxnRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastTxnRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastTxnRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,transfastTxnRequestDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastTxnRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,transfastTxnRequestDTO.getGroupId().toUpperCase());
		}
		else
		{
			transfastTxnRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Transactions txn = new Transactions();
			remitAPIRespDTO = txn.releaseTransactionPreLogin(transfastTxnRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
}

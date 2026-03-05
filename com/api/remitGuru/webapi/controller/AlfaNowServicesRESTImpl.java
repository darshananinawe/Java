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
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.webapi.entity.AlfaNowPayoutRequestDTO;
import com.api.remitGuru.webapi.entity.AlfaNowReceiverParterRequestDTO;
import com.api.remitGuru.webapi.entity.AlfaNowResponseDTO;
import com.api.remitGuru.webapi.entity.AlfaNowTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.LoginRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.UserDocUploadDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.AlfaNowService;
import com.api.remitGuru.webapi.service.User;
import com.api.remitGuru.webapi.service.Verifications;

//@io.swagger.annotations.Api(value = "Alfa Now Service APIs")
@Path("/")
public class AlfaNowServicesRESTImpl {

	private static final String callerFileName = "AlfaNowServicesRESTImpl";
	private static final String logFileName = "AlfaNowServices";

	@POST
	@Path("/alfanow/payout-agents")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPayoutAgents(@Valid AlfaNowPayoutRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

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

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {

			AlfaNowService recv = new AlfaNowService();
			responseDTO = recv.getPayoutAgents(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/alfanow/payout-agents-branches")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPayoutAgentBranches(@Valid AlfaNowPayoutRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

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

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {

			AlfaNowService recv = new AlfaNowService();
			responseDTO = recv.getPayoutAgentBranches(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/alfanow/transactions-initialize")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transactionInitialize(@Valid AlfaNowTransactionRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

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

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {

			AlfaNowService recv = new AlfaNowService();
			responseDTO = recv.transactionInitialize(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/alfanow/transaction-validate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transactionValidation(@Valid AlfaNowTransactionRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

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

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {

			AlfaNowService recv = new AlfaNowService();
			responseDTO = recv.transactionValidation(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/alfanow/transaction-confirm")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transactionConfirmation(@Valid AlfaNowTransactionRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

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

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {

			AlfaNowService recv = new AlfaNowService();
			responseDTO = recv.transactionConfirmation(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/alfanow/get-access-token")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAccessToken(@Valid LoginRequestDTO loginReqDto, @Context HttpServletRequest request) throws Throwable {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginRequestDTO>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LoginRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation : login : " + loginReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		} else {
			loginReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		Map<String, String> result = new HashMap<>();

		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
			String key = (String) headerNames.nextElement();
			String value = request.getHeader(key);
			result.put(key, value);
		}

		// ****************** Set Ip for Request ******************

		//Logger.log(result.toString(), "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);

		String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");
		String sec = request.getHeader("sec-ch-ua") == null ? "" : request.getHeader("sec-ch-ua");

		//Logger.log("ip :" + ip + ": sec :" + sec, "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);

		if (ip != null && !"".equals(ip)) {
			loginReqDto.setIpAddress(ip.split(",")[0]);
		}

		if (null == remitAPIRespDTO.getErrorCode()) {
			User userService = new User();
			remitAPIRespDTO = userService.getAccessToken(loginReqDto);
		}

		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/alfanow/get-disbursement-payout-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDisbursementPayoutDetails(@Valid AlfaNowReceiverParterRequestDTO requestDto) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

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
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());
			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {

			AlfaNowService recv = new AlfaNowService();
			responseDTO = recv.getDisbursementPayoutDetails(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/alfanow/update-disbursement-payout-status-v0")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateDisbursementPayoutStatus(@Valid AlfaNowReceiverParterRequestDTO requestDto, @Context HttpServletRequest httpServletRequest) throws Throwable {

		//AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();
		RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();
		boolean isTxnAvailable = false;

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
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());
			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {

			if (requestDto.getStatusCode().equals("309")) {
				Logger.log("txn cancel update : " + requestDto, "RemitTransactionServicesRESTImpl.java",
						"RemitTransactionServicesRESTImpl", null, Logger.INFO, requestDto.getGroupId());

				AlfaNowService recv = new AlfaNowService();
				responseDTO = recv.updateDisbursementPayoutStatus(requestDto);

			} else {
				Logger.log("before calling updateDisbursementPayoutStatus() : " + requestDto,
						"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,
						requestDto.getGroupId());
				ArrayList resultAgencyTokan = new ArrayList();
				ArrayList resultAgencyAllowedIPListConf = new ArrayList();
				TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
				RGUserController usrCntrl = new RGUserController();
				ArrayList<String[]> payoutCurrencyConfData = new ArrayList<String[]>();
				String agencyToken = "", allowedIPListConfigured = "", allowedIPListConfiguredFlag = "N";
				try {
					resultAgencyTokan = usrCntrl.getAgencyToken(requestDto.getGroupId(), requestDto.getAgencyToken(),
							requestDto.getAgencyId());

					if (resultAgencyTokan != null && resultAgencyTokan.size() > 0) {
						String[] temp = (String[]) resultAgencyTokan.get(0);
						agencyToken = temp[1];
					}
				} catch (Throwable t) {
					Logger.log("getAgencyTokan ", "RemitTransactionServicesRESTImpl.java",
							"RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());
				}

				Logger.log("\n 569 after calling updateDisbursementPayoutStatus() requestDto.getIpAddress() : " + requestDto.getIpAddress() + "\n condition :" + (allowedIPListConfigured.indexOf(","+requestDto.getIpAddress()+",")), "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, requestDto.getGroupId());
				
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
					Logger.log("\n 9083 requestHeaderIPAddress : " + requestHeaderIPAddress   ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());

					if (requestHeaderIPAddress == null || requestHeaderIPAddress.isEmpty()) {
						requestHeaderIPAddress = httpServletRequest.getRemoteAddr(); 
					}
				}
				catch(Throwable t)
				{
					Logger.log("\n 9091 error in getting headers ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
				}
				Logger.log("\n 9093 requestHeaderIPAddress : " + requestHeaderIPAddress   ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());
				
				try {
					resultAgencyAllowedIPListConf = usrCntrl.getAgencyAllowedIPListConf(requestDto.getGroupId(), requestDto.getAgencyToken(), requestDto.getAgencyId());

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
					Logger.log("\n 579 getAgencyTokan ", "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				String availableRGTN = "";
				try {
					AlfaNowIntegrations alfanowIntegrationCntrl = new AlfaNowIntegrations();
					availableRGTN = alfanowIntegrationCntrl.getRgtnFromTxnRefNo(requestDto.getGroupId(),requestDto.getTxnRefNo());
					Logger.log( "\n 629 getDisbursementPayoutDetails3  \n getRgtnFromTxnRefNo : isTxnAvailable - " + availableRGTN, "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);

					if(availableRGTN != null && !"".equals(availableRGTN))
					{
						isTxnAvailable = true;
					}

				} catch (Throwable t) {
					Logger.log("Error in updateDisbursementPayoutStatus in getRgtnFromTxnRefNo", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
				}

			if(isTxnAvailable)
			{
				
				ArrayList getTxnDetailsLst = new ArrayList();
				int txnStatus = 0;
				String txnReceiveModeCode = "";
				try {
					AlfaNowIntegrations alfanowIntegrationCntrl = new AlfaNowIntegrations();
					getTxnDetailsLst = alfanowIntegrationCntrl.getDisbursementPayoutDetails4(requestDto.getTxnRefNo(), requestDto.getGroupId());
					Logger.log( "\n 629 getDisbursementPayoutDetails3  \n getTxnDetailsLst : " + getTxnDetailsLst.size(), "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);

					if (getTxnDetailsLst != null && getTxnDetailsLst.size() > 0) {
						String[] temp3 = (String[]) getTxnDetailsLst.get(0);
						txnStatus = temp3[0] == null ? 0 : Integer.parseInt(temp3[0]);
						txnReceiveModeCode = temp3[1] == null ? "" : temp3[1];
					}
				} catch (Throwable t) {
					Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
				}
				
				ArrayList getTxnDetailsLst4 = new ArrayList();
				try {
					AlfaNowIntegrations alfanowIntegrationCntrl = new AlfaNowIntegrations();
					getTxnDetailsLst4 = alfanowIntegrationCntrl.getCheckReqAgencyCountryCodeAndTxnRecvCountryCode(requestDto.getTxnRefNo(), requestDto.getGroupId(), requestDto.getAgencyId());
					Logger.log( "\n 663 getCheckReqAgencyCountryCodeAndTxnRecvCountryCode  \n getTxnDetailsLst4 : " + getTxnDetailsLst4.size(), "disbursementPayout.jsp", "RemitTransactionServicesRESTImpl", null, Logger.INFO);

				} catch (Throwable t) {
					Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL);
				}
				
				try
				{
					Logger.log( "\n 588 txnListReqDto.getTxnRefNo(): " + requestDto.getTxnRefNo() , "API_Transactions.java","RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());
					payoutCurrencyConfData = txnQueryCntrl.getPayoutCurrencyConfigured(requestDto.getTxnRefNo(), requestDto.getGroupId());
					Logger.log( "\n 590 rgtnData: " + payoutCurrencyConfData , "API_Transactions.java","RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());
				}
				catch(Throwable t)
				{	
					Logger.log("\n 28816 ERROR: getPayoutCurrencyConfigured By getRGTN() for rgtn : " + requestDto.getTxnRefNo(), "API_Transactions.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,requestDto.getGroupId());
				}

				Logger.log("\n 582 after calling updateDisbursementPayoutStatus() allowedIPListConfigured : " + allowedIPListConfigured + "\n requestDto.getIpAddress() : " + requestDto.getIpAddress() ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());

				Logger.log("\n\n 681 txnStatus : " + txnStatus + "\n agencyToken : " + agencyToken + "\n allowedIPListConfiguredFlag : "+ allowedIPListConfiguredFlag + "\n payoutCurrencyConfData.size() :" + payoutCurrencyConfData.size() + "\n getTxnDetailsLst4.size() : "+getTxnDetailsLst4.size() ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());

				if (402 == txnStatus && ("CP".equalsIgnoreCase(txnReceiveModeCode) || "DTD".equalsIgnoreCase(txnReceiveModeCode)) ) {
					if (agencyToken != null && !agencyToken.equals("")) {
						if (allowedIPListConfiguredFlag != null && allowedIPListConfiguredFlag.equals("Y")) {
							if (payoutCurrencyConfData != null && payoutCurrencyConfData.size() > 0) {
								if (getTxnDetailsLst4 != null && getTxnDetailsLst4.size() > 0) { // isReqAgencyCountryCodeAndTxnRecvCountryCodeFlag
									try {
										AlfaNowService recv = new AlfaNowService();
										responseDTO = recv.updateDisbursementPayoutStatus(requestDto);
										
										Logger.log("\n\n 694 after return updateDisbursementPayoutStatus:: responseDTO : " + responseDTO ,"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO,requestDto.getGroupId());

									} catch (Throwable t) {
										Logger.log("\n 690 ERROR: updateDisbursementPayoutStatus By getRGTN() for txnrefno : "+ requestDto.getTxnRefNo(),"API_Transactions.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,requestDto.getGroupId());
									}
								} else {
									responseDTO.setErrorCode("40346");
									responseDTO.setErrorMessage("You are not authorized to confirm the transaction, please contact AlfaNow Support.");
									responseDTO.setStatus("F");
								}
							} else {
								responseDTO.setErrorCode("40374");
								responseDTO.setErrorMessage("Access denied. The requested payout currency is not configured for this agent.");
								responseDTO.setStatus("F");
							}
						} else {
							responseDTO.setStatus("F");
							responseDTO.setErrorCode("40343");
							responseDTO.setErrorMessage("Invalid agency IPAddress.");
						}
					} else {
						responseDTO.setStatus("F");
						responseDTO.setErrorCode("9006");
						responseDTO.setErrorMessage("Invalid agency token");
					}
				} else {
					responseDTO.setStatus("F");
					if (205 == txnStatus) {
						responseDTO.setErrorCode("40345");
						responseDTO.setErrorMessage("Transaction is in Stale. Contact AlfaNow Support.");
					} else {
						responseDTO.setErrorCode("40344");
						responseDTO.setErrorMessage("Transaction Not Eligible for Payout.");
					}
				}
			}
			else
			{
				responseDTO.setStatus("F");
				responseDTO.setErrorCode("4003");
				responseDTO.setErrorMessage("No records found");
			}
				
				Logger.log("\n 566 calling updateDisbursementPayoutStatus() responseDTO : " +responseDTO 
						+ " responseDTO.getMessage() : " + responseDTO.getMessage() + " responseDTO.getStatus: " + responseDTO.getStatus()
						+ " responseDTO.getErrorCode() : " + responseDTO.getMessage() + " responseDTO.getErrorMessage(): " + responseDTO.getErrorMessage(),  "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.INFO, requestDto.getGroupId());
			}
			
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/alfanow/upload-disbursement-payout-document")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response uploadDisbursementPayoutDocument(@Valid UserDocUploadDTO requestDto) throws Throwable {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocUploadDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<UserDocUploadDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation : user-doc-upload : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIRespDTO.getErrorCode()) {
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.userDocUplaod(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIRespDTO).build();
	}


	@POST
	@Path("/alfanow/update-disbursement-payout-status")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateDisbursementPayoutStatusV2(@Valid AlfaNowReceiverParterRequestDTO requestDto, @Context HttpServletRequest httpServletRequest) throws Throwable {

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();
		//RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();
		boolean isTxnAvailable = false;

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
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());
			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {
			AlfaNowService recv = new AlfaNowService();

			if (requestDto.getStatusCode().equals("309")) {
				Logger.log("txn cancel update : " + requestDto, "RemitTransactionServicesRESTImpl.java",
						"RemitTransactionServicesRESTImpl", null, Logger.INFO, requestDto.getGroupId());
				
				responseDTO = recv.updateDisbursementPayoutStatus(requestDto);

			} else {
				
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
				
				responseDTO = recv.validateUpdateDisbursementPayoutStatus(requestDto, ip);			
			}			
		}
		// ****************** Process Request ******************************
		Logger.log("\n\n 888 Fianl response disbursement-payout Txn :"+requestDto.getTxnRefNo()  + " Response : " + responseDTO, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		return Response.status(200).entity(responseDTO).build();
	}

}

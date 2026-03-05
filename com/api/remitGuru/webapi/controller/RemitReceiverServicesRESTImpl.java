package com.api.remitGuru.webapi.controller;

import static javax.ws.rs.core.Response.ok;

import java.util.HashMap;
import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.BankBranchRequestDTO;
import com.api.remitGuru.webapi.entity.BankBranchResponseDTO;
import com.api.remitGuru.webapi.entity.BankListRequestDTO;
import com.api.remitGuru.webapi.entity.FavouriteRequestDTO;
import com.api.remitGuru.webapi.entity.MobileWalletRequestDTO;
import com.api.remitGuru.webapi.entity.ReceiveModeRequestDTO;
import com.api.remitGuru.webapi.entity.ReceiverCountResponse;
import com.api.remitGuru.webapi.entity.ReceiverDataResponseDTO;
import com.api.remitGuru.webapi.entity.ReceiverDuplicateRequestDTO;
import com.api.remitGuru.webapi.entity.ReceiverNickNameRequestDTO;
import com.api.remitGuru.webapi.entity.ReceiverRequestDTO;
import com.api.remitGuru.webapi.entity.RecipientReqApproveRequestDTO;
import com.api.remitGuru.webapi.entity.RecvIbanALNRequestDTO;
import com.api.remitGuru.webapi.entity.RecvIbanResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.ReqRecipientRequestDTO;
import com.api.remitGuru.webapi.entity.ReqRecipientRequestV1DTO;
import com.api.remitGuru.webapi.entity.UserDataListRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.VerificationTokenResponseDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpReceiverResponseDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpRequestDTO;
import com.api.remitGuru.webapi.entity.WiseAccountRequirementRequestDTO;
import com.api.remitGuru.webapi.entity.WiseAccountRequirementResponseDTO;
import com.api.remitGuru.webapi.entity.WiseReceiverResponseDTO;
import com.api.remitGuru.webapi.entity.WiseTransRequirementRequestDTO;
import com.api.remitGuru.webapi.entity.WiseTransRequirementResponseDTO;
import com.api.remitGuru.webapi.entity.WalletMasterRequestDTO;
import com.api.remitGuru.webapi.entity.SendReqMoneyReminderRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.Country;
import com.api.remitGuru.webapi.service.Receiver;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;

//@io.swagger.annotations.Api(value = "Receiver Service APIs")
@Path("/")
public class RemitReceiverServicesRESTImpl {

	@POST
	@Path("/usr/recv/add-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addReceiver(@Valid ReceiverRequestDTO receiverAPIReqDto )  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + receiverAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, receiverAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverAPIReqDto.getGroupId());
		}
		else
		{
			receiverAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.addReceiver(receiverAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/usr/recv/add-receiver2")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addReceiver2(@Valid ReceiverRequestDTO receiverAPIReqDto)  throws Throwable{
	
		VerificationTokenResponseDTO remitAPIRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + receiverAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, receiverAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverAPIReqDto.getGroupId());
		}
		else
		{
			receiverAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.addReceiver2(receiverAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/verify-otp-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyOtpReceiver(@Valid VerifyOtpRequestDTO requestDto) throws Throwable{
		
		VerifyOtpReceiverResponseDTO responseDTO = new VerifyOtpReceiverResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<VerifyOtpRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<VerifyOtpRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation requestDto :" + requestDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			responseDTO = recv.verifyOtpAndValidateReceiver(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/edit-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyReceiver(@Valid ReceiverRequestDTO receiverAPIReqDto ) throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + receiverAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,receiverAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverAPIReqDto.getGroupId());
		}
		else
		{
			receiverAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.modifyReceiver(receiverAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/usr/recv/edit-receiver2")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyReceiver2(@Valid ReceiverRequestDTO receiverAPIReqDto ) throws Throwable{
	
		VerificationTokenResponseDTO remitAPIRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + receiverAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,receiverAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverAPIReqDto.getGroupId());
		}
		else
		{
			receiverAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.modifyReceiver2(receiverAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/edit-receiver-all")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyReceiverAll(@Valid ReceiverRequestDTO receiverAPIReqDto ) throws Throwable{
	
		VerificationTokenResponseDTO remitAPIRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + receiverAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,receiverAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverAPIReqDto.getGroupId());
		}
		else
		{
			receiverAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.modifyReceiverAll(receiverAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
		
	@POST
	@Path("/usr/recv/delivery-options")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDeliveryOptions(@Valid ReceiveModeRequestDTO recvModeAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO recvModeRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReceiveModeRequestDTO>> violations = validator.validate(recvModeAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ReceiveModeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			recvModeRespDTO.setStatus("F");
			recvModeRespDTO.setErrorCode("2073");
			recvModeRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvModeAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvModeAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(recvModeAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvModeAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvModeAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			recvModeRespDTO.setStatus("F");
			recvModeRespDTO.setErrorCode("2083");
			recvModeRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvModeAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvModeAPIReqDto.getGroupId());
		}
		else
		{
			recvModeAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == recvModeRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			recvModeRespDTO = recv.getGroupCountryCurrencyReceiveModeList(recvModeAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(recvModeRespDTO).build();	
	}
	
	@POST
	@Path("/usr/getWalletMasterData")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getWalletMasterData(@Valid WalletMasterRequestDTO walletMasterAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO walletMasterRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WalletMasterRequestDTO>> violations = validator.validate(walletMasterAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<WalletMasterRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			walletMasterRespDTO.setStatus("F");
			walletMasterRespDTO.setErrorCode("2073");
			walletMasterRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + walletMasterAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, walletMasterAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(walletMasterAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + walletMasterAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, walletMasterAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			walletMasterRespDTO.setStatus("F");
			walletMasterRespDTO.setErrorCode("2083");
			walletMasterRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + walletMasterAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, walletMasterAPIReqDto.getGroupId());
		}
		else
		{
			walletMasterAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == walletMasterRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			walletMasterRespDTO = recv.getWalletMasterDataList(walletMasterAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(walletMasterRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/bank-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBankList(@Valid BankListRequestDTO bnkListAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO bankListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BankListRequestDTO>> violations = validator.validate(bnkListAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<BankListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			bankListRespDTO.setStatus("F");
			bankListRespDTO.setErrorCode("2073");
			bankListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + bnkListAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, bnkListAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(bnkListAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bnkListAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, bnkListAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			bankListRespDTO.setStatus("F");
			bankListRespDTO.setErrorCode("2083");
			bankListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + bnkListAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, bnkListAPIReqDto.getGroupId());
		}
		else
		{
			bnkListAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == bankListRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			bankListRespDTO = recv.getBankList(bnkListAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(bankListRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/bank-branches")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBankBrnachList(@Valid BankBranchRequestDTO bnkBranchAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO bnkBranchListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BankBranchRequestDTO>> violations = validator.validate(bnkBranchAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<BankBranchRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			bnkBranchListRespDTO.setStatus("F");
			bnkBranchListRespDTO.setErrorCode("2073");
			bnkBranchListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + bnkBranchAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, bnkBranchAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(bnkBranchAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bnkBranchAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, bnkBranchAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			bnkBranchListRespDTO.setStatus("F");
			bnkBranchListRespDTO.setErrorCode("2083");
			bnkBranchListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + bnkBranchAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, bnkBranchAPIReqDto.getGroupId());
		}
		else
		{
			bnkBranchAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == bnkBranchListRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			bnkBranchListRespDTO = recv.getBankBranchList(bnkBranchAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(bnkBranchListRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/bank-branch-data")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getIFSCData(@Valid BankBranchRequestDTO bnkBranchAPIReqDto ) throws Throwable{
		
		BankBranchResponseDTO bnkBranchRespDTO = new BankBranchResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BankBranchRequestDTO>> violations = validator.validate(bnkBranchAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<BankBranchRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			bnkBranchRespDTO.setStatus("F");
			bnkBranchRespDTO.setErrorCode("2073");
			bnkBranchRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + bnkBranchAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, bnkBranchAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(bnkBranchAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bnkBranchAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, bnkBranchAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			bnkBranchRespDTO.setStatus("F");
			bnkBranchRespDTO.setErrorCode("2083");
			bnkBranchRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + bnkBranchAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, bnkBranchAPIReqDto.getGroupId());
		}
		else
		{
			bnkBranchAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == bnkBranchRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			bnkBranchRespDTO = recv.getBankBranchfromCode(bnkBranchAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(bnkBranchRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/check-recv-nickname")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkNickName(@Valid ReceiverNickNameRequestDTO checkNickNameReqDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReceiverNickNameRequestDTO>> violations = validator.validate(checkNickNameReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ReceiverNickNameRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + checkNickNameReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, checkNickNameReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(checkNickNameReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + checkNickNameReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, checkNickNameReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + checkNickNameReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, checkNickNameReqDto.getGroupId());
		}
		else
		{
			checkNickNameReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.checkNickName(checkNickNameReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/usr/recv/receiver-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getReceiverList(@Valid UserDataListRequestDTO userDataListReqDto ) throws Throwable{
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(userDataListReqDto);
		
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			usrDataListRespDTO = cnt.getReceiverList(userDataListReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/receiver-info")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getReceiverDetails(@Valid ReceiverNickNameRequestDTO recvNickNameReqDto ) throws Throwable {
		
		ReceiverDataResponseDTO recvDataRespDTO = new ReceiverDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReceiverNickNameRequestDTO>> violations = validator.validate(recvNickNameReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ReceiverNickNameRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2073");
			recvDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvNickNameReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvNickNameReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(recvNickNameReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvNickNameReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvNickNameReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2083");
			recvDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvNickNameReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvNickNameReqDto.getGroupId());
		}
		else
		{
			recvNickNameReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == recvDataRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			recvDataRespDTO = recv.getReceiverDetails(recvNickNameReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(recvDataRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/delete-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteReceiver(@Valid ReceiverNickNameRequestDTO recvNickNameReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReceiverNickNameRequestDTO>> violations = validator.validate(recvNickNameReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ReceiverNickNameRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvNickNameReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvNickNameReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(recvNickNameReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvNickNameReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvNickNameReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvNickNameReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvNickNameReqDto.getGroupId());
		}
		else
		{
			recvNickNameReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.deleteReceiver(recvNickNameReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/swift-code-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSwiftCodeList(@Valid BankBranchRequestDTO bankbranchReqDto ) throws Throwable {
		
		UserDataListResponseDTO swiftCodeListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BankBranchRequestDTO>> violations = validator.validate(bankbranchReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<BankBranchRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			swiftCodeListRespDTO.setStatus("F");
			swiftCodeListRespDTO.setErrorCode("2073");
			swiftCodeListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + bankbranchReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, bankbranchReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(bankbranchReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bankbranchReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, bankbranchReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			swiftCodeListRespDTO.setStatus("F");
			swiftCodeListRespDTO.setErrorCode("2083");
			swiftCodeListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + bankbranchReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, bankbranchReqDto.getGroupId());
		}
		else
		{
			bankbranchReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == swiftCodeListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			swiftCodeListRespDTO = cnt.getSwiftCodeList(bankbranchReqDto);	
		}		
		//****************** Process Request ******************************
				
		return Response.status(200).entity(swiftCodeListRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/faviorate")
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
			
			Logger.log("2073 Error in Server Side Validation favouriteReqDto : " + favouriteReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, favouriteReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + favouriteReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, favouriteReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + favouriteReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, favouriteReqDto.getGroupId());
		}
		else
		{
			favouriteReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.modifyFavourite(favouriteReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	

	@POST
	@Path("/usr/recv/relationship-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRelationshipList(@Valid UserDataListRequestDTO userDataListReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation getRelationshipList userDataListReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing getRelationshipList : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest getRelationshipList : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.getRelationshipList(userDataListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/check-duplicate-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkDuplicateReceiver(@Valid ReceiverDuplicateRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReceiverDuplicateRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ReceiverDuplicateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.checkDuplicateReceiver(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/usr/recv/validate-receiver-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateReceiverDetails(@Valid ReceiverRequestDTO receiverAPIReqDto )  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + receiverAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, receiverAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverAPIReqDto.getGroupId());
		}
		else
		{
			receiverAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.validateReceiverDetails(receiverAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/bank-state-cities")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBankSateCityList(@Valid BankListRequestDTO bnkListAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO bankListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BankListRequestDTO>> violations = validator.validate(bnkListAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<BankListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			bankListRespDTO.setStatus("F");
			bankListRespDTO.setErrorCode("2073");
			bankListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + bnkListAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, bnkListAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(bnkListAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bnkListAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, bnkListAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			bankListRespDTO.setStatus("F");
			bankListRespDTO.setErrorCode("2083");
			bankListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + bnkListAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, bnkListAPIReqDto.getGroupId());
		}
		else
		{
			bnkListAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == bankListRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			bankListRespDTO = recv.getBankStateCityList(bnkListAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(bankListRespDTO).build();	
	}

	@POST
	@Path("/usr/recv/get-bank-state-cities")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBankCityDetailsForCountry(@Valid BankListRequestDTO bnkListAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO bankListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BankListRequestDTO>> violations = validator.validate(bnkListAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<BankListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			bankListRespDTO.setStatus("F");
			bankListRespDTO.setErrorCode("2073");
			bankListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + bnkListAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, bnkListAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(bnkListAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bnkListAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, bnkListAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			bankListRespDTO.setStatus("F");
			bankListRespDTO.setErrorCode("2083");
			bankListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + bnkListAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, bnkListAPIReqDto.getGroupId());
		}
		else
		{
			bnkListAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == bankListRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			bankListRespDTO = recv.getBankCityDetailsForCountry(bnkListAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(bankListRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/modify-account-type")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyAccountType(@Valid ReceiverRequestDTO receiverRequestDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReceiverRequestDTO>> violations = validator.validate(receiverRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<ReceiverRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation modifyAccountType : " + receiverRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, receiverRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverRequestDTO.getGroupId());
		}
		else
		{
			receiverRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.modifyAccountType(receiverRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/receiver-add-count")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRecvAddCount(@Valid ReceiverNickNameRequestDTO userDataListReqDto ) throws Throwable{
		
		ReceiverCountResponse usrDataListRespDTO = new ReceiverCountResponse();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			usrDataListRespDTO = cnt.getRecvAddCount(userDataListReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/validate-bank-acc-number")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateBankAccNumber(@Valid ReceiverRequestDTO receiverAPIReqDto)  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + receiverAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, receiverAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverAPIReqDto.getGroupId());
		}
		else
		{
			receiverAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.validateBankAccNumber(receiverAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/recipient-request")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addRecipientRequest(@Valid ReqRecipientRequestDTO recvAPIReqDto)  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReqRecipientRequestDTO>> violations = validator.validate(recvAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ReqRecipientRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + recvAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvAPIReqDto.getGroupId());
		}
		else
		{
			recvAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.addRecipientRequest(recvAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/recipient-request-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRequestMoneyRecvList(@Valid UserDataListRequestDTO userDataListReqDto ) throws Throwable{
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			usrDataListRespDTO = cnt.getRequestMoneyRecvList(userDataListReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/requester-recipient-request-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRequesterRequestMoneyRecvList(@Valid UserDataListRequestDTO userDataListReqDto ) throws Throwable{
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			usrDataListRespDTO = cnt.getRequesterRequestMoneyRecvList(userDataListReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}

	@POST
	@Path("/usr/recv/recipient-request-approve")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response approveRequestRecipient(@Valid RecipientReqApproveRequestDTO receiverRequestDTO) throws Throwable {
		
		VerificationTokenResponseDTO remitAPIRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RecipientReqApproveRequestDTO>> violations = validator.validate(receiverRequestDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<RecipientReqApproveRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation modifyReceipientApprove  : " + receiverRequestDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, receiverRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverRequestDTO.getGroupId());
		}
		else
		{
			receiverRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.approveRequestRecipient(receiverRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/check-account-type")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkAccountType(@Valid ReceiverRequestDTO receiverAPIReqDto)  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + receiverAPIReqDto + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, receiverAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverAPIReqDto.getGroupId());
		}
		else
		{
			receiverAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.checkAccountType(receiverAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/validate-recv-bank-ifsc")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateRecvBankIfsc(@Valid ReceiverRequestDTO receiverAPIReqDto)  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + receiverAPIReqDto + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, receiverAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + receiverAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverAPIReqDto.getGroupId());
		}
		else
		{
			receiverAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.ValidateRecvBankIfsc(receiverAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/wise-transfer-requiremnet")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseTransferRequirment(@Valid WiseTransRequirementRequestDTO wiseTransRequirementRequestDTO)  throws Throwable{
	
		WiseTransRequirementResponseDTO remitAPIRespDTO = new WiseTransRequirementResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseTransRequirementRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseTransRequirementRequestDTO + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseTransRequirementRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, wiseTransRequirementRequestDTO.getGroupId());
		}
		else
		{
			wiseTransRequirementRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.wiseTransferRequirment(wiseTransRequirementRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/mobile-wallet-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getMobileWalletList(@Valid MobileWalletRequestDTO userDataListReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<MobileWalletRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<MobileWalletRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation getMobileWalletList userDataListReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing getMobileWalletList : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest getMobileWalletList : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.getMobileWalletList(userDataListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/wise-get-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseGetReceiver(@Valid WiseTransRequirementRequestDTO wiseTransRequirementRequestDTO)  throws Throwable{
	
		WiseReceiverResponseDTO remitAPIRespDTO = new WiseReceiverResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseTransRequirementRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseTransRequirementRequestDTO + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseTransRequirementRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, wiseTransRequirementRequestDTO.getGroupId());
		}
		else
		{
			wiseTransRequirementRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.wiseGetReceiver(wiseTransRequirementRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/wise-get-receiver-list")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseGetReceiverList(@Valid WiseTransRequirementRequestDTO wiseTransRequirementRequestDTO)  throws Throwable{
	
		WiseReceiverResponseDTO remitAPIRespDTO = new WiseReceiverResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseTransRequirementRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseTransRequirementRequestDTO + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseTransRequirementRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, wiseTransRequirementRequestDTO.getGroupId());
		}
		else
		{
			wiseTransRequirementRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.wiseGetReceiverList(wiseTransRequirementRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/add-wise-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addWiseReceiver(@Valid WiseTransRequirementRequestDTO wiseTransRequirementRequestDTO)  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseTransRequirementRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseTransRequirementRequestDTO + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseTransRequirementRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, wiseTransRequirementRequestDTO.getGroupId());
		}
		else
		{
			wiseTransRequirementRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.addWiseReceiver(wiseTransRequirementRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/add-viamerica-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addViAmericaReceiver(@Valid WiseTransRequirementRequestDTO wiseTransRequirementRequestDTO)  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseTransRequirementRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseTransRequirementRequestDTO + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseTransRequirementRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, wiseTransRequirementRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseTransRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, wiseTransRequirementRequestDTO.getGroupId());
		}
		else
		{
			wiseTransRequirementRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.addViAmericaReceiver(wiseTransRequirementRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/wise-account-requiremnet")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseAccountRequirment(@Valid WiseAccountRequirementRequestDTO wiseAccountRequirementRequestDTO)  throws Throwable{
	
		WiseAccountRequirementResponseDTO remitAPIRespDTO = new WiseAccountRequirementResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseAccountRequirementRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseAccountRequirementRequestDTO + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseAccountRequirementRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseAccountRequirementRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseAccountRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, wiseAccountRequirementRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseAccountRequirementRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, wiseAccountRequirementRequestDTO.getGroupId());
		}
		else
		{
			wiseAccountRequirementRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.wiseAccountRequirment(wiseAccountRequirementRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/usr/recv/get-recv-country-bankidentifer")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRecvIbanData(@Valid RecvIbanALNRequestDTO recvIbanAPIReqDto ) throws Throwable{
		
		RecvIbanResponseDTO recvIbanRespDTO = new RecvIbanResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RecvIbanALNRequestDTO>> violations = validator.validate(recvIbanAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RecvIbanALNRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			recvIbanRespDTO.setStatus("F");
			recvIbanRespDTO.setErrorCode("2073");
			recvIbanRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvIbanAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvIbanAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(recvIbanAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvIbanAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvIbanAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			recvIbanRespDTO.setStatus("F");
			recvIbanRespDTO.setErrorCode("2083");
			recvIbanRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvIbanAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvIbanAPIReqDto.getGroupId());
		}
		else
		{
			recvIbanAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ****************************** 
		
		if(null == recvIbanRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			recvIbanRespDTO = recv.getRecvIbanData(recvIbanAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(recvIbanRespDTO).build();	
	}
	
	@POST
	@Path("/recv/npci/npci_check_name")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getNpciCheckName(@Valid ReceiverRequestDTO receiverReqDTO) throws Throwable{
		
		RemitAPIResponseDTO usrDataListRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverReqDTO);
		
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto getNpciCheckName : " + receiverReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, receiverReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest getNpciCheckName : " + receiverReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest getNpciCheckName : " + receiverReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverReqDTO.getGroupId());
		}
		else
		{
			receiverReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			usrDataListRespDTO = cnt.getNpciCheckName(receiverReqDTO);	
		}		
		//****************** Process Request ******************************
				
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/NPCI-callback")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response getNpciCallback(String Data) throws Throwable
	{	
		RemitAPIRequestDTO remitAPIReqDTO = new RemitAPIRequestDTO();
		
		if ("".equals(Data == null ? "" : Data)) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		HashMap<String, String> txnData = new HashMap();
		
		String status = "", getRes = "";
		
		remitAPIReqDTO.setGroupId("IFR");
		remitAPIReqDTO.setDataFormat(Data);
		
		Logger.log("remitAPIReqDTO : " + remitAPIReqDTO + "\n Data : " + Data, "RemitReceiverServicesRESTImpl.java", "getNpciCallback_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		if(!"".equals(Data))
		{
			Receiver recvService = new Receiver();
			
			try
			{
				getRes = recvService.checkNpciCallback(remitAPIReqDTO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in token checkNpciCallback : " + t, "RemitReceiverServicesRESTImpl.java", "getNpciCallback_cntrl", t, Logger.CRITICAL);
			}
			
			if("S".equals(getRes))
			{
				txnData.clear();
				txnData.put("statusCode","200");
				txnData.put("statusMsg","SUCCESS");
			}
			else
			{
				txnData.clear();
				txnData.put("statusCode","1002");
				txnData.put("statusMsg","FAIL");
			}
		}
		else
		{
			txnData.clear();
			txnData.put("statusCode","1002");
			txnData.put("statusMsg","FAIL");
		}
		
		return ok().entity(txnData).build();
	}
	
	@POST
	@Path("/recv/npci/get_npci_data")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getNpciData(@Valid ReceiverRequestDTO receiverReqDTO) throws Throwable{
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverReqDTO);
		
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto getNpciData : " + receiverReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, receiverReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest getNpciData : " + receiverReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest getNpciData : " + receiverReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverReqDTO.getGroupId());
		}
		else
		{
			receiverReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			usrDataListRespDTO = cnt.getNpciData(receiverReqDTO);	
		}		
		//****************** Process Request ******************************
				
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/recv/get_recv_txn_count")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRecvTxnCount(@Valid ReceiverRequestDTO receiverReqDTO) throws Throwable{
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(receiverReqDTO);
		
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto getRecvTxnCount : " + receiverReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, receiverReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(receiverReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest getRecvTxnCount : " + receiverReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, receiverReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Error in Receiver Transaction Count");		
			Logger.log("2083 Error in inserting tranferRequest getRecvTxnCount : " + receiverReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, receiverReqDTO.getGroupId());
		}
		else
		{
			receiverReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			usrDataListRespDTO = cnt.getRecvTxnCount(receiverReqDTO);	
		}		
		//****************** Process Request ******************************
				
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	//getTransactionType

	@POST
	@Path("/usr/recv/get-transaction-type") 
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionType(@Valid ReceiveModeRequestDTO recvModeAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO recvModeRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReceiveModeRequestDTO>> violations = validator.validate(recvModeAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ReceiveModeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			recvModeRespDTO.setStatus("F");
			recvModeRespDTO.setErrorCode("2073");
			recvModeRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvModeAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvModeAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(recvModeAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvModeAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvModeAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			recvModeRespDTO.setStatus("F");
			recvModeRespDTO.setErrorCode("2083");
			recvModeRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvModeAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvModeAPIReqDto.getGroupId());
		}
		else
		{
			recvModeAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == recvModeRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			recvModeRespDTO = recv.getGroupCountryCurrencyTransactionType(recvModeAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(recvModeRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/recipient-request-v1")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addRecipientRequestV1(@Valid ReqRecipientRequestV1DTO recvAPIReqV1Dto)  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReqRecipientRequestV1DTO>> violations = validator.validate(recvAPIReqV1Dto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ReqRecipientRequestV1DTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvAPIReqV1Dto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvAPIReqV1Dto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(recvAPIReqV1Dto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvAPIReqV1Dto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvAPIReqV1Dto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvAPIReqV1Dto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvAPIReqV1Dto.getGroupId());
		}
		else
		{
			recvAPIReqV1Dto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.addRecipientRequestV1(recvAPIReqV1Dto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/requestmoney-recipient-payables-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRequesterRequestMoneyPayableList(@Valid UserDataListRequestDTO userDataListReqDto ) throws Throwable{
		
		UserDataListResponseDTO usrDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2073");
			usrDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListRespDTO.setStatus("F");
			usrDataListRespDTO.setErrorCode("2083");
			usrDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			usrDataListRespDTO = cnt.getRequesterRequestMoneyPayableList(userDataListReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(usrDataListRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv/send-reqmoney-reminder")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response sendReqMoneyReminder(@Valid SendReqMoneyReminderRequestDTO sendReqMoneyReminderReqDTO)  throws Throwable{
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();				
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendReqMoneyReminderRequestDTO>> violations = validator.validate(sendReqMoneyReminderReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendReqMoneyReminderRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + sendReqMoneyReminderReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, sendReqMoneyReminderReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(sendReqMoneyReminderReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + sendReqMoneyReminderReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, sendReqMoneyReminderReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + sendReqMoneyReminderReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, sendReqMoneyReminderReqDTO.getGroupId());
		}
		else
		{
			sendReqMoneyReminderReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver recv = new Receiver();
			remitAPIRespDTO = recv.sendReqMoneyReminder(sendReqMoneyReminderReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
}

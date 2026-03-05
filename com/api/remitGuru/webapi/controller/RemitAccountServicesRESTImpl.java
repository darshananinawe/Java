package com.api.remitGuru.webapi.controller;

import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.ACHAccountDataRequestDTO;
import com.api.remitGuru.webapi.entity.ACHAccountDeleteRequestDTO;
import com.api.remitGuru.webapi.entity.ACHAccountListRequestDTO;
import com.api.remitGuru.webapi.entity.ACHAccountNickNameRequestDTO;
import com.api.remitGuru.webapi.entity.AccountTypeRequestDTO;
import com.api.remitGuru.webapi.entity.BankNameRequestDTO;
import com.api.remitGuru.webapi.entity.C2RCRNDataRequestDTO;
import com.api.remitGuru.webapi.entity.CheckDuplicateRemitterRequestDTO;
import com.api.remitGuru.webapi.entity.FaviorateAccRequestDTO;
import com.api.remitGuru.webapi.entity.PaymentOptionRequestDTO;
import com.api.remitGuru.webapi.entity.PlaidAccountRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RoutingNumberRequestDTO;
import com.api.remitGuru.webapi.entity.SenderACHAccountAddRequestDTO;
import com.api.remitGuru.webapi.entity.SenderAccountAddRequestDTO;
import com.api.remitGuru.webapi.entity.SenderAccountDataRequestDTO;
import com.api.remitGuru.webapi.entity.SenderAccountDeleteRequestDTO;
import com.api.remitGuru.webapi.entity.SenderAccountListRequestDTO;
import com.api.remitGuru.webapi.entity.SenderAccountNumberReqDTO;
import com.api.remitGuru.webapi.entity.SenderAccountNumberRespDTO;
import com.api.remitGuru.webapi.entity.SenderBankAccNickNameRequestDTO;
import com.api.remitGuru.webapi.entity.SubDollarTransferRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.ValidateSwiftRequestDTO;
import com.api.remitGuru.webapi.entity.VirtualAccountRequestDTO;
import com.api.remitGuru.webapi.entity.VirtualAccountResponseDTO;
import com.api.remitGuru.webapi.entity.VirtualPaabookRequestDTO;
import com.api.remitGuru.webapi.entity.YodleeAccountStatusRequestDTO;
import com.api.remitGuru.webapi.entity.YodleeCallbackRequestDTO;
import com.api.remitGuru.webapi.entity.YodleeRequestDTO;
import com.api.remitGuru.webapi.entity.YodleeResponseDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.Account;
import com.api.remitGuru.webapi.service.Country;

//@io.swagger.annotations.Api(value = "Account Service APIs")
@Path("/")
public class RemitAccountServicesRESTImpl {
	
	@GET
	@Path("/acc/test")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response test(@Valid RemitAPIRequestDTO remitAPIReqDto ) {
		
		//****************** Store Data in requestHandlerDataObject  ******************
		
		
		//****************** Validate Data in requestHandlerDataObject ****************
		
		return Response.status(200).entity(remitAPIReqDto).build();	
	}
	
	@POST
	@Path("/usr/acc/add-send-bank-accounts")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addSenderAccount(@Valid SenderAccountAddRequestDTO addSenderAccountAPIReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderAccountAddRequestDTO>> violations = validator.validate(addSenderAccountAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderAccountAddRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + addSenderAccountAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(addSenderAccountAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, addSenderAccountAPIReqDto.getGroupId());
		}
		else
		{
			addSenderAccountAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.addSenderAccount(addSenderAccountAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/send-bank-account-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderAccountList(@Valid SenderAccountListRequestDTO senderAccountListAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderAccountListRequestDTO>> violations = validator.validate(senderAccountListAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderAccountListRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation senderAccountListAPIReqDto : " + senderAccountListAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, senderAccountListAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(senderAccountListAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderAccountListAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, senderAccountListAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + senderAccountListAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, senderAccountListAPIReqDto.getGroupId());
		}
		else
		{
			senderAccountListAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getSenderAccountList(senderAccountListAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/usr/acc/send-bank-accounts")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderAccountData(@Valid SenderAccountDataRequestDTO senderAccountDataAPIReqDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderAccountDataRequestDTO>> violations = validator.validate(senderAccountDataAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderAccountDataRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation senderAccountDataAPIReqDto : " + senderAccountDataAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, senderAccountDataAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(senderAccountDataAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderAccountDataAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, senderAccountDataAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + senderAccountDataAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, senderAccountDataAPIReqDto.getGroupId());
		}
		else
		{
			senderAccountDataAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getSenderAccountData(senderAccountDataAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/usr/acc/delete-send-bank-account")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteSenderAccount(@Valid SenderAccountDeleteRequestDTO senderAccountDeleteAPIReqDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderAccountDeleteRequestDTO>> violations = validator.validate(senderAccountDeleteAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderAccountDeleteRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation senderAccountDeleteAPIReqDto : " + senderAccountDeleteAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, senderAccountDeleteAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(senderAccountDeleteAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderAccountDeleteAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, senderAccountDeleteAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + senderAccountDeleteAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, senderAccountDeleteAPIReqDto.getGroupId());
		}
		else
		{
			senderAccountDeleteAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.deleteSenderAccount(senderAccountDeleteAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/usr/acc/validate-bank-codes")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateBankCode(@Valid ValidateSwiftRequestDTO validateSwiftAPIReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ValidateSwiftRequestDTO>> violations = validator.validate(validateSwiftAPIReqDto);
		if(!violations.isEmpty())
		{
			
			String errorMessage = "";
			for (ConstraintViolation<ValidateSwiftRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation validateSwiftAPIReqDto : " + validateSwiftAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, validateSwiftAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(validateSwiftAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + validateSwiftAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, validateSwiftAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + validateSwiftAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, validateSwiftAPIReqDto.getGroupId());
		}
		else
		{
			validateSwiftAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.validateBankCode(validateSwiftAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/account-type-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAccountTypeList(@Valid AccountTypeRequestDTO accTypeReqDto ) throws Throwable {
		
		UserDataListResponseDTO accListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AccountTypeRequestDTO>> violations = validator.validate(accTypeReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AccountTypeRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			accListRespDTO.setStatus("F");
			accListRespDTO.setErrorCode("2073");
			accListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + accTypeReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, accTypeReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(accTypeReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + accTypeReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, accTypeReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			accListRespDTO.setStatus("F");
			accListRespDTO.setErrorCode("2083");
			accListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + accTypeReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, accTypeReqDto.getGroupId());
		}
		else
		{
			accTypeReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == accListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			accListRespDTO = cnt.getaccountTypeList(accTypeReqDto);	
		}		
		//****************** Process Request ******************************
				
		return Response.status(200).entity(accListRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/check-bank-account-nickname")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkBankAccNickname(@Valid SenderBankAccNickNameRequestDTO checkNickNameReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderBankAccNickNameRequestDTO>> violations = validator.validate(checkNickNameReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderBankAccNickNameRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation senderAccountDeleteAPIReqDto : " + checkNickNameReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, checkNickNameReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + checkNickNameReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, checkNickNameReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + checkNickNameReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, checkNickNameReqDto.getGroupId());
		}
		else
		{
			checkNickNameReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.checkBankAccNickname(checkNickNameReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/add-ach-bank-accounts")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addACHAccount(@Valid SenderACHAccountAddRequestDTO senderAchAccAddReqDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderACHAccountAddRequestDTO>> violations = validator.validate(senderAchAccAddReqDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderACHAccountAddRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + senderAchAccAddReqDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(senderAchAccAddReqDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderAchAccAddReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + senderAchAccAddReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, senderAchAccAddReqDTO.getGroupId());
		}
		else
		{
			senderAchAccAddReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.addACHAccount(senderAchAccAddReqDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/ach-account-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderACHAccountList(@Valid ACHAccountListRequestDTO achAccountListRequestDTO ) throws Throwable {
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ACHAccountListRequestDTO>> violations = validator.validate(achAccountListRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<ACHAccountListRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation achAccountListRequestDTO : " + achAccountListRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, achAccountListRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(achAccountListRequestDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + achAccountListRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, achAccountListRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + achAccountListRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, achAccountListRequestDTO.getGroupId());
		}
		else
		{
			achAccountListRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getACHAccountList(achAccountListRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/ach-account-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getACHAccountData(@Valid ACHAccountDataRequestDTO achAccDataRequestDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ACHAccountDataRequestDTO>> violations = validator.validate(achAccDataRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<ACHAccountDataRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation achAccDataRequestDTO : " + achAccDataRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, achAccDataRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(achAccDataRequestDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + achAccDataRequestDTO, "achAccDataRequestDTO.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, achAccDataRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + achAccDataRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, achAccDataRequestDTO.getGroupId());
		}
		else
		{
			achAccDataRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getACHAccountData(achAccDataRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/modify-send-bank-accounts")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifySenderAccount(@Valid SenderAccountAddRequestDTO addSenderAccountAPIReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderAccountAddRequestDTO>> violations = validator.validate(addSenderAccountAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderAccountAddRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in modifyAccount Server Side Validation remitAPIReqDto : " + addSenderAccountAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(addSenderAccountAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting modifyAccount Request : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, addSenderAccountAPIReqDto.getGroupId());
		}
		else
		{
			addSenderAccountAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.modifySenderAccount(addSenderAccountAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/modify-ach-account")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyACHAccount(@Valid SenderACHAccountAddRequestDTO senderACHAccountAddRequestDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderACHAccountAddRequestDTO>> violations = validator.validate(senderACHAccountAddRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderACHAccountAddRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in modifyAccount Server Side Validation remitAPIReqDto : " + senderACHAccountAddRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, senderACHAccountAddRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(senderACHAccountAddRequestDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderACHAccountAddRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, senderACHAccountAddRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting modifyAccount Request : " + senderACHAccountAddRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, senderACHAccountAddRequestDTO.getGroupId());
		}
		else
		{
			senderACHAccountAddRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.modifyACHAccount(senderACHAccountAddRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/delete-ach-account")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteACHAccount(@Valid ACHAccountDeleteRequestDTO achAccountDeleteRequestDTO ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ACHAccountDeleteRequestDTO>> violations = validator.validate(achAccountDeleteRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<ACHAccountDeleteRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation ACHAccountDeleteRequestDTO : " + achAccountDeleteRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, achAccountDeleteRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(achAccountDeleteRequestDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + achAccountDeleteRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, achAccountDeleteRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + achAccountDeleteRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, achAccountDeleteRequestDTO.getGroupId());
		}
		else
		{
			achAccountDeleteRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.deleteACHAccount(achAccountDeleteRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/usr/acc/abroad-bank-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAbroadBankList(@Valid SenderAccountAddRequestDTO abroadBankListAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderAccountAddRequestDTO>> violations = validator.validate(abroadBankListAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderAccountAddRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation abroadBankListAPIReqDto : " + abroadBankListAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, abroadBankListAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(abroadBankListAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + abroadBankListAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, abroadBankListAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + abroadBankListAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, abroadBankListAPIReqDto.getGroupId());
		}
		else
		{
			abroadBankListAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getAbroadBankList(abroadBankListAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/usr/acc/routing-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRoutingList(@Valid SenderAccountAddRequestDTO routingListAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderAccountAddRequestDTO>> violations = validator.validate(routingListAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderAccountAddRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation routingListAPIReqDto : " + routingListAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, routingListAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(routingListAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + routingListAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, routingListAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + routingListAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, routingListAPIReqDto.getGroupId());
		}
		else
		{
			routingListAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getRoutingList(routingListAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/yodlee-verification-link")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getYodleeVeriLink(@Valid YodleeRequestDTO yodleeRequestDTO) throws Throwable {
		
		YodleeResponseDTO yodleeRespDTO = new YodleeResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<YodleeRequestDTO>> violations = validator.validate(yodleeRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<YodleeRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			yodleeRespDTO.setStatus("F");
			yodleeRespDTO.setErrorCode("2073");
			yodleeRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation routingListAPIReqDto : " + yodleeRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(yodleeRequestDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + yodleeRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, yodleeRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			yodleeRespDTO.setStatus("F");
			yodleeRespDTO.setErrorCode("2083");
			yodleeRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + yodleeRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, yodleeRequestDTO.getGroupId());
		}
		else
		{
			yodleeRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == yodleeRespDTO.getErrorCode())
		{
			Account account = new Account();
			if ("IUS".equalsIgnoreCase(yodleeRequestDTO.getGroupId()) || "BT".equalsIgnoreCase(yodleeRequestDTO.getGroupId()))
			{
				yodleeRespDTO = account.getYodleeVeriLinkV3(yodleeRequestDTO);
			}
			else
			{
				yodleeRespDTO = account.getYodleeVeriLink(yodleeRequestDTO);
			}
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(yodleeRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/send-account-add-count")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderAccountCount(@Valid RemitAPIRequestDTO remitAPIRequestDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + remitAPIRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getSenderAccountCount(remitAPIRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/ach-account-add-count")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAchAccountCount(@Valid RemitAPIRequestDTO remitAPIRequestDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + remitAPIRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getAchAccountCount(remitAPIRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/sub-dollar-verify")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSubDollarVerification(@Valid SubDollarTransferRequestDTO subDollarTransferRequestDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SubDollarTransferRequestDTO>> violations = validator.validate(subDollarTransferRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SubDollarTransferRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation subDollarTransferRequestDTO : " + subDollarTransferRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, subDollarTransferRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(subDollarTransferRequestDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + subDollarTransferRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, subDollarTransferRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + subDollarTransferRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, subDollarTransferRequestDTO.getGroupId());
		}
		else
		{
			subDollarTransferRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getSubDollarVerification(subDollarTransferRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/yodlee-callback-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateYodlleCallbackResponse(@Valid YodleeCallbackRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<YodleeCallbackRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<YodleeCallbackRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : yodlee-callback-response : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Account acc = new Account();
			if ("IUS".equalsIgnoreCase(requestDto.getGroupId()) || "BT".equalsIgnoreCase(requestDto.getGroupId()))
			{
				remitAPIRespDTO = acc.updateYodlleCallbackResponseV3(requestDto);	
			}
			else
			{
				remitAPIRespDTO = acc.updateYodlleCallbackResponse(requestDto);	
			}
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/payment-option")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPaymentOptions(@Valid PaymentOptionRequestDTO paymentOptionRequestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PaymentOptionRequestDTO>> violations = validator.validate(paymentOptionRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PaymentOptionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : payment-option : " + paymentOptionRequestDto + "\nerrorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, paymentOptionRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(paymentOptionRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + paymentOptionRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, paymentOptionRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + paymentOptionRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, paymentOptionRequestDto.getGroupId());
		}
		else
		{
			paymentOptionRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account acc = new Account();
			remitAPIRespDTO = acc.getPaymentOptions(paymentOptionRequestDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/check-rib-bank-exist")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkRibBankExists(@Valid RemitAPIRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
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
			
			Logger.log("2073 Error in Server Side Validation : check-rib-bank-exist : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Account acc = new Account();
			remitAPIRespDTO = acc.checkRibBankExists(requestDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	
	@POST
	@Path("/usr/acc/check-duplicate-send-account")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkDuplicateSendAccount(@Valid CheckDuplicateRemitterRequestDTO checkDuplicateRemitterRequestDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CheckDuplicateRemitterRequestDTO>> violations = validator.validate(checkDuplicateRemitterRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<CheckDuplicateRemitterRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation checkDuplicateSendAccount : " + checkDuplicateRemitterRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, checkDuplicateRemitterRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(checkDuplicateRemitterRequestDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + checkDuplicateRemitterRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, checkDuplicateRemitterRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + checkDuplicateRemitterRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, checkDuplicateRemitterRequestDTO.getGroupId());
		}
		else
		{
			checkDuplicateRemitterRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.checkDuplicateSendAccount(checkDuplicateRemitterRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/validate-routing-number")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRoutingNumberData(@Valid RoutingNumberRequestDTO routingNumberRequestDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RoutingNumberRequestDTO>> violations = validator.validate(routingNumberRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<RoutingNumberRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation routingNumberRequestDTO : " + routingNumberRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, routingNumberRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(routingNumberRequestDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + routingNumberRequestDTO, "achAccDataRequestDTO.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, routingNumberRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + routingNumberRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, routingNumberRequestDTO.getGroupId());
		}
		else
		{
			routingNumberRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getRoutingNumberData(routingNumberRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@PermitAll
	@POST
	@Path("/usr/acc/check-ach-account-nickname")
	@RemitAPIAudit 
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkAchAccNickName(@Valid ACHAccountNickNameRequestDTO checkNickNameReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ACHAccountNickNameRequestDTO>> violations = validator.validate(checkNickNameReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<ACHAccountNickNameRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation checkNickNameReqDto : " + checkNickNameReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, checkNickNameReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + checkNickNameReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, checkNickNameReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + checkNickNameReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, checkNickNameReqDto.getGroupId());
		}
		else
		{
			checkNickNameReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.checkAchAccNickName(checkNickNameReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/check-yodlee-account-status")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkYodleeAccountStatus(@Valid YodleeAccountStatusRequestDTO yodleeAccStatusReqDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<YodleeAccountStatusRequestDTO>> violations = validator.validate(yodleeAccStatusReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<YodleeAccountStatusRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation yodleeAccStatusReqDto : " + yodleeAccStatusReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, yodleeAccStatusReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(yodleeAccStatusReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + yodleeAccStatusReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, yodleeAccStatusReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + yodleeAccStatusReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, yodleeAccStatusReqDto.getGroupId());
		}
		else
		{
			yodleeAccStatusReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.checkYodleeAccountStatus(yodleeAccStatusReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/get-routing-number")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRoutingNumberFromBankName(@Valid BankNameRequestDTO bankNameReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BankNameRequestDTO>> violations = validator.validate(bankNameReqDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<BankNameRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation bankNameReqDTO : " + bankNameReqDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, bankNameReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(bankNameReqDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bankNameReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, bankNameReqDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + bankNameReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, bankNameReqDTO.getGroupId());
		}
		else
		{
			bankNameReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getRoutingNumberFromBankName(bankNameReqDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/get-bank-name-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBankNameList(@Valid BankNameRequestDTO bankNameReqDTO) throws Throwable {
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BankNameRequestDTO>> violations = validator.validate(bankNameReqDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<BankNameRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation routingListAPIReqDto : " + bankNameReqDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, bankNameReqDTO.getGroupId());
			
			return null;
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(bankNameReqDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bankNameReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, bankNameReqDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + bankNameReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, bankNameReqDTO.getGroupId());
		}
		else
		{
			bankNameReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getBankNameList(bankNameReqDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/check-duplicate-ach-account")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkDuplicateACHAccount(@Valid CheckDuplicateRemitterRequestDTO checkDuplicateRemitterRequestDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CheckDuplicateRemitterRequestDTO>> violations = validator.validate(checkDuplicateRemitterRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<CheckDuplicateRemitterRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation checkDuplicateSendAccount : " + checkDuplicateRemitterRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, checkDuplicateRemitterRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(checkDuplicateRemitterRequestDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + checkDuplicateRemitterRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, checkDuplicateRemitterRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + checkDuplicateRemitterRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, checkDuplicateRemitterRequestDTO.getGroupId());
		}
		else
		{
			checkDuplicateRemitterRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.checkDuplicateACHAccount(checkDuplicateRemitterRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/add-plaid-account-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addPlaidAccountResponse(@Valid PlaidAccountRequestDTO remitAPIRequestDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation checkDuplicateSendAccount : " + remitAPIRequestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + remitAPIRequestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.addPlaidAccountResponse(remitAPIRequestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/faviorate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyAccFavourite(@Valid FaviorateAccRequestDTO favouriteReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<FaviorateAccRequestDTO>> violations = validator.validate(favouriteReqDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<FaviorateAccRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation favouriteReqDto : " + favouriteReqDto + "\nerrorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.jsp", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + favouriteReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + favouriteReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR,favouriteReqDto.getGroupId().toUpperCase());
		}
		else
		{
			favouriteReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account acc = new Account();
			remitAPIRespDTO = acc.modifyAccFavourite(favouriteReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/acc/create-virtual-accounts")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createVirtualAccount(@Valid VirtualAccountRequestDTO addSenderAccountAPIReqDto ) throws Throwable {
		
		VirtualAccountResponseDTO remitAPIRespDTO = new VirtualAccountResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<VirtualAccountRequestDTO>> violations = validator.validate(addSenderAccountAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<VirtualAccountRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + addSenderAccountAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(addSenderAccountAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, addSenderAccountAPIReqDto.getGroupId());
		}
		else
		{
			addSenderAccountAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.createVirtualAccount(addSenderAccountAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/virtual-account-list")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getVirtualAccountsList(@Valid RemitAPIRequestDTO addSenderAccountAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(addSenderAccountAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + addSenderAccountAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(addSenderAccountAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, addSenderAccountAPIReqDto.getGroupId());
		}
		else
		{
			addSenderAccountAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getVirtualAccountsList(addSenderAccountAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/virtual-account-passbook")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getVirtualAccountsPassbook(@Valid VirtualPaabookRequestDTO addSenderAccountAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<VirtualPaabookRequestDTO>> violations = validator.validate(addSenderAccountAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<VirtualPaabookRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + addSenderAccountAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(addSenderAccountAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, addSenderAccountAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + addSenderAccountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, addSenderAccountAPIReqDto.getGroupId());
		}
		else
		{
			addSenderAccountAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getVirtualAccountsPassbook(addSenderAccountAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/usr/acc/update-virtual-passbook-status")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyVirtualAccountPassbookStatus(@Valid VirtualPaabookRequestDTO favouriteReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<VirtualPaabookRequestDTO>> violations = validator.validate(favouriteReqDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<VirtualPaabookRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation favouriteReqDto : " + favouriteReqDto + "\nerrorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.jsp", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + favouriteReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL,favouriteReqDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + favouriteReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR,favouriteReqDto.getGroupId().toUpperCase());
		}
		else
		{
			favouriteReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account acc = new Account();
			remitAPIRespDTO = acc.modifyVirtualAccountPassbookStatus(favouriteReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/acc/kotak-bank-account-enquiry")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getKotakAccountDetails(@Valid C2RCRNDataRequestDTO kotakAccountEnquiryReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<C2RCRNDataRequestDTO>> violations = validator.validate(kotakAccountEnquiryReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<C2RCRNDataRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation kotakAccountEnquiryReqDto : " + kotakAccountEnquiryReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, kotakAccountEnquiryReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(kotakAccountEnquiryReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + kotakAccountEnquiryReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, kotakAccountEnquiryReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + kotakAccountEnquiryReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, kotakAccountEnquiryReqDto.getGroupId());
		}
		else
		{
			kotakAccountEnquiryReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.kotakAccountEnquiryDetails(kotakAccountEnquiryReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/payment-virtual-account-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPaymentVirtualAccountDetails(@Valid VirtualPaabookRequestDTO requestDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<VirtualPaabookRequestDTO>> violations = validator.validate(requestDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<VirtualPaabookRequestDTO> violation : violations) {
			
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation requestDTO : " + requestDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, requestDTO.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDTO, "achAccDataRequestDTO.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, requestDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + requestDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, requestDTO.getGroupId());
		}
		else
		{
			requestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getPaymentVirtualAccountDetails(requestDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/usr/acc/add-via-ach-bank-accounts")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addViaACHAccount(@Valid SenderACHAccountAddRequestDTO senderAchAccAddReqDTO ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderACHAccountAddRequestDTO>> violations = validator.validate(senderAchAccAddReqDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderACHAccountAddRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + senderAchAccAddReqDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(senderAchAccAddReqDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderAchAccAddReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + senderAchAccAddReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, senderAchAccAddReqDTO.getGroupId());
		}
		else
		{
			senderAchAccAddReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.addViaACHAccount(senderAchAccAddReqDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/get-account-balance")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAccountBalance(@Valid SenderAccountNumberReqDTO senderAchAccAddReqDTO ) throws Throwable {
		
		SenderAccountNumberRespDTO remitAPIRespDTO = new SenderAccountNumberRespDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderAccountNumberReqDTO>> violations = validator.validate(senderAchAccAddReqDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderAccountNumberReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + senderAchAccAddReqDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(senderAchAccAddReqDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderAchAccAddReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + senderAchAccAddReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, senderAchAccAddReqDTO.getGroupId());
		}
		else
		{
			senderAchAccAddReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getAccountBalance(senderAchAccAddReqDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/acc/get-provider-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON) 
	public Response getProviderList(@Valid UserDataListRequestDTO providerDataListRequestDto) throws Throwable {
		
		//PinCodeMasterResponseDTO remitAPIRespDTO = new PinCodeMasterResponseDTO();		
		UserDataListResponseDTO providerDataListResponseDto = new UserDataListResponseDTO();
		
		Account accnt = new Account();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(providerDataListRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			providerDataListResponseDto.setStatus("F");
			providerDataListResponseDto.setErrorCode("2073");
			providerDataListResponseDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation providerDataListRequestDto getProviderList  : " + providerDataListRequestDto + "\nerrorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, providerDataListRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(providerDataListRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in insert of getProviderList : " + providerDataListRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, providerDataListRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			providerDataListResponseDto.setStatus("F");
			providerDataListResponseDto.setErrorCode("2083");
			providerDataListResponseDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest getProviderList : " + providerDataListRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, providerDataListRequestDto.getGroupId());
		}
		else
		{
			providerDataListRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == providerDataListResponseDto.getErrorCode())
		{
			providerDataListResponseDto = accnt.getProviderList(providerDataListRequestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(providerDataListResponseDto).build();
	}
	
	@POST
	@Path("/usr/acc/get-sender-account-balance")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderAccountBalance(@Valid SenderAccountNumberReqDTO senderAchAccAddReqDTO ) throws Throwable {
		
		SenderAccountNumberRespDTO remitAPIRespDTO = new SenderAccountNumberRespDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderAccountNumberReqDTO>> violations = validator.validate(senderAchAccAddReqDTO);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<SenderAccountNumberReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + senderAchAccAddReqDTO + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(senderAchAccAddReqDTO);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderAchAccAddReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, senderAchAccAddReqDTO.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + senderAchAccAddReqDTO, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, senderAchAccAddReqDTO.getGroupId());
		}
		else
		{
			senderAchAccAddReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account account = new Account();
			remitAPIRespDTO = account.getSenderAccountBalance(senderAchAccAddReqDTO);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
}
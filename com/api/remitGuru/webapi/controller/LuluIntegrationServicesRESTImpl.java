package com.api.remitGuru.webapi.controller;

import java.util.ArrayList;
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

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.LuluIntegration;
import com.api.remitGuru.webapi.entity.LuluConfirmTransactionReqDTO;
import com.api.remitGuru.webapi.entity.LuluCreateQuoteRequestDTO;
import com.api.remitGuru.webapi.entity.LuluCreateTransactionReqDTO;
import com.api.remitGuru.webapi.entity.LuluEnquireTransactionReqDTO;
import com.api.remitGuru.webapi.entity.LuluGetCodesRequestDTO;
import com.api.remitGuru.webapi.entity.LuluGetRatesRequestDTO;
import com.api.remitGuru.webapi.entity.LuluGetServiceCorridorRequestDto;
import com.api.remitGuru.webapi.entity.LuluLookupRequestDTO;
import com.api.remitGuru.webapi.entity.LuluMasterBanksRequestDTO;
import com.api.remitGuru.webapi.entity.LuluMasterBranchesRequestDTO;
import com.api.remitGuru.webapi.entity.LuluOnboardingRequestDTO;
import com.api.remitGuru.webapi.entity.LuluRequestEkycDTO;
import com.api.remitGuru.webapi.entity.LuluResponseDTO;
import com.api.remitGuru.webapi.entity.LuluUaePassRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.LuluIntegrationServices;

//@io.swagger.annotations.Api(value = "LULU Service APIs")
@Path("/")
public class LuluIntegrationServicesRESTImpl {

	private static final String callerFileName = "LuluServicesRESTImpl";
	private static final String logFileName = "LuluServices";

	@POST
	@Path("/lulu/access-token")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAccessToken(@Valid RemitAPIRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.getAccessToken(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/codes")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCodes(@Valid LuluGetCodesRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluGetCodesRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluGetCodesRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.getCodes(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/onboarding")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response onBoarding(@Valid LuluOnboardingRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluOnboardingRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluOnboardingRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.onBoarding(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}
	
	@POST
	@Path("/lulu/onboarding-v2")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response onBoardingV2(@Valid LuluOnboardingRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluOnboardingRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluOnboardingRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.onBoardingV2(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/service-corridor")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getServiceCorridor(@Valid LuluGetServiceCorridorRequestDto requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluGetServiceCorridorRequestDto>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluGetServiceCorridorRequestDto> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.getServiceCorridor(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/rates")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRates(@Valid LuluGetRatesRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluGetRatesRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluGetRatesRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.getRates(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/master-banks")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getMasterBanks(@Valid LuluMasterBanksRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluMasterBanksRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluMasterBanksRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.getMasterBanks(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/master-branches")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getMasterBranches(@Valid LuluMasterBranchesRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluMasterBranchesRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluMasterBranchesRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.getMasterBranches(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/create-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createTransaction(@Valid LuluCreateTransactionReqDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluCreateTransactionReqDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluCreateTransactionReqDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.createTransaction(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/create-quote")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createQuote(@Valid LuluCreateQuoteRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluCreateQuoteRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluCreateQuoteRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.createQuote(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/confirm-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response confirmTransaction(@Valid LuluConfirmTransactionReqDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluConfirmTransactionReqDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluConfirmTransactionReqDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.confirmTransaction(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/uaepass-presentation")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response uaepassPresentation(@Valid LuluUaePassRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluUaePassRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluUaePassRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.uaepassPresentation(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/lookup")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response lookup(@Valid LuluLookupRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluLookupRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluLookupRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.lookup(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/lookup-v2")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response lookupV2(@Valid LuluLookupRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluLookupRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluLookupRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.lookupV2(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	
	@POST
	@Path("/lulu/check-availablity")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkAvailablity(@Valid LuluLookupRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluLookupRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluLookupRequestDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.checkAvailablity(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/enquire-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response enquireTransaction(@Valid LuluEnquireTransactionReqDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluEnquireTransactionReqDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluEnquireTransactionReqDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.enquireTransaction(requestDto);
			
			/****** START : Code to capture commission / tax from lulu **/
			try {			
				
				Logger.log("After calling enquireTransaction :responseDTO.getStatus() :"+responseDTO.getStatus(), callerFileName, logFileName, null, Logger.INFO, requestDto.getGroupId());
				
				if("S".equals(responseDTO.getStatus()))
				{
					double luluTxnComm = 0.0d, luluTxnTax = 0.0d;
					JSONObject parsedResponse = null;
					JSONArray dataJArry = null;
					
					HashMap<String, Object> resultData = (HashMap<String, Object>) responseDTO.getResultData();

					Logger.log("After calling enquireTransaction :resultData :"+resultData, callerFileName, logFileName, null, Logger.INFO, requestDto.getGroupId());
					
					String apiResp = (String) resultData.get("data");
					

					Logger.log("Before calling the method :insertUpdateLuluTxnDetails() apiResp :"+apiResp, callerFileName, logFileName, null, Logger.INFO, requestDto.getGroupId());
					
					
					parsedResponse = new JSONObject(apiResp);
					//JSONObject ekyc_data = parsedResponse.getJSONObject("data");				
					JSONObject ekyc_data1 = parsedResponse.getJSONObject("transaction");	
					

					Logger.log("Before calling the method :insertUpdateLuluTxnDetails() ekyc_data1 :"+ekyc_data1, callerFileName, logFileName, null, Logger.INFO, requestDto.getGroupId());
					
					
					dataJArry = (JSONArray) ekyc_data1.get("fee_details");
					

					Logger.log("Before calling the method :insertUpdateLuluTxnDetails() dataJArry :"+dataJArry, callerFileName, logFileName, null, Logger.INFO, requestDto.getGroupId());
				
					
					if(dataJArry != null)
					{				
						for (int i = 0; i < dataJArry.length(); i++) 
						{
							JSONObject object = dataJArry.getJSONObject(i);
													
							if(object.getString("type") != null && "COMMISSION".equals(object.getString("type")))
								luluTxnComm = object.getDouble("amount");
							
							if(object.getString("type") != null && "TAX".equals(object.getString("type")))
								luluTxnTax = object.getDouble("amount");				
						}
						
						/** START : Code to update comission & tax for the lulu txn ***/
						ArrayList<String> userData = new ArrayList<>();
						userData.add(requestDto.getGroupId()); //0
						userData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); //1
						userData.add(requestDto.getTransactionRefNumber() == null ? "" : requestDto.getTransactionRefNumber()); //2
						userData.add("" +luluTxnComm); //3
						userData.add("" +luluTxnTax);  //4
						userData.add("-7");  //5- updatedby
						
						LuluIntegration luluIntCntr = new LuluIntegration();
						
						Logger.log("Before calling the method :insertUpdateLuluTxnDetails() userData :"+userData, callerFileName, logFileName, null, Logger.INFO, requestDto.getGroupId());
						
						int updRes = luluIntCntr.insertUpdateLuluTxnDetails(userData);
						
						/** END : Code to update comission & tax for the lulu txn ***/						
					}
				}
			}
			catch(Exception e)
			{
				Logger.log("Error in capturing commission and tax", callerFileName, logFileName, e, Logger.CRITICAL, requestDto.getGroupId());
			}			
			
			/****** END : Code to capture commission / tax from lulu **/
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/lulu/request-ekyc")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response requestEkyc(@Valid LuluRequestEkycDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluRequestEkycDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluRequestEkycDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.requestEkyc(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}


	@POST
	@Path("/lulu/lulu-reg-fail-notification")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response luluRegFailNotification(@Valid LuluLookupRequestDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluLookupRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluLookupRequestDTO> violation : violations) {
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
		
		Logger.log("luluRegFailNotification() requestDto.getUserId() : " + requestDto.getUserId(), callerFileName, logFileName, null, Logger.INFO, requestDto.getGroupId());


		if (null == responseDTO.getErrorCode()) {

			LuluIntegrationServices recv = new LuluIntegrationServices();
			responseDTO = recv.luluRegFailNotification(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}
	
	@POST
	@Path("/lulu/getLuluAPIDetails")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionReceipt(@Valid LuluEnquireTransactionReqDTO requestDto) throws Throwable {

		LuluResponseDTO responseDTO = new LuluResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LuluEnquireTransactionReqDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<LuluEnquireTransactionReqDTO> violation : violations) {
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

			LuluIntegrationServices recv = new LuluIntegrationServices();
			//responseDTO = recv.getTransactionReceipt(requestDto);
			responseDTO = recv.getLuluAPIDetails(requestDto);
			
			/****** START : Code to capture commission / tax from lulu **/
			try {			
				
				Logger.log("After calling enquireTransaction :responseDTO.getStatus() :"+responseDTO.getStatus(), callerFileName, logFileName, null, Logger.INFO, requestDto.getGroupId());
				
				if("S".equals(responseDTO.getStatus()))
				{
					
				}
			}
			catch(Exception e)
			{
				Logger.log("Error in capturing commission and tax", callerFileName, logFileName, e, Logger.CRITICAL, requestDto.getGroupId());
			}			
			
			/****** END : Code to capture commission / tax from lulu **/
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

}

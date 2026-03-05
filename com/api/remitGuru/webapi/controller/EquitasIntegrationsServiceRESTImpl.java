package com.api.remitGuru.webapi.controller;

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

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.EquitasSinglepayoutReqDTO;
import com.api.remitGuru.webapi.entity.EquitasIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.EquitasIntegrationService;

@Path("/")
public class EquitasIntegrationsServiceRESTImpl 
{
	@POST
	@Path("/equitas/fetch360")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response fetch360Data(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in fetch360Data Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing fetch360Data tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting fetch360Data tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.fetch360Data(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/generate-otp")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response generateOTP(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in generateOTP Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing generateOTP tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting generateOTP tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.generateOTP(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/validate-otp")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateOTP(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in validateOTP Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing validateOTP tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting validateOTP tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.validateOTP(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/HoldMarking")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response linmark(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in HoldMarking Server Side  Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing HoldMarking tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting HoldMarking tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.holdMarkingService(remitAPIReqDTO);
			
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/fetch-balance")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response fetchBalance(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in fetchBalance Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing fetchBalance tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting fetchBalance tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.fetchBalance(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/fetch-adhar")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response fetchAdhar(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in fetchAdhar Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing fetchAdhar tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting fetchAdhar tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.fetchAdhar(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/getExRates")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getExRates(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in getExRates Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing getExRates tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting getExRates tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.getExRatesService(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/equitas/singleTxnFetch")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response singleTxnFetch(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in singleTxnFetch Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing singleTxnFetch tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting singleTxnFetch tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.singleTxnFetch(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
		
	//Update UPI Hold Funds 
	
	@POST
	@Path("/equitas/updateHoldMarking")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response linLift(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in updateHoldMarking Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing updateHoldMarking tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting updateHoldMarking tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.updateHoldMarkingService(remitAPIReqDTO);
			
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	// Deal Utilise
	
	@POST
	@Path("/equitas/deal-utilise")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response dealUtilise(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in deal utilise Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing deal utilise tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2088 Error in inserting deal utilise tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.dealUtiliseService(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	// Deal cancel
	
	@POST
	@Path("/equitas/deal-cancel")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response dealCancel(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in dealCancel Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing dealCancel  tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting dealCancel tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("711 dealCancel remitAPIReqDTO : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			remitAPIResDTO = equitService.dealCancelService(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	@POST
	@Path("/equitas/deal-booking")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response tradeBook(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Deal booking  Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing Deal booking tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting dealBooking tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.dealBookService(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/singlepayout")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response singlepayout(@Valid EquitasSinglepayoutReqDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasSinglepayoutReqDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasSinglepayoutReqDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in singlepayout Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing singlepayout tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting singlepayout tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.singlepayout(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/send-sms")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response sendSms(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in sendSms Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing sendSms tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting sendSms tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.sendSms(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/new-customer-fetch360")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response newCustomerFetch360(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in newCustomerFetch360 Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing newCustomerFetch360 tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting newCustomerFetch360 tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.newCustomerFetch360(remitAPIReqDTO);
		}
		// **************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	
	@POST
	@Path("/equitas/customer-search")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response CustomerSearch(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2084 Error in CustomerSearch Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing CustomerSearch tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting customerSearch tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.customerSearchService(remitAPIReqDTO);
			
		}
		// **************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	//aml Payment Scree
	
	@POST
	@Path("/equitas/payment-screening")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response amlNewPaymentScreening(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in amlNewPaymentScreening Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing amlNewPaymentScreening tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting amlNewPaymentScreening tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.amlNewPaymentScreeningService(remitAPIReqDTO);
			
		}
		// **************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	//ALM Status
	
	@POST
	@Path("/equitas/status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response amlStatus(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in amlStatus Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing amlStatus tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting amlStatus tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.amlStatusService(remitAPIReqDTO);
			
		}
		// **************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	
	@POST
	@Path("/equitas/status-check")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response statusCheckDummy(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		//Dummy method to reduce error in servr.log  -- This method is not in use
		
		return Response.status(200).entity("I AM ALIVE").build();		
	}
	
	//ALM Closure
	
	@POST
	@Path("/equitas/closure")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response amlClosure(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in amlClosure Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing amlClosure tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting amlClosure tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.amlClosureService(remitAPIReqDTO);
			
		}
		// **************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	
	//FRM Monitor Reg
	
	@POST
	@Path("/equitas/frm_monitor_reg")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response frmMonitoringNftFableRemReg(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in frmMonitoringNftFableRemReg Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing frmMonitoringNftFableRemReg tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting frmMonitoringNftFableRemReg tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.frmMonitoringNftFableRemRegService(remitAPIReqDTO);
			
		}
		// *************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	
	//FRM Monitor Login
	
	@POST
	@Path("/equitas/frm_monitor_login")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response frmMonitoringNftFableLogin(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

			RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
			if (!violations.isEmpty()) {

				String errorMessage = "";
				for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2073");
				remitAPIResDTO.setErrorMessage(errorMessage);

				Logger.log("2088 Error in frmMonitoringNftFableLogin Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

				return null;// Response.status(200).entity(countryListRespDTO).build();
			}

			// ****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;

			try {
				insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("2085 Error in Processing frmMonitoringNftFableLogin tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}

			if (insertResult == -1) {
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2083");
				remitAPIResDTO.setErrorMessage("Logging request information Fail");
				Logger.log("2083 Error in inserting frmMonitoringNftFableLogin  tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
			} else {
				remitAPIReqDTO.setRemitRequestId("" + insertResult);
			} 
			// ****************** Store Data in Request Table ******************

			// ****************** Process Request ******************************

			if (null == remitAPIResDTO.getErrorCode()) {
				EquitasIntegrationService equitService = new EquitasIntegrationService();
				remitAPIResDTO = equitService.frmMonitoringNftFableLoginService(remitAPIReqDTO);
				
			}
			
			Logger.log("Channel ID IN Login Rest MONI ::" + remitAPIReqDTO.getChannelId(), "EquitasIntegrationsServiceRESTImpl.java", "ChannelCheck", null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			
			// *************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	
	//FRM Monitor BeneReg
	
	@POST
	@Path("/equitas/frm_monitor_BeneReg")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response frmMonitoringNftFableBeneReg(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in frmMonitoringNftFableBeneReg Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing frmMonitoringNftFableBeneReg tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting frmMonitoringNftFableBeneReg tranferRequest :: " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.frmMonitoringNftFableBeneRegService(remitAPIReqDTO);
			
		}
		// *************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	//FRM Preventive Reg
	
	@POST
	@Path("/equitas/frm_preventive_reg")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response frmPreventiveNftFableRemReg(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in frmPreventiveNftFableRemReg Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing frmPreventiveNftFableRemReg tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting frmPreventiveNftFableRemReg tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.frmPreventiveNftFableRemRegService(remitAPIReqDTO);
			
		}
		// *************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	//FRM Preventive Login
	
	@POST
	@Path("/equitas/frm_preventive_login")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response frmPreventiveNftFableLogin(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in frmPreventiveNftFableLogin Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing frmPreventiveNftFableLogin tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting frmPreventiveNftFableLogin  tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.frmPreventiveNftFableLoginService(remitAPIReqDTO);
			
		}
		// *************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	// FRM Preventive Bene Reg
	
	@POST
	@Path("/equitas/frm_preventive_BeneReg")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response frmPreventiveNftFableBeneReg(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in frmPreventiveNftFableBeneReg Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing frmPreventiveNftFableBeneReg tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting frmPreventiveNftFableBeneReg tranferRequest :: " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.frmPreventiveNftFableBeneRegService(remitAPIReqDTO);
			
		}
		// *************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	//FRM Monitor 
	
	@POST
	@Path("/equitas/frm_monitor_outrem")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response frmMonitoringNftFableOutRem(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable { 

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in frmMonitoringNftFableOutRem Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table *****************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing frmMonitoringNftFableOutRem tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting frmMonitoringNftFableOutRem tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.frmMonitoringNftFableOutRemService(remitAPIReqDTO);
			
		}
		// *************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	//FRM Preventive 
	
	@POST
	@Path("/equitas/frm_preventive_outrem")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response frmPreventiveNftFableOutRem(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable { 

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in frmPreventiveNftFableOutRem Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table *****************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing frmPreventiveNftFableOutRem tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting frmPreventiveNftFableOutRem tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.frmPreventiveNftFableOutRemService(remitAPIReqDTO);
			
		}
		// *************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	//LRS TCS
	
	@POST
	@Path("/equitas/lrs_tcs")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response lrsTcsStatus(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in lrsTcsStatus Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing lrsTcsStatus tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting lrsTcsStatus tranferRequest :: " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.lrsTcsService(remitAPIReqDTO);
			
		}
		// *************** Process Request *****************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/equitas/customer-Aacount-validation")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response customerAacountvalidation(@Valid EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EquitasIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EquitasIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2088 Error in customer-Aacount-validation Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2085 Error in Processing customer-Aacount-validation tranferRequest : " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting customer-Aacount-validation tranferRequest :: " + remitAPIReqDTO, "EquitasIntegrationsServiceRESTImpl.java", "EquitasIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		} 
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			remitAPIResDTO = equitService.customerAacountvalidation(remitAPIReqDTO);
			
		}
		// *************** Process Request *****************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
		
}

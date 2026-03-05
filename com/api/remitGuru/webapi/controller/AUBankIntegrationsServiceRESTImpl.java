package com.api.remitGuru.webapi.controller;

import java.util.Enumeration;
import java.util.Map;
import java.util.Set;
import javax.servlet.http.HttpServletRequest;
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
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.AUBankIntegrationGenerateOTPRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankIntegrationResponseDTO;
import com.api.remitGuru.webapi.entity.AUBankSSODetailsRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankSinglepayoutReqDTO;
import com.api.remitGuru.webapi.entity.RazorpayIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionDebitAdviceResDTO;
import com.api.remitGuru.webapi.entity.TransactionRefNoRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.AUBankIntegrationNTBRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.AUBankIntegrationService;
import com.api.remitGuru.webapi.entity.AUBankWebHookIntegrationDTO;
import com.api.remitGuru.webapi.entity.BranchLocatorRequestDTO;
import com.api.remitGuru.webapi.entity.MobileVerificationResponseDTO;



@Path("/")
public class AUBankIntegrationsServiceRESTImpl {
	
	@POST
	@Path("/auBank/HoldMarking")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response holdMarking(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in HoldMarking Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing HoldMarking tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting HoldMarking tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.holdMarking(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/getCustomer360Details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCustomer360Details(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		AUBankIntegrationResponseDTO remitAPIResDTO = new AUBankIntegrationResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in getCustomer360Details Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing getCustomer360Details tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting getCustomer360Details tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.getCustomer360Details(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/SearchCustomer")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response searchCustomer(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		AUBankIntegrationResponseDTO remitAPIResDTO = new AUBankIntegrationResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in searchCustomer Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing searchCustomer tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting searchCustomer tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.searchCustomer(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/auBank/au-login")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response login(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in auLogin Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing auLogin tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting auLogin tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.auLogin(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
		
	@POST
	@Path("/auBank/HoldInquiry")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response HoldInquiry(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in HoldMarking Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing HoldInquiry tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting HoldInquiry tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.HoldInquiry(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/HoldFundsRelease")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response HoldFundsRelease(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in HoldFundsRelease Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing HoldFundsRelease tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting HoldFundsRelease tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.HoldFundsRelease(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/auBank/push-notification")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response pushNotification(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in pushNotification Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing pushNotification tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting pushNotification tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.pushNotification(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/auBank/generateOTP")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response generateOTP(@Valid AUBankIntegrationGenerateOTPRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationGenerateOTPRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationGenerateOTPRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in generateOTP Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing generateOTP tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting generateOTP tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.generateOTP(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/validateOTP")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateOTP(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in validateOTP Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing validateOTP tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting validateOTP tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.validateOTP(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/resendOTP")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response resendOTP(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in resendOTP Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing resendOTP tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting resendOTP tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.resendOTP(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@GET
	@Path("/auBank/sso-request-data")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public RemitAPIResponseDTO getSSOReqData(@Context HttpServletRequest request) {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		if (request == null) {
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Details not found.");
			return remitAPIResDTO;
		}

		Map<String, String[]> parameters = request.getParameterMap();
		
		remitAPIResDTO.setStatus("S");
		remitAPIResDTO.setMessage(parameters.toString());
		
		Logger.log("request parameters : " + parameters, "AUBankIntegrationsServiceRESTImpl.java", "ssoRequestData", null, Logger.ERROR, "AU");
		
		return remitAPIResDTO;
	}
	
	@POST
	@Path("/auBank/sso-processing")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response ssoProcessing(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in ssoProcessing Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing resendOTP tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting ssoProcessing tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.ssoProcessing(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/get-sso-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response ssoDetails(@Valid AUBankSSODetailsRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankSSODetailsRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankSSODetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in ssoDetails Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing resendOTP tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting ssoDetails tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.ssoDetails(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/auBank/AMLock")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response amLock(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in amLock Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing amLock tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting amLock tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.amLock(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/auBank/commonTxnFetch")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response commonTxnFetch(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in commonTxnFetch Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing commonTxnFetch tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting commonTxnFetch tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.commonTxnFetch(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/singleTxnFetch")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response singleTxnFetch(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in singleTxnFetch Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing commonTxnFetch tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting singleTxnFetch tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.singleTxnFetch(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/singlepayout")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response singlepayout(@Valid AUBankSinglepayoutReqDTO remitAPIReqDTO) throws Throwable {
		
		AUBankIntegrationResponseDTO remitAPIResDTO = new AUBankIntegrationResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankSinglepayoutReqDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankSinglepayoutReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in singlepayout Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing commonTxnFetch tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting singlepayout tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.singlepayout(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/auBank/check-lrs-limit")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkLrsLimit(@Valid RemitAPIRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in checkLrsLimit Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing commonTxnFetch tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting checkLrsLimit tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.checkLrsLimit(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/transaction-debit-advice")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransactionDebitAdviceDtls(@Valid TransactionRefNoRequestDTO txnRefNoReqDto ) throws Throwable {
		
		TransactionDebitAdviceResDTO txnDataRespDTO = new TransactionDebitAdviceResDTO();
		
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
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.getTransactionDebitAdviceDtls(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/auBank/generate-aadhar-otp")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response generateAadharOtp(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto, @Context HttpServletRequest httpServletRequest) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing generateAadharOtp tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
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
			}

			if (ipAddress == null || ipAddress.isEmpty()) {
				ipAddress = httpServletRequest.getRemoteAddr();
			}

			txnRefNoReqDto.setClient_ip(ipAddress);
		}
		catch(Throwable t)
		{
			Logger.log("error in getting headers ", "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId().toUpperCase());		
		}		
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.generateAadharOtp(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/auBank/verify-aadhar-otp")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyAadharOtp(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto, @Context HttpServletRequest httpServletRequest) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation verifyAadharOtp remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing verifyAadharOtp tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting verifyAadharOtp tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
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
			}

			if (ipAddress == null || ipAddress.isEmpty()) {
				ipAddress = httpServletRequest.getRemoteAddr();
			}

			txnRefNoReqDto.setClient_ip(ipAddress);
		}
		catch(Throwable t)
		{
			Logger.log("error in getting headers ", "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId().toUpperCase());		
		}		
		
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.verifyAadharOtp(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/auBank/verify-Pan")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyPan(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation verifyPan remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing verifyPan tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting verifyPan tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.verifyPan(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/auBank/aadhar-insertToken")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response aadharInsertToken(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation aadharInsertToken remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing aadharInsertToken tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting aadharInsertToken tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.aadharInsertToken(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/auBank/get-value")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getValue(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation getValue remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing getValue tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting getValue tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.getValue(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/get-customer-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCustomerDetails(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation getCustomerDetails remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing getCustomerDetails tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting getCustomerDetails tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.getCustomerDetails(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/cif-creation")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createCif(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation createCif remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing createCif tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting createCif tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.createUserCif(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/auBank/fraudCheck-amlock")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkAmlock(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation checkAmlock remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing checkAmlock tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting checkAmlock tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.amlock(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/bank-account-verification")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response bankAccountVerification(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation bankAccountVerification remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing bankAccountVerification tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting bankAccountVerification tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.bankAccountVerification(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/check-ekyc-status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkEkycStatus(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		UserDataListResponseDTO txnDataRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation checkEkycStatus remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing checkEkycStatus tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting checkEkycStatus tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.checkEkycStatus(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/get-vkyc-summary")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getVkycSummary(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation getVkycSummary remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing getVkycSummary tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting getVkycSummary tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.getVkycSummary(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/razorPay/create-orders")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response razorPayOrders(@Valid RazorpayIntegrationRequestDTO apiRequestDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RazorpayIntegrationRequestDTO>> violations = validator.validate(apiRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RazorpayIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation razorPayOrders remitAPIReqDto : " + apiRequestDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, apiRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(apiRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing razorPayOrders tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, apiRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting razorPayOrders tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, apiRequestDto.getGroupId());
		}
		else
		{
			apiRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.razorPayOrders(apiRequestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}


	@POST
	@Path("/razorPay/get-orders")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response razorPayGetOrders(@Valid RazorpayIntegrationRequestDTO apiRequestDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RazorpayIntegrationRequestDTO>> violations = validator.validate(apiRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RazorpayIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation razorPayGetOrders remitAPIReqDto : " + apiRequestDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, apiRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(apiRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing razorPayGetOrders tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, apiRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting razorPayGetOrders tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, apiRequestDto.getGroupId());
		}
		else
		{
			apiRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.razorPayGetOrders(apiRequestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/razorPay/refund")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response razorPayRefund(@Valid RazorpayIntegrationRequestDTO apiRequestDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RazorpayIntegrationRequestDTO>> violations = validator.validate(apiRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RazorpayIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation razorPayRefund remitAPIReqDto : " + apiRequestDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, apiRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(apiRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing razorPayRefund tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, apiRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting razorPayRefund tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, apiRequestDto.getGroupId());
		}
		else
		{
			apiRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.razorPayRefund(apiRequestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	
	
	@POST
	@Path("/razorPay/refundId")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response fetchRazorPayRefund(@Valid RazorpayIntegrationRequestDTO apiRequestDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RazorpayIntegrationRequestDTO>> violations = validator.validate(apiRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RazorpayIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation fetchRazorPayRefund remitAPIReqDto : " + apiRequestDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, apiRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(apiRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing insertTransferRequestData tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, apiRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting fetchRazorPayRefund tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, apiRequestDto.getGroupId());
		}
		else
		{
			apiRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.fetchRazorPayRefundId(apiRequestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	
	
	@POST
	@Path("/razorPay/generate-payment_links")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response razorPayGeneratepaymentLinks(@Valid RazorpayIntegrationRequestDTO apiRequestDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RazorpayIntegrationRequestDTO>> violations = validator.validate(apiRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RazorpayIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation razorPayGeneratepaymentLinks remitAPIReqDto : " + apiRequestDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, apiRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(apiRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing razorPayGeneratepaymentLinks tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, apiRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting razorPayGeneratepaymentLinks tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, apiRequestDto.getGroupId());
		}
		else
		{
			apiRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.razorPayGeneratepaymentLinks(apiRequestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/auBank/ntb-customer-tracker")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkCustomerStatus(@Valid AUBankIntegrationNTBRequestDTO apiRequestDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(apiRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation checkCustomerStatus remitAPIReqDto : " + apiRequestDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, apiRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(apiRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing checkCustomerStatus tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, apiRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting checkCustomerStatus tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, apiRequestDto.getGroupId());
		}
		else
		{
			apiRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.checkCustomerStatus(apiRequestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/create-vkyc")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createVkyc(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation createVkyc remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing createVkyc tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting createVkyc tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.createVkyc(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/update-vkyc-status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateVkycStatus(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation updateVkycStatus remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing updateVkycStatus tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting updateVkycStatus tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.updateVkycStatus(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/search-ifsc-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response searchIfscDetails(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		UserDataListResponseDTO txnDataRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation searchIfscDetails remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing searchIfscDetails tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting searchIfscDetails tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.searchIfscDetails(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/update-ntb-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateNtbDetails(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation updateNtbDetails remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing updateNtbDetails tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting updateNtbDetails tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.updateNtbDetails(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/update-razorpay-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateRazorPayDetails(@Valid RazorpayIntegrationRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RazorpayIntegrationRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RazorpayIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation updateRazorPayDetails remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing updateRazorPayDetails tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting updateRazorPayDetails tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.updateRazorPayDetails(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/cbs-kyc-status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response cbsKYCStatus(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		UserDataListResponseDTO txnDataRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation cbsKYCStatus remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing cbsKYCStatus tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting cbsKYCStatus tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.cbsKYCStatus(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}

	@POST
	@Path("/auBank/check-is-data-available")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkExistingData(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation checkExistingData remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing checkExistingData tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting checkExistingData tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.checkExistingData(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/email-authentication")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkValidEmail(@Valid AUBankIntegrationRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation checkValidEmail remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing checkValidEmail tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting checkValidEmail tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.checkValidEmail(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
		
	@POST
	@Path("/auBank/update-ntb-data")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateNtbData(@Valid AUBankIntegrationNTBRequestDTO txnRefNoReqDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationNTBRequestDTO>> violations = validator.validate(txnRefNoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationNTBRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation updateNtbData remitAPIReqDto : " + txnRefNoReqDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing updateNtbData tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting updateNtbData tranferRequest : " + txnRefNoReqDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, txnRefNoReqDto.getGroupId());
		}
		else
		{
			txnRefNoReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.updateNtbData(txnRefNoReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	
	@POST
	@Path("/auBank/i-fund-transfer")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response fundTransfer(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in fundTransfer Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing fundTransfer tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting fundTransfer tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.ifundTransfer(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/auBank/ne-fund-transfer")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response neFundTransfer(@Valid AUBankSinglepayoutReqDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankSinglepayoutReqDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankSinglepayoutReqDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in fundTransferOther Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing neFundTransfer tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting neFundTransfer tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.neFundTransfer(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/webhook/razorPayPaymentId")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response razorPayPaymentId(@Valid RazorpayIntegrationRequestDTO apiRequestDto) throws Throwable {
		
		RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RazorpayIntegrationRequestDTO>> violations = validator.validate(apiRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RazorpayIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2073");
			txnDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation razorPayRefund remitAPIReqDto : " + apiRequestDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, apiRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(apiRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing razorPayRefund tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, apiRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnDataRespDTO.setStatus("F");
			txnDataRespDTO.setErrorCode("2083");
			txnDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting razorPayRefund tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, apiRequestDto.getGroupId());
		}
		else
		{
			apiRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == txnDataRespDTO.getErrorCode())
		{
			AUBankIntegrationService txn = new AUBankIntegrationService();
			txnDataRespDTO = txn.razorPayPaymentId(apiRequestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(txnDataRespDTO).build();	
	}
	

	
	@POST
	@Path("/auBank/webhook/razorPay")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response webookApiIntegration(@Valid AUBankWebHookIntegrationDTO apiRequestDto) throws Throwable {
			
			RemitAPIResponseDTO txnDataRespDTO = new RemitAPIResponseDTO();
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<AUBankWebHookIntegrationDTO>> violations = validator.validate(apiRequestDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<AUBankWebHookIntegrationDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				txnDataRespDTO.setStatus("F");
				txnDataRespDTO.setErrorCode("2073");
				txnDataRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation razorPayRefund remitAPIReqDto : " + apiRequestDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, apiRequestDto.getGroupId());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}				
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			

			try
			{
				insertResult = apiAuditManager.insertTransferRequestData(apiRequestDto);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing razorPayRefund tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, apiRequestDto.getGroupId());		
			}

			if(insertResult == -1)
			{
				txnDataRespDTO.setStatus("F");
				txnDataRespDTO.setErrorCode("2083");
				txnDataRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting razorPayRefund tranferRequest : " + apiRequestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, apiRequestDto.getGroupId());
			}
			else
			{
				apiRequestDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
					
			if(null == txnDataRespDTO.getErrorCode())
			{
				AUBankIntegrationService txn = new AUBankIntegrationService();
				txnDataRespDTO = txn.webHookTest(apiRequestDto);	
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(txnDataRespDTO).build();	
		}

	@POST
	@Path("/auBank/generate-token")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSwiftGenerateToken(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in auLogin Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing auLogin tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting auLogin tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.getSwiftGenerateToken(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	
	@POST
	@Path("/auBank/refresh-token")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSwiftRefreshToken(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in auLogin Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing auLogin tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting auLogin tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.getSwiftRefreshToken(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/auBank/swift-gpi-status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response swiftGPIStatus(@Valid AUBankIntegrationRequestDTO requestDto) throws Throwable {
	    
	    RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();
	    
	    // Validation using Bean Validator
	    ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
	    Validator validator = factory.getValidator();
	    Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(requestDto);
	    
	    if (!violations.isEmpty()) {
	        String errorMessage = "";
	        for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
	            errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
	        }
	        
	        responseDTO.setStatus("F");
	        responseDTO.setErrorCode("2073");
	        responseDTO.setErrorMessage(errorMessage);
	        
	        Logger.log("2073 Error in Server Side Validation swiftGPIStatus requestDto : " + requestDto + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
	        
	        return Response.status(200).entity(responseDTO).build();
	    }
	    
	    // ****************** Store Data in Request Table ******************
	    APIAuditManager apiAuditManager = new APIAuditManager();
	    int insertResult = -1;
	    
	    try {
	        insertResult = apiAuditManager.insertTransferRequestData(requestDto);
	    } catch (Throwable t) {
	        insertResult = -1;
	        Logger.log("2081 Error in Processing swiftGPIStatus tranferRequest : " + requestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, requestDto.getGroupId());
	    }
	    
	    if (insertResult == -1) {
	        responseDTO.setStatus("F");
	        responseDTO.setErrorCode("2083");
	        responseDTO.setErrorMessage("Logging request information Fail");
	        Logger.log("2083 Error in inserting swiftGPIStatus tranferRequest : " + requestDto, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, requestDto.getGroupId());
	    } else {
	        requestDto.setRemitRequestId("" + insertResult);
	    }
	    // ****************** Store Data in Request Table ******************
	    
	    // ****************** Process Request ******************************
	    if (null == responseDTO.getErrorCode()) {
	        AUBankIntegrationService txn = new AUBankIntegrationService();
	        responseDTO = txn.getSwiftPaymentStatus(requestDto);
	    }
	    // ****************** Process Request ******************************
	    
	    return Response.status(200).entity(responseDTO).build();
	}
	
	@POST
    @Path("/auBank/branch-locator")
    @PermitAll
    @RemitAPIAudit
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBranchLocator(@Valid BranchLocatorRequestDTO requestDto) throws Throwable {
        
        RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();
        
        // Validation using Bean Validator
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<BranchLocatorRequestDTO>> violations = validator.validate(requestDto);
        
        if (!violations.isEmpty()) {
            String errorMessage = "";
            for (ConstraintViolation<BranchLocatorRequestDTO> violation : violations) {
                errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
            }
            
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2073");
            responseDTO.setErrorMessage(errorMessage);
            
            Logger.log("2073 Error in Server Side Validation getBranchLocator requestDto : " + requestDto + "\nerrorMessage : " + errorMessage, "AUBankBranchLocatorServiceRESTImpl.java", "getBranchLocator", null, Logger.CRITICAL, requestDto.getGroupId());
            
            return Response.status(200).entity(responseDTO).build();
        }
        
        // ****************** Store Data in Request Table ******************
        APIAuditManager apiAuditManager = new APIAuditManager();
        int insertResult = -1;
        
        try {
            insertResult = apiAuditManager.insertTransferRequestData(requestDto);
        } catch (Throwable t) {
            insertResult = -1;
            Logger.log("2081 Error in Processing getBranchLocator tranferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "getBranchLocator", t, Logger.CRITICAL, requestDto.getGroupId());
        }
        
        if (insertResult == -1) {
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2083");
            responseDTO.setErrorMessage("Logging request information Fail");
            Logger.log("2083 Error in inserting getBranchLocator tranferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "getBranchLocator", null, Logger.ERROR, requestDto.getGroupId());
        } else {
            requestDto.setRemitRequestId("" + insertResult);
        }
        // ****************** Store Data in Request Table ******************
        
        // ****************** Process Request ******************************
        if (null == responseDTO.getErrorCode()) {
            AUBankIntegrationService txn = new AUBankIntegrationService();
            responseDTO = txn.getNearestBranches(requestDto);
        }
        // ****************** Process Request ******************************
        
        return Response.status(200).entity(responseDTO).build();
    }
	
	@POST
	@Path("/auBank/transactionHistory")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transactionHistory(@Valid AUBankIntegrationRequestDTO requestDto) {
      RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();
        
        // Validation using Bean Validator
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(requestDto);
        
        if (!violations.isEmpty()) {
            String errorMessage = "";
            for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
                errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
            }
            
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2073");
            responseDTO.setErrorMessage(errorMessage);
            
            Logger.log("2073 Error in Server Side Validation transactionHistory requestDto : " + requestDto + "\nerrorMessage : " + errorMessage, "AUBankBranchLocatorServiceRESTImpl.java", "transactionHistory", null, Logger.CRITICAL, requestDto.getGroupId());
            
            return Response.status(200).entity(responseDTO).build();
        }
        
        // ****************** Store Data in Request Table ******************
        APIAuditManager apiAuditManager = new APIAuditManager();
        int insertResult = -1;
        
        try {
            insertResult = apiAuditManager.insertTransferRequestData(requestDto);
        } catch (Throwable t) {
            insertResult = -1;
            Logger.log("2081 Error in Processing transactionHistory tranferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "transactionHistory", t, Logger.CRITICAL, requestDto.getGroupId());
        }
        
        if (insertResult == -1) {
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2083");
            responseDTO.setErrorMessage("Logging request information Fail");
            Logger.log("2083 Error in inserting transactionHistory tranferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "transactionHistory", null, Logger.ERROR, requestDto.getGroupId());
        } else {
            requestDto.setRemitRequestId("" + insertResult);
        }
        if (null == responseDTO.getErrorCode()) {
        	AUBankIntegrationService txn = new AUBankIntegrationService();
	         try {
				responseDTO = txn.transactionHistory(requestDto);
			} catch (Throwable e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }
        return Response.status(200).entity(responseDTO).build();
    }
	
	@POST
	@Path("/auBank/utrDetailedInquiry")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUtrDetailedInquiry(@Valid AUBankIntegrationRequestDTO requestDto) throws Throwable {
	    RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();

	    // Validation using Bean Validator
	    ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
	    Validator validator = factory.getValidator();
	    Set < ConstraintViolation < AUBankIntegrationRequestDTO >> violations = validator.validate(requestDto);

	    if (!violations.isEmpty()) {
	        String errorMessage = "";
	        for (ConstraintViolation < AUBankIntegrationRequestDTO > violation: violations) {
	            errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
	        }

	        responseDTO.setStatus("F");
	        responseDTO.setErrorCode("2073");
	        responseDTO.setErrorMessage(errorMessage);

	        Logger.log("2073 Error in Server Side Validation getUtrDetailedInquiry requestDto : " + requestDto + "\nerrorMessage : " + errorMessage, "AUBankBranchLocatorServiceRESTImpl.java", "getUtrDetailedInquiry", null, Logger.CRITICAL, requestDto.getGroupId());

	        return Response.status(200).entity(responseDTO).build();
	    }

	    // ****************** Store Data in Request Table ******************
	    APIAuditManager apiAuditManager = new APIAuditManager();
	    int insertResult = -1;

	    try {
	        insertResult = apiAuditManager.insertTransferRequestData(requestDto);
	    } catch (Throwable t) {
	        insertResult = -1;
	        Logger.log("2081 Error in Processing getUtrDetailedInquiry tranferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "getUtrDetailedInquiry", t, Logger.CRITICAL, requestDto.getGroupId());
	    }

	    if (insertResult == -1) {
	        responseDTO.setStatus("F");
	        responseDTO.setErrorCode("2083");
	        responseDTO.setErrorMessage("Logging request information Fail");
	        Logger.log("2083 Error in inserting getUtrDetailedInquiry tranferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "getUtrDetailedInquiry", null, Logger.ERROR, requestDto.getGroupId());
	    } else {
	        requestDto.setRemitRequestId("" + insertResult);
	    }
	    if (null == responseDTO.getErrorCode()) {
	        AUBankIntegrationService intgs = new AUBankIntegrationService();
	        try {
	            responseDTO = intgs.utrDetailedInquiry(requestDto);
	        } catch (Throwable e) {
	            // TODO Auto-generated catch block
	            e.printStackTrace();
	        }
	    }
	    return Response.status(200).entity(responseDTO).build();
	}
		
	@POST
	@Path("/auBank/sso-token-validation")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSSOToken(@Valid AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in auLogin Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing auLogin tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting auLogin tranferRequest : " + remitAPIReqDTO, "AUBankIntegrationsServiceRESTImpl.java", "AUBankIntegrationsServiceRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			AUBankIntegrationService auBankService = new AUBankIntegrationService();
			remitAPIResDTO = auBankService.getSSOToken(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	@POST
	@Path("/auBank/pennyDrop")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response pennyDrop(@Valid AUBankIntegrationRequestDTO requestDto) throws Throwable {
	    RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();

	    ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
	    Validator validator = factory.getValidator();
	    Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(requestDto);

	    if (!violations.isEmpty()) {
	        String errorMessage = "";
	        for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
	            errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
	        }

	        responseDTO.setStatus("F");
	        responseDTO.setErrorCode("2073");
	        responseDTO.setErrorMessage(errorMessage);

	        Logger.log("2073 Error in Server Side Validation pennyDrop requestDto : " + requestDto + "errorMessage : " + errorMessage, "AUBankBranchLocatorServiceRESTImpl.java", "pennyDrop", null, Logger.CRITICAL, requestDto.getGroupId());

	        return Response.status(200).entity(responseDTO).build();
	    }

	    // ****************** Store Data in Request Table ******************
	    APIAuditManager apiAuditManager = new APIAuditManager();
	    int insertResult = -1;

	    try {
	        insertResult = apiAuditManager.insertTransferRequestData(requestDto);
	    } catch (Throwable t) {
	        insertResult = -1;
	        Logger.log("2081 Error in Processing pennyDrop tranferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "pennyDrop", t, Logger.CRITICAL, requestDto.getGroupId());
	    }

	    if (insertResult == -1) {
	        responseDTO.setStatus("F");
	        responseDTO.setErrorCode("2083");
	        responseDTO.setErrorMessage("Logging request information Fail");
	        Logger.log("2083 Error in inserting pennyDrop tranferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "pennyDrop", null, Logger.ERROR, requestDto.getGroupId());
	    } else {
	        requestDto.setRemitRequestId("" + insertResult);
	    }
	    
	    if (null == responseDTO.getErrorCode()) {
	        AUBankIntegrationService intgs = new AUBankIntegrationService();
	        try {
	            responseDTO = intgs.pennyDrop(requestDto);
	        } catch (Throwable e) {
	            e.printStackTrace();
	        }
	    }
	    return Response.status(200).entity(responseDTO).build();
	}

    @POST
    @Path("/auBank/sendVerificationLink")
    @PermitAll
    @RemitAPIAudit
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response sendVerificationLink(@Valid AUBankIntegrationRequestDTO requestDto) {
        MobileVerificationResponseDTO responseDTO = new MobileVerificationResponseDTO();
        
        // Validation using Bean Validator
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(requestDto);
        
        if (!violations.isEmpty()) {
            String errorMessage = "";
            for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
                errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
            }
            
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2073");
            responseDTO.setMessage(errorMessage);
            
            Logger.log("2073 Error in Server Side Validation sendVerificationLink requestDto : " + requestDto + "\nerrorMessage : " + errorMessage, "AUBankBranchLocatorServiceRESTImpl.java", "sendVerificationLink", null, Logger.CRITICAL, requestDto.getGroupId());
            
            return Response.status(200).entity(responseDTO).build();
        }
        
        // Set default groupId if not provided
        if (null == requestDto.getGroupId() || "".equals(requestDto.getGroupId())) {
            requestDto.setGroupId("AU");
        }
        
        // Set default userId if not provided
        if (null == requestDto.getUserId() || "".equals(requestDto.getUserId())) {
            requestDto.setUserId("0");
        }
        
        // ****************** Store Data in Request Table ******************
        APIAuditManager apiAuditManager = new APIAuditManager();
        int insertResult = -1;
        
        try {
            insertResult = apiAuditManager.insertTransferRequestData(requestDto);
        } 
        catch (Throwable t) {
            insertResult = -1;
            Logger.log("2081 Error in Processing sendVerificationLink transferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "sendVerificationLink", t, Logger.CRITICAL, requestDto.getGroupId());
        }
        
        if (insertResult == -1) {
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2083");
            responseDTO.setMessage("Logging request information failed");
            Logger.log("2083 Error in inserting sendVerificationLink transferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "sendVerificationLink", null, Logger.ERROR, requestDto.getGroupId());
        } 
        else {
            requestDto.setRemitRequestId("" + insertResult);
        }
        
        if (null == responseDTO.getErrorCode()) {
            AUBankIntegrationService service = new AUBankIntegrationService();
            try {
                responseDTO = service.sendVerificationLink(requestDto);
            } 
            catch (Throwable e) {
                Logger.log("Error in sendVerificationLink service call", "AUBankBranchLocatorServiceRESTImpl.java", "sendVerificationLink", e, Logger.CRITICAL, requestDto.getGroupId());
                responseDTO.setStatus("F");
                responseDTO.setErrorCode("4000");
                responseDTO.setMessage("Internal server error");
            }
        }
        
        return Response.status(200).entity(responseDTO).build();
    }
    
    @POST
    @Path("/auBank/verifyMobileCode")
    @PermitAll
    @RemitAPIAudit
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)  // Changed to JSON
    public Response verifyMobileCode(@Valid AUBankIntegrationRequestDTO requestDto) {
        
        MobileVerificationResponseDTO responseDTO = new MobileVerificationResponseDTO();
        
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(requestDto);
        if (!violations.isEmpty()) {
            String errorMessage = "";
            for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
                errorMessage = errorMessage + violation.getPropertyPath() + " "
                        + violation.getMessage() + "~" + violation.getInvalidValue();
            }
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2073");
            responseDTO.setMessage(errorMessage);
            Logger.log("2073 Error in Server Side Validation verifyMobileCode requestDto : " + requestDto+ "\\nerrorMessage : " + errorMessage,"AUBankBranchLocatorServiceRESTImpl.java", "verifyMobileCode",null, Logger.CRITICAL, requestDto.getGroupId());
            return Response.status(200).entity(responseDTO).build();
        }
        
        if (null == requestDto.getGroupId() || "".equals(requestDto.getGroupId())) {
            requestDto.setGroupId("AU");
        }
        if (null == requestDto.getUserId() || "".equals(requestDto.getUserId())) {
            requestDto.setUserId("0");
        }
        // ****************** Store Data in Request Table ******************
        APIAuditManager apiAuditManager = new APIAuditManager();
        int insertResult = -1;
        
        try {
            insertResult = apiAuditManager.insertTransferRequestData(requestDto);
        } catch (Throwable t) {
            insertResult = -1;
            Logger.log("2081 Error in Processing verifyMobileCode transferRequest : " + requestDto,"AUBankBranchLocatorServiceRESTImpl.java", "verifyMobileCode",t, Logger.CRITICAL, requestDto.getGroupId());
        }
        
        if (insertResult == -1) {
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2083");
            responseDTO.setMessage("Logging request information failed");
            Logger.log("2083 Error in inserting verifyMobileCode transferRequest : " + requestDto,"AUBankBranchLocatorServiceRESTImpl.java", "verifyMobileCode",null, Logger.ERROR, requestDto.getGroupId());
        } else {
            requestDto.setRemitRequestId("" + insertResult);
        }
        
        if (null == responseDTO.getErrorCode()) {
        AUBankIntegrationService service = new AUBankIntegrationService();
        try {
                responseDTO = service.verifyMobileCode(requestDto);
        } catch (Throwable e) {
                Logger.log("Error in verifyMobileCode service call","AUBankBranchLocatorServiceRESTImpl.java", "verifyMobileCode", e, Logger.CRITICAL, requestDto.getGroupId());
                responseDTO.setStatus("F");
                responseDTO.setErrorCode("4000");
            responseDTO.setMessage("Internal server error");
            }
        }
        
        // Return JSON response
        return Response.status(200).entity(responseDTO).build();
    }
    
    @POST
    @Path("/auBank/checkVerificationStatus")
    @PermitAll
    @RemitAPIAudit
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response checkVerificationStatus(@Valid AUBankIntegrationRequestDTO requestDto) {
        MobileVerificationResponseDTO responseDTO = new MobileVerificationResponseDTO();
        
        // Validation using Bean Validator
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<AUBankIntegrationRequestDTO>> violations = validator.validate(requestDto);
        
        if (!violations.isEmpty()) {
            String errorMessage = "";
            for (ConstraintViolation<AUBankIntegrationRequestDTO> violation : violations) {
                errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
            }
            
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2073");
            responseDTO.setMessage(errorMessage);
            
            Logger.log("2073 Error in Server Side Validation checkVerificationStatus requestDto : " + requestDto + "\nerrorMessage : " + errorMessage, "AUBankBranchLocatorServiceRESTImpl.java", "checkVerificationStatus", null, Logger.CRITICAL, requestDto.getGroupId());
            
            return Response.status(200).entity(responseDTO).build();
        }
        
        // Set default groupId if not provided
        if (null == requestDto.getGroupId() || "".equals(requestDto.getGroupId())) {
            requestDto.setGroupId("AU");
        }
        
        // Set default userId if not provided
        if (null == requestDto.getUserId() || "".equals(requestDto.getUserId())) {
            requestDto.setUserId("0");
        }
        
        // ****************** Store Data in Request Table ******************
        APIAuditManager apiAuditManager = new APIAuditManager();
        int insertResult = -1;
        
        try {
            insertResult = apiAuditManager.insertTransferRequestData(requestDto);
        } catch (Throwable t) {
            insertResult = -1;
            Logger.log("2081 Error in Processing checkVerificationStatus transferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "checkVerificationStatus", t, Logger.CRITICAL, requestDto.getGroupId());
        }
        
        if (insertResult == -1) {
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("2083");
            responseDTO.setMessage("Logging request information failed");
            Logger.log("2083 Error in inserting checkVerificationStatus transferRequest : " + requestDto, "AUBankBranchLocatorServiceRESTImpl.java", "checkVerificationStatus", null, Logger.ERROR, requestDto.getGroupId());
        } else {
            requestDto.setRemitRequestId("" + insertResult);
        }
        
        if (null == responseDTO.getErrorCode()) {
            AUBankIntegrationService service = new AUBankIntegrationService();
            try {
                responseDTO = service.checkVerificationStatus(requestDto);
            } 
            catch (Throwable e) {
                Logger.log("Error in checkVerificationStatus service call", "AUBankBranchLocatorServiceRESTImpl.java", "checkVerificationStatus", e, Logger.CRITICAL, requestDto.getGroupId());
                responseDTO.setStatus("F");
                responseDTO.setErrorCode("4000");
                responseDTO.setMessage("Internal server error");
            }
        }
        
        return Response.status(200).entity(responseDTO).build();
    }


}

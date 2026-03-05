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
import com.api.remitGuru.webapi.entity.CrossPayIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.CrossPayIntegrationResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.CrossPayIntegrationService;

@Path("/")
public class CrossPayIntegrationServicesRESTImpl {
	@POST
	@Path("/crossPay/rate-exchange")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRateExhange(@Valid CrossPayIntegrationRequestDTO remitApiReqDto) throws Throwable {

		CrossPayIntegrationResponseDTO remitApiRespDTO = new CrossPayIntegrationResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CrossPayIntegrationRequestDTO>> violations = validator.validate(remitApiReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<CrossPayIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation getRateExhange remitAPIReqDto : " + remitApiReqDto + "\nerrorMessage : " + errorMessage, "CrossPayIntegrationServicesRESTImpl.java", "CrossPayIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitApiReqDto.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitApiReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing getRateExhange : " + remitApiReqDto, "CrossPayIntegrationServicesRESTImpl.jsp", "CrossPayIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitApiReqDto.getGroupId());
		}

		if (insertResult == -1) {
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting getRateExhange tranferRequest : " + remitApiReqDto, "CrossPayIntegrationServicesRESTImpl.jsp", "CrossPayIntegrationServicesRESTImpl", null, Logger.ERROR, remitApiReqDto.getGroupId());
		} else {
			remitApiReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitApiRespDTO.getErrorCode()) {
			CrossPayIntegrationService crossPayObj = new CrossPayIntegrationService();
			remitApiRespDTO = crossPayObj.getRateExhange(remitApiReqDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	@POST
	@Path("/crossPay/create-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createTransaction(@Valid CrossPayIntegrationRequestDTO remitApiReqDto) throws Throwable {

		RemitAPIResponseDTO remitApiRespDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CrossPayIntegrationRequestDTO>> violations = validator.validate(remitApiReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<CrossPayIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation createTransaction remitAPIReqDto : " + remitApiReqDto + "\nerrorMessage : " + errorMessage, "CrossPayIntegrationServicesRESTImpl.java", "CrossPayIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitApiReqDto.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitApiReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing createTransaction : " + remitApiReqDto, "CrossPayIntegrationServicesRESTImpl.jsp", "CrossPayIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitApiReqDto.getGroupId());
		}

		if (insertResult == -1) {
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting createTransaction tranferRequest : " + remitApiReqDto, "CrossPayIntegrationServicesRESTImpl.jsp", "CrossPayIntegrationServicesRESTImpl", null, Logger.ERROR, remitApiReqDto.getGroupId());
		} else {
			remitApiReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitApiRespDTO.getErrorCode()) {
			CrossPayIntegrationService crossPayObj = new CrossPayIntegrationService();
			remitApiRespDTO = crossPayObj.createTransaction(remitApiReqDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	@POST
	@Path("/crossPay/transaction-enquiry")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transactionEnquiry(@Valid CrossPayIntegrationRequestDTO remitApiReqDto) throws Throwable {

		RemitAPIResponseDTO remitApiRespDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CrossPayIntegrationRequestDTO>> violations = validator.validate(remitApiReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<CrossPayIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation transactionEnquiry remitAPIReqDto : " + remitApiReqDto + "\nerrorMessage : " + errorMessage, "CrossPayIntegrationServicesRESTImpl.java", "CrossPayIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitApiReqDto.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitApiReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing createTransaction : " + remitApiReqDto, "CrossPayIntegrationServicesRESTImpl.jsp", "CrossPayIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitApiReqDto.getGroupId());
		}

		if (insertResult == -1) {
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting transactionEnquiry tranferRequest : " + remitApiReqDto, "CrossPayIntegrationServicesRESTImpl.jsp", "CrossPayIntegrationServicesRESTImpl", null, Logger.ERROR, remitApiReqDto.getGroupId());
		} else {
			remitApiReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitApiRespDTO.getErrorCode()) {
			CrossPayIntegrationService crossPayObj = new CrossPayIntegrationService();
			remitApiRespDTO = crossPayObj.transactionEnquiry(remitApiReqDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitApiRespDTO).build();
	}

	@POST
	@Path("/crossPay/transaction-authorized")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transactionAuthorized(@Valid CrossPayIntegrationRequestDTO remitApiReqDto) throws Throwable {

		RemitAPIResponseDTO remitApiRespDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CrossPayIntegrationRequestDTO>> violations = validator.validate(remitApiReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<CrossPayIntegrationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation transactionAuthorized remitAPIReqDto : " + remitApiReqDto + "\nerrorMessage : " + errorMessage, "CrossPayIntegrationServicesRESTImpl.java", "CrossPayIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitApiReqDto.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitApiReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing transactionAuthorized : " + remitApiReqDto, "CrossPayIntegrationServicesRESTImpl.jsp", "CrossPayIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitApiReqDto.getGroupId());
		}

		if (insertResult == -1) {
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting transactionAuthorized tranferRequest : " + remitApiReqDto, "CrossPayIntegrationServicesRESTImpl.jsp", "CrossPayIntegrationServicesRESTImpl", null, Logger.ERROR, remitApiReqDto.getGroupId());
		} else {
			remitApiReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitApiRespDTO.getErrorCode()) {
			CrossPayIntegrationService crossPayObj = new CrossPayIntegrationService();
			remitApiRespDTO = crossPayObj.transactionAuthorized(remitApiReqDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitApiRespDTO).build();
	}
}

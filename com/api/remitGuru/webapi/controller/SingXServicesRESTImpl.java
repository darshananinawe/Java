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
import com.api.remitGuru.webapi.entity.CustomerSingXResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.SingXAddSenderApiRequestDTO;
import com.api.remitGuru.webapi.entity.SingxApiRequestDTO;
import com.api.remitGuru.webapi.entity.SingxApiResponseDTO;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.SingXService;

@Path("/")
public class SingXServicesRESTImpl 
{
	@POST
	@Path("/singX/checkExistingCustomer")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkExistingCustomer(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {

		SingxApiResponseDTO remitAPIResDTO = new SingxApiResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in checkExistingCustomer Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing checkExistingCustomer tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting checkExistingCustomer tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.checkExistingCustomer(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/singX/exchangeRate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getExchangeRate(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {

		SingxApiResponseDTO remitAPIResDTO = new SingxApiResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in getExchangeRate Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in getExchangeRate Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in getExchangeRate inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.getExchangeRate(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/singX/add-receiver")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addReceiver(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in addReceiver Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in addReceiver Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in addReceiver inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.addReceiver(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/singX/createTransaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createTransaction(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in createTransaction Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in createTransaction Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in createTransaction inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.createTransaction(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/singX/transaction-history")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transactionHistory(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in transactionHistory Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in transactionHistory Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in transactionHistory inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.transactionHistory(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/singX/customerdetails")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCustomerdetails(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		CustomerSingXResponseDTO remitAPIResDTO = new CustomerSingXResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in customerdetails Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in transactionHistory Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in customerdetails inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.getCustomerdetails(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/singX/cancel-transaction")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response cancelTransaction(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in cancel-transaction Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in cancel-transaction Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in cancel-transaction inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.cancelTransaction(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/singX/authenticate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAuthenticate(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in authenticate Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in authenticate Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in authenticate inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.getAuthenticate(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/singX/register")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addSender(@Valid SingXAddSenderApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingXAddSenderApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingXAddSenderApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in register Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in authenticate Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in authenticate inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.addSender(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/singX/update-singx-data")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateSingxData(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in updateSingxData Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in updateSingxData Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in updateSingxData inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.updateSingxData(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}	

	@POST
	@Path("/singX/singx-generate-otp")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response generateOtp(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in generateOtp Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in generateOtp Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in generateOtp inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.generateOtp(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}	

	@POST
	@Path("/singX/singx-verify-otp")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyOtp(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in verifyOtp Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in verifyOtp Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in verifyOtp inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.verifyOtp(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/singX/sync-user-singx-data")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response syncSingxUaerData(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in syncSingxUaerData Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in syncSingxUaerData Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in syncSingxUaerData inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.syncSingxUaerData(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/singX/customer-status")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCustomerStatus(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in customer-status Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in customer-status Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in customer-status inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.getCustomerStatus(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/singX/download-pdf")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response downloadPdf(@Valid SingxApiRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SingxApiRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SingxApiRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in downloadPdf Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in downloadPdf Processing tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in downloadPdf inserting tranferRequest : " + remitAPIReqDTO, "SingXServicesRESTImpl.java", "SingXServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			SingXService singXService = new SingXService();
			remitAPIResDTO = singXService.downloadPdf(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}
}

package com.api.remitGuru.webapi.controller;

import java.util.Set;
import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.WizzFinancialRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.WizzFinIntegrationService;




@Path("/")
public class WizzFinIntegrationServicesRESTImpl {
	
	@POST
	@Path("/wizz/authentication")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response authentication(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in authentication Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing authentication tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting authentication tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.authentication(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
		
	}
	
	
	@POST
	@Path("/wizz/createIndividualCustomer")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createIndividualCustomer(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in createIndividualCustomer Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing createIndividualCustomer tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting createIndividualCustomer tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.createIndividualCustomer(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
		
	}
	
	
	@POST
	@Path("/wizz/addCustomerAddress")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addCustomerAddress(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in addCustomerAddress Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing addCustomerAddress tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting addCustomerAddress tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.addCustomerAddress(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
		
	}

	
	@DELETE
	@Path("/wizz/deleteCustomerAddress")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteCustomerAddress(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in deleteCustomerAddress Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing deleteCustomerAddress tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting deleteCustomerAddress tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.deleteCustomerAddress(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wizz/addCustomerPhone")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addCustomerPhone(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in addCustomerPhone Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing addCustomerPhone tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting addCustomerPhone tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.addCustomerPhone(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@DELETE
	@Path("/wizz/deleteCustomerPhone")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteCustomerPhone(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in deleteCustomerPhone Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing deleteCustomerPhone tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting deleteCustomerPhone tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.deleteCustomerPhone(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wizz/addCustomerIdentityDocument")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addCustomerIdentityDocument(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in addCustomerIdentityDocument Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing addCustomerIdentityDocument tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting addCustomerIdentityDocument tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.addCustomerIdentityDocument(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wizz/updateIndividualCustomer")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateIndividualCustomer(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in updateIndividualCustomer Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing updateIndividualCustomer tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting updateIndividualCustomer tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.updateIndividualCustomer(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wizz/addBeneficiaryIndividual")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addBeneficiaryIndividual(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in addBeneficiaryIndividual Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing addBeneficiaryIndividual tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting addBeneficiaryIndividual tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.addBeneficiaryIndividual(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@GET
	@Path("/wizz/getCustomerStatusReasons")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCustomerStatusReasons(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in getCustomerStatusReasons Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing getCustomerStatusReasons tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting getCustomerStatusReasons tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.getCustomerStatusReasons(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wizz/addBankAccount")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addBankAccount(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in addBankAccount Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing addBankAccount tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting addBankAccount tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.addBankAccount(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	
	@DELETE
	@Path("/wizz/deleteBankAccount")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteBankAccount(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in deleteBankAccount Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing deleteBankAccount tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting deleteBankAccount tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.deleteBankAccount(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	
	@POST
	@Path("/wizz/validateBankAccount")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateBankAccount(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in validateBankAccount Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing validateBankAccount tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting validateBankAccount tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.validateBankAccount(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wizz/createQuote")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createQuote(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in createQuote Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing createQuote tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting createQuote tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.createQuote(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	
	@POST
	@Path("/wizz/addNewTransferWithFundingPayment")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addNewTransferWithFundingPayment(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in addNewTransferWithFundingPayment Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing addNewTransferWithFundingPayment tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting addNewTransferWithFundingPayment tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.addNewTransferWithFundingPayment(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@GET
	@Path("/wizz/getPaymentDetails")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPaymentDetails(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in getPaymentDetails Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing getPaymentDetails tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting getPaymentDetails tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.getPaymentDetails(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	
	@POST
	@Path("/wizz/cancelPayment")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response cancelPayment(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in cancelPayment Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing cancelPayment tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting cancelPayment tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.cancelPayment(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@GET
	@Path("/wizz/downloadPaymentReceipt")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response downloadPaymentReceipt(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in downloadPaymentReceipt Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing downloadPaymentReceipt tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting downloadPaymentReceipt tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.downloadPaymentReceipt(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wizz/addNewFile")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addNewFile(@Valid WizzFinancialRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WizzFinancialRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<WizzFinancialRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in downloadPaymentReceipt Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing downloadPaymentReceipt tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting downloadPaymentReceipt tranferRequest : " + remitAPIReqDTO, "WizzFinIntegrationServicesRESTImpl.java", "WizzFinIntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					WizzFinIntegrationService wizzService = new WizzFinIntegrationService();
					remitAPIResDTO = wizzService.addNewFile(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
		
	}
	
}


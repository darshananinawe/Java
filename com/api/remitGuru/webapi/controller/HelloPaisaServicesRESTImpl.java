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
import com.api.remitGuru.webapi.entity.HelloPaisaRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.HelloPaisaService;

@Path("/")
public class HelloPaisaServicesRESTImpl {
	
	@POST
	@Path("/helloPaisa/postTransaction")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response postTransaction(@Valid HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<HelloPaisaRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<HelloPaisaRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in postTransaction Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing postTransaction tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting postTransaction tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					HelloPaisaService helloPaisaService = new HelloPaisaService();
					remitAPIResDTO = helloPaisaService.createTransaction(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/helloPaisa/checkStatus")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkStatus(@Valid HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<HelloPaisaRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<HelloPaisaRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in checkStatus Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing checkStatus tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting checkStatus tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					HelloPaisaService helloPaisaService = new HelloPaisaService();
					remitAPIResDTO = helloPaisaService.checkStatus(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/helloPaisa/checkAgentBalance")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkAgentBalance(@Valid HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<HelloPaisaRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<HelloPaisaRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in checkAgentBalance Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing checkAgentBalance tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting checkAgentBalance tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					HelloPaisaService helloPaisaService = new HelloPaisaService();
					remitAPIResDTO = helloPaisaService.checkAgentBalance(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@GET
	@Path("/helloPaisa/getAgentRates")
	@PermitAll   
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAgentRates(@Valid HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<HelloPaisaRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			String errorMessage = "";
			for (ConstraintViolation<HelloPaisaRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in getAgentRates Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;
		}
		
		// ****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;

				try {
					insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("2081 Error in Processing getAgentRates tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (insertResult == -1) {
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorCode("2083");
					remitAPIResDTO.setErrorMessage("Logging request information Fail");
					Logger.log("2083 Error in inserting getAgentRates tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
				} else {
					remitAPIReqDTO.setRemitRequestId("" + insertResult);
				}
				// ****************** Store Data in Request Table ******************

				if (null == remitAPIResDTO.getErrorCode()) {
					HelloPaisaService helloPaisaService = new HelloPaisaService();
					remitAPIResDTO = helloPaisaService.getAgentRates(remitAPIReqDTO);
				}
				return Response.status(200).entity(remitAPIResDTO).build();
	}
	  
	 
	    @GET
		@Path("/helloPaisa/getAgentRatesV3")
		@PermitAll   
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response getAgentRatesV3(@Valid HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		
			RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<HelloPaisaRequestDTO>> violations = validator.validate(remitAPIReqDTO);
			if (!violations.isEmpty()) {
				String errorMessage = "";
				for (ConstraintViolation<HelloPaisaRequestDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2073");
				remitAPIResDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in getAgentRatesV3 Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

				return null;
			}
			
			// ****************** Store Data in Request Table ******************
					APIAuditManager apiAuditManager = new APIAuditManager();
					int insertResult = -1;

					try {
						insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
					} catch (Throwable t) {
						insertResult = -1;
						Logger.log("2081 Error in Processing getAgentRatesV3 tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}

					if (insertResult == -1) {
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorCode("2083");
						remitAPIResDTO.setErrorMessage("Logging request information Fail");
						Logger.log("2083 Error in inserting getAgentRatesV3 tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
					} else {
						remitAPIReqDTO.setRemitRequestId("" + insertResult);
					}
					// ****************** Store Data in Request Table ******************

					if (null == remitAPIResDTO.getErrorCode()) {
						HelloPaisaService helloPaisaService = new HelloPaisaService();
						remitAPIResDTO = helloPaisaService.getAgentRatesV3(remitAPIReqDTO);
					}
					return Response.status(200).entity(remitAPIResDTO).build();
		}
	 
	    @GET
		@Path("/helloPaisa/getAgentBanks")
		@PermitAll   
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response getAgentBanks(@Valid HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		
			RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<HelloPaisaRequestDTO>> violations = validator.validate(remitAPIReqDTO);
			if (!violations.isEmpty()) {
				String errorMessage = "";
				for (ConstraintViolation<HelloPaisaRequestDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2073");
				remitAPIResDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in getAgentBanks Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

				return null;
			}
			
			// ****************** Store Data in Request Table ******************
					APIAuditManager apiAuditManager = new APIAuditManager();
					int insertResult = -1;

					try {
						insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
					} catch (Throwable t) {
						insertResult = -1;
						Logger.log("2081 Error in Processing getAgentBanks tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}

					if (insertResult == -1) {
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorCode("2083");
						remitAPIResDTO.setErrorMessage("Logging request information Fail");
						Logger.log("2083 Error in inserting getAgentBanks tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
					} else {
						remitAPIReqDTO.setRemitRequestId("" + insertResult);
					}
					// ****************** Store Data in Request Table ******************

					if (null == remitAPIResDTO.getErrorCode()) {
						HelloPaisaService helloPaisaService = new HelloPaisaService();
						remitAPIResDTO = helloPaisaService.getAgentBanks(remitAPIReqDTO);
					}
					return Response.status(200).entity(remitAPIResDTO).build();
		}
	 
	    @POST
		@Path("/helloPaisa/getQuote")
		@PermitAll   
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response getQuote(@Valid HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		
			RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<HelloPaisaRequestDTO>> violations = validator.validate(remitAPIReqDTO);
			if (!violations.isEmpty()) {
				String errorMessage = "";
				for (ConstraintViolation<HelloPaisaRequestDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2073");
				remitAPIResDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in getQuote Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

				return null;
			}
			
			// ****************** Store Data in Request Table ******************
					APIAuditManager apiAuditManager = new APIAuditManager();
					int insertResult = -1;

					try {
						insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
					} catch (Throwable t) {
						insertResult = -1;
						Logger.log("2081 Error in Processing getQuote tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}

					if (insertResult == -1) {
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorCode("2083");
						remitAPIResDTO.setErrorMessage("Logging request information Fail");
						Logger.log("2083 Error in inserting getQuote tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
					} else {
						remitAPIReqDTO.setRemitRequestId("" + insertResult);
					}
					// ****************** Store Data in Request Table ******************

					if (null == remitAPIResDTO.getErrorCode()) {
						HelloPaisaService helloPaisaService = new HelloPaisaService();
						remitAPIResDTO = helloPaisaService.getQuote(remitAPIReqDTO);
					}
					return Response.status(200).entity(remitAPIResDTO).build();
		}
	    
	    @POST
		@Path("/helloPaisa/confirmQuote")
		@PermitAll   
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response confirmQuote(@Valid HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		
			RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<HelloPaisaRequestDTO>> violations = validator.validate(remitAPIReqDTO);
			if (!violations.isEmpty()) {
				String errorMessage = "";
				for (ConstraintViolation<HelloPaisaRequestDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2073");
				remitAPIResDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in confirmQuote Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

				return null;
			}
			
			// ****************** Store Data in Request Table ******************
					APIAuditManager apiAuditManager = new APIAuditManager();
					int insertResult = -1;

					try {
						insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
					} catch (Throwable t) {
						insertResult = -1;
						Logger.log("2081 Error in Processing confirmQuote tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}

					if (insertResult == -1) {
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorCode("2083");
						remitAPIResDTO.setErrorMessage("Logging request information Fail");
						Logger.log("2083 Error in inserting confirmQuote tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
					} else {
						remitAPIReqDTO.setRemitRequestId("" + insertResult);
					}
					// ****************** Store Data in Request Table ******************

					if (null == remitAPIResDTO.getErrorCode()) {
						HelloPaisaService helloPaisaService = new HelloPaisaService();
						remitAPIResDTO = helloPaisaService.confirmQuote(remitAPIReqDTO);
					}
					return Response.status(200).entity(remitAPIResDTO).build();
		}
	    
	    @POST
		@Path("/helloPaisa/cancelQuote")
		@PermitAll   
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response cancelQuote(@Valid HelloPaisaRequestDTO remitAPIReqDTO) throws Throwable {
		
			RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<HelloPaisaRequestDTO>> violations = validator.validate(remitAPIReqDTO);
			if (!violations.isEmpty()) {
				String errorMessage = "";
				for (ConstraintViolation<HelloPaisaRequestDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2073");
				remitAPIResDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in cancelQuote Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

				return null;
			}
			
			// ****************** Store Data in Request Table ******************
					APIAuditManager apiAuditManager = new APIAuditManager();
					int insertResult = -1;

					try {
						insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
					} catch (Throwable t) {
						insertResult = -1;
						Logger.log("2081 Error in Processing cancelQuote tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}

					if (insertResult == -1) {
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorCode("2083");
						remitAPIResDTO.setErrorMessage("Logging request information Fail");
						Logger.log("2083 Error in inserting cancelQuote tranferRequest : " + remitAPIReqDTO, "HelloPaisaServicesRESTImpl.java", "HelloPaisaServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
					} else {
						remitAPIReqDTO.setRemitRequestId("" + insertResult);
					}
					// ****************** Store Data in Request Table ******************

					if (null == remitAPIResDTO.getErrorCode()) {
						HelloPaisaService helloPaisaService = new HelloPaisaService();
						remitAPIResDTO = helloPaisaService.cancelQuote(remitAPIReqDTO);
					}
					return Response.status(200).entity(remitAPIResDTO).build();
		}
	
}

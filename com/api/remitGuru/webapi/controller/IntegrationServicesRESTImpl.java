package com.api.remitGuru.webapi.controller;

import static javax.ws.rs.core.Response.ok;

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
import com.api.remitGuru.webapi.entity.IntegrationsRequestDTO;
import com.api.remitGuru.webapi.entity.LoginRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.SenderAccountAddRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.IntegrationService;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;

@Path("/")
public class IntegrationServicesRESTImpl 
{
	@POST
	@Path("/wise/webhook-subscriptions")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createWebhookSubscriptions(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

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

			Logger.log("2073 Error in createWebhookSubscriptions Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing createWebhookSubscriptions tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting createWebhookSubscriptions tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.createWebhookSubscriptions(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/webhook/kyc-reviews-state-change")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response getKycReviewStateChange(String Data) throws Throwable
	{	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		if ("".equals(Data == null ? "" : Data)) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		Logger.log("\n Data : " + Data, "IntegrationServicesRESTImpl.java", "webhook_KycReviewStateChange_cntrl", null, Logger.INFO);
		
		if(!"".equals(Data))
		{
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.getKycReviewStateChange(Data);			
		}
		
		return ok().entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/get-kyc_review_id")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response get_kyc_review_id(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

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

			Logger.log("2073 Error in get_kyc_review_id Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing get_kyc_review_id tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting get_kyc_review_id tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.get_kyc_review_id(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/kyc-reviews")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseKycReviews(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();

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

			Logger.log("2073 Error in wiseKycReviews Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing wiseKycReviews tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting wiseKycReviews tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.wiseKycReviews(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	
	@POST
	@Path("/wise/webhook-notification")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getWebhookNotification(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();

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

			Logger.log("2073 Error in getWebhookNotification Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing getWebhookNotification tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting getWebhookNotification tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.getWebhookNotification(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/update-kyc-count")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateKycCount(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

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

			Logger.log("2073 Error in updateKycCount Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing updateKycCount tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting updateKycCount tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.updateKycCount(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/webhook/transfers-state-change")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response transferStateChange(String Data) throws Throwable
	{	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		if ("".equals(Data == null ? "" : Data)) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		Logger.log("\n Data : " + Data, "IntegrationServicesRESTImpl.java", "webhook_transferStateChange_cntrl", null, Logger.INFO);
		
		if(!"".equals(Data))
		{
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.transferStateChange(Data,"");			
		}
		
		return ok().entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/wise/refund-accounts")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response refundAccounts(@Valid SenderAccountAddRequestDTO remitAPIReqDTO) throws Throwable {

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

			Logger.log("2073 Error in refunfAccounts Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing refunfAccounts tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting refunfAccounts tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.refundAccounts(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/webhook/transfer-suspension")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response transferSuspension(String Data) throws Throwable
	{	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		if ("".equals(Data == null ? "" : Data)) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		Logger.log("\n Data : " + Data, "IntegrationServicesRESTImpl.java", "webhook_transferSuspension_cntrl", null, Logger.INFO);
		
		if(!"".equals(Data))
		{
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.transferSuspension(Data);			
		}
		
		return ok().entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/rate-confirmation-list")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response rateConfirmationList(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();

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

			Logger.log("2073 Error in rateConfirmationList Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing rateConfirmationList tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting rateConfirmationList tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.rateConfirmationList(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/rate-confirmation-decision")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response rateConfirmationDecision(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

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

			Logger.log("2073 Error in rateConfirmationDecision Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing rateConfirmationDecision tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting rateConfirmationDecision tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.rateConfirmationDecision(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/list-application-webhook-subscription")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response listAppWebhookSubscriptions(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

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

			Logger.log("2073 Error in listAppWebhookSubscriptions Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing listAppWebhookSubscriptions tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting listAppWebhookSubscriptions tranferRequest : " + remitAPIReqDTO, "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.listApplicationWebhookSubscriptions(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/webhookSubscriptions-delete")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deletSubscription(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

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

			 Logger.log("2073 Error in deleteWebhookSubscriptions validation: " + remitAPIReqDTO
			            + "errorMessage: " + errorMessage, "IntegrationServicesRESTImpl.java",
			            "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			 return Response.status(200).entity(remitAPIResDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			  Logger.log("2081 Error in processing deleteWebhookSubscriptions request: " + remitAPIReqDTO,
			            "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			 Logger.log("2083 Error in logging deleteWebhookSubscriptions request: " + remitAPIReqDTO,
			            "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.deletWebhookSubscriptions(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/wise/download-receipt")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response downloadReceipt(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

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

			 Logger.log("2073 Error in deleteWebhookSubscriptions validation: " + remitAPIReqDTO
			            + "errorMessage: " + errorMessage, "IntegrationServicesRESTImpl.java",
			            "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			  Logger.log("2081 Error in processing downloadReceipt request: " + remitAPIReqDTO,
			            "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			 Logger.log("2083 Error in logging downloadReceipt request: " + remitAPIReqDTO,
			            "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.downloadReceipt(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/webhook/transfer-payout-failure")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response transferPayoutFailure(String Data) throws Throwable
	{	
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		if ("".equals(Data == null ? "" : Data)) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		Logger.log("\n Data : " + Data, "IntegrationServicesRESTImpl.java", "webhook_transferPayoutFailure_cntrl", null, Logger.INFO);
		
		if(!"".equals(Data))
		{
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.transferPayoutFailure(Data);			
		}
		
		return ok().entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/invoices-bankingPartner")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response invoicesBankingpartner(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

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

			 Logger.log("2073 Error in invoicesBankingpartner validation: " + remitAPIReqDTO
			            + "errorMessage: " + errorMessage, "IntegrationServicesRESTImpl.java",
			            "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			  Logger.log("2081 Error in processing invoicesBankingpartner request: " + remitAPIReqDTO,
			            "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			 Logger.log("2083 Error in logging invoicesBankingpartner request: " + remitAPIReqDTO,
			            "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.invoicesBankingpartner(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/wise/delivery-estimates")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deliveryEstimates(@Valid IntegrationsRequestDTO remitAPIReqDTO) throws Throwable {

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

			 Logger.log("2073 Error in invoicesBankingpartner validation: " + remitAPIReqDTO
			            + "errorMessage: " + errorMessage, "IntegrationServicesRESTImpl.java",
			            "IntegrationServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			  Logger.log("2081 Error in processing invoicesBankingpartner request: " + remitAPIReqDTO,
			            "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			 Logger.log("2083 Error in logging invoicesBankingpartner request: " + remitAPIReqDTO,
			            "IntegrationServicesRESTImpl.java", "IntegrationServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			IntegrationService intgObj = new IntegrationService();
			remitAPIResDTO = intgObj.deliveryEstimates(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/usr/ifr/netbanking-login")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response netbankingLogininIFR(@Valid LoginRequestDTO loginReqDto ) throws Throwable {
		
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
			
			Logger.log("2073 Error in Server Side Validation : netbankingLogininIFR : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing netbankingLogininIFR tranferRequest : " + loginReqDto, "IntegrationServicesRESTImpl.jsp", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting netbankingLogininIFR tranferRequest : " + loginReqDto, "IntegrationServicesRESTImpl.jsp", "IntegrationServicesRESTImpl", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			IntegrationService intgObj = new IntegrationService();
			remitAPIRespDTO = intgObj.netbankingLogininIFR(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/ifr/get-customer-acc-by-cif")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCustomerAccByCif(@Valid LoginRequestDTO loginReqDto) throws Throwable {
		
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
			
			Logger.log("2073 Error in Server Side Validation : getCustomerAccByCif : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "IntegrationServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing getCustomerAccByCif tranferRequest : " + loginReqDto, "IntegrationServicesRESTImpl.jsp", "IntegrationServicesRESTImpl", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting getCustomerAccByCif tranferRequest : " + loginReqDto, "IntegrationServicesRESTImpl.jsp", "IntegrationServicesRESTImpl", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			IntegrationService intgObj = new IntegrationService();
			remitAPIRespDTO = intgObj.getCustomerAccByCif(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
}

package com.api.remitGuru.webapi.controller;

import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.web.controller.FrontController;
import com.api.remitGuru.webapi.entity.ApiDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.CanadaPostRequestDTO;
import com.api.remitGuru.webapi.entity.ExperianRequestDTO;
import com.api.remitGuru.webapi.entity.ExperianVerificationResponseDTO;
import com.api.remitGuru.webapi.entity.NetVerifyInitiateRequestDTO;
import com.api.remitGuru.webapi.entity.NetVerifyInitiateResponseDTO;
import com.api.remitGuru.webapi.entity.NetVerifyRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RoyalMailRequestDTO;
import com.api.remitGuru.webapi.entity.ShiuftiProOnSiteRequestDTO;
import com.api.remitGuru.webapi.entity.ShuftiProOffSiteRequestDTO;
import com.api.remitGuru.webapi.entity.ShuftiProRequestDTO;
import com.api.remitGuru.webapi.entity.ShuftiProResponseDTO;
import com.api.remitGuru.webapi.entity.SofotDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.TUVerificationResponseDTO;
import com.api.remitGuru.webapi.entity.TouchIdRequestDTO;
import com.api.remitGuru.webapi.entity.TouchIdResponseDTO;
import com.api.remitGuru.webapi.entity.TransUnionRequestDTO;
import com.api.remitGuru.webapi.entity.TransUnionResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataListRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.UserDocDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.UserDocDetailsResponseDTO;
import com.api.remitGuru.webapi.entity.UserDocUploadDTO;
import com.api.remitGuru.webapi.entity.UserDocUploadResponseDTO;
import com.api.remitGuru.webapi.entity.UserDocUploadTxnRequestDTO;
import com.api.remitGuru.webapi.entity.UserRiskCalcResponseDTO;
import com.api.remitGuru.webapi.entity.UserRiskQuestainaireRequestDTO;
import com.api.remitGuru.webapi.entity.UserVerificationDataResponseDTO;
import com.api.remitGuru.webapi.entity.ViAmericaRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaUploadDocRequestDTO;
import com.api.remitGuru.webapi.entity.WiseIntegrationRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.User;
import com.api.remitGuru.webapi.service.Verifications;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;

//@io.swagger.annotations.Api(value = "Verification Service APIs")
@Path("/")
public class RemitVerificationServicesRESTImpl {
	
	@POST
	@Path("/verification/netverify-initiate")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response netverifyInitiate(@Valid NetVerifyInitiateRequestDTO netverifyRequestDto) throws Throwable {
		
		NetVerifyInitiateResponseDTO remitAPIRespDTO = new NetVerifyInitiateResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<NetVerifyInitiateRequestDTO>> violations = validator.validate(netverifyRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<NetVerifyInitiateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : netverify-initiate : " + netverifyRequestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, netverifyRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(netverifyRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + netverifyRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, netverifyRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + netverifyRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, netverifyRequestDto.getGroupId());
		}
		else
		{
			netverifyRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.netverifyInitiate(netverifyRequestDto);	
		}		
		//****************** Process Request ******************************		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/netverify-authentication-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response netVerityAuthenticationResponse(@Valid NetVerifyRequestDTO netVerifyReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<NetVerifyRequestDTO>> violations = validator.validate(netVerifyReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<NetVerifyRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + netVerifyReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, netVerifyReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(netVerifyReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + netVerifyReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, netVerifyReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + netVerifyReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, netVerifyReqDto.getGroupId());
		}
		else
		{
			netVerifyReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateNetVerifyAuthResponse(netVerifyReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/netverify-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateNetVerifyResponse(@Valid NetVerifyRequestDTO netVerifyReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<NetVerifyRequestDTO>> violations = validator.validate(netVerifyReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<NetVerifyRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + netVerifyReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, netVerifyReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(netVerifyReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + netVerifyReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, netVerifyReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + netVerifyReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, netVerifyReqDto.getGroupId());
		}
		else
		{
			netVerifyReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateNetVerifyResponse(netVerifyReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("{groupId}/verification/netverify-callback-response")
	@RemitAPIAudit
	@PermitAll
	@NoEncryption
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateGroupNetVerifyCallBackResponse(@PathParam("groupId") String groupId,@Valid NetVerifyRequestDTO netVerifyReqDto) throws Throwable {
		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		return updateNetVerifyCallBackResponse(netVerifyReqDto);
	}
	
	@POST
	@Path("/verification/netverify-callback-response")
	@RemitAPIAudit
	@PermitAll
	@NoEncryption
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateNetVerifyCallBackResponse(@Valid NetVerifyRequestDTO netVerifyReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<NetVerifyRequestDTO>> violations = validator.validate(netVerifyReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<NetVerifyRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + netVerifyReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, netVerifyReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(netVerifyReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + netVerifyReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, netVerifyReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + netVerifyReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, netVerifyReqDto.getGroupId());
		}
		else
		{
			netVerifyReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateNetVerifyCallBackResponse(netVerifyReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/verification/verify-user-transunion")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verityUserWithTransUnion(@Valid TransUnionRequestDTO remitAPIReqDto) throws Throwable {
		
		TUVerificationResponseDTO tuAPIRespDTO = new TUVerificationResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransUnionRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransUnionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			tuAPIRespDTO.setStatus("F");
			tuAPIRespDTO.setErrorCode("2073");
			tuAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			tuAPIRespDTO.setStatus("F");
			tuAPIRespDTO.setErrorCode("2083");
			tuAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == tuAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			tuAPIRespDTO = vrfs.verifyUserWithTransUnion(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(tuAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/verify-user-experian")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyUserWithExperian(@Valid RemitAPIRequestDTO remitAPIReqDto) throws Throwable {
		
		ExperianVerificationResponseDTO experianAPIRespDTO = new ExperianVerificationResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			experianAPIRespDTO.setStatus("F");
			experianAPIRespDTO.setErrorCode("2073");
			experianAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			experianAPIRespDTO.setStatus("F");
			experianAPIRespDTO.setErrorCode("2083");
			experianAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == experianAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			experianAPIRespDTO = vrfs.verifyUserWithExperian(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(experianAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/royalmail-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateRoyalMailResponse(@Valid RoyalMailRequestDTO royalMailAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RoyalMailRequestDTO>> violations = validator.validate(royalMailAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RoyalMailRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + royalMailAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, royalMailAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(royalMailAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + royalMailAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, royalMailAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + royalMailAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, royalMailAPIReqDto.getGroupId());
		}
		else
		{
			royalMailAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateRoyalMailResponse(royalMailAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/canadapost-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateCanadaPostResponse(@Valid CanadaPostRequestDTO canadaPostAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CanadaPostRequestDTO>> violations = validator.validate(canadaPostAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CanadaPostRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : canadapost-response : " + canadaPostAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, canadaPostAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(canadaPostAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + canadaPostAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, canadaPostAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + canadaPostAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, canadaPostAPIReqDto.getGroupId());
		}
		else
		{
			canadaPostAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateCanadaPostResponse(canadaPostAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/get-user-verification-data")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderDetails(@Valid RemitAPIRequestDTO remitAPIReqDto ) {
		
		UserVerificationDataResponseDTO userVeriDataRespDTO = new UserVerificationDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userVeriDataRespDTO.setStatus("F");
			userVeriDataRespDTO.setErrorCode("2073");
			userVeriDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userVeriDataRespDTO.setStatus("F");
			userVeriDataRespDTO.setErrorCode("2083");
			userVeriDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userVeriDataRespDTO.getErrorCode())
		{
			User usr = new User();
			userVeriDataRespDTO = usr.selectUserDataSender(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(userVeriDataRespDTO).build();	
	}
	
	@POST
	@Path("/verification/verify-user-shuftipro")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyUserShuftiPro(@Valid ShiuftiProOnSiteRequestDTO requestDto) throws Throwable {
		
		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ShiuftiProOnSiteRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ShiuftiProOnSiteRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : verify-user-shuftipro : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.verifyUserShuftiPro(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/verification/shufti-pro-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response shuftiProResponse(@Valid ShuftiProRequestDTO requestDto) throws Throwable {
		
		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ShuftiProRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ShuftiProRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-onsite : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.shuftiProResponse(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/transunion-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateTransUnionResponse(@Valid TransUnionRequestDTO tuReqDto) throws Throwable {
		
		TransUnionResponseDTO remitAPIRespDTO = new TransUnionResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransUnionRequestDTO>> violations = validator.validate(tuReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransUnionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + tuReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, tuReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(tuReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + tuReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, tuReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + tuReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, tuReqDto.getGroupId());
		}
		else
		{
			tuReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateTransUnionResponse(tuReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/experian-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateExperianResponse(@Valid ExperianRequestDTO experianReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ExperianRequestDTO>> violations = validator.validate(experianReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ExperianRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + experianReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, experianReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(experianReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + experianReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, experianReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + experianReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, experianReqDto.getGroupId());
		}
		else
		{
			experianReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateExperianResponse(experianReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("{groupId}/verification/shufti-pro-callback-response")
	@PermitAll
	@NoEncryption
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateGroupShuftiProCallBackResponse(@PathParam("groupId") String groupId,@Valid ShiuftiProOnSiteRequestDTO requestDto) throws Throwable {
		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		return updateShuftiProCallBackResponse(requestDto);
	}
	
	
	@POST
	@Path("/verification/shufti-pro-callback-response")
	@PermitAll
	@NoEncryption
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateShuftiProCallBackResponse(@Valid ShiuftiProOnSiteRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ShiuftiProOnSiteRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ShiuftiProOnSiteRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shuftipro-callback-response : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitVerificationServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateShuftiProCallBackResponse(requestDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/shufti-pro-basic-response")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateShuftiProBasicResponse(@Valid ShuftiProRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ShuftiProRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ShuftiProRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-basic-response : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitVerificationServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateShuftiProBasicResponse(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/shufti-pro-offsite")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response shuftiProOffSite(@Valid ShuftiProOffSiteRequestDTO requestDto) throws Throwable {
		
		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ShuftiProOffSiteRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ShuftiProOffSiteRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-offsite : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.shuftiProOffSite(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/verification/shufti-pro-status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response shuftiProStatus(@Valid ShuftiProOffSiteRequestDTO requestDto) throws Throwable {
		
		ShuftiProResponseDTO remitAPIRespDTO = new ShuftiProResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ShuftiProOffSiteRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ShuftiProOffSiteRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-status : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.shuftiProStatus(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/verification/api-ac-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAPICredentials(@Valid ApiDetailsRequestDTO requestDto) throws Throwable {
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ApiDetailsRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ApiDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : api-ac-details : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.getAPICredentials(requestDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/user-risk-calculation")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response userRiskCalculate(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable {
		
		UserRiskCalcResponseDTO userRiskCalaRespDTO = new UserRiskCalcResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userRiskCalaRespDTO.setStatus("F");
			userRiskCalaRespDTO.setErrorCode("2073");
			userRiskCalaRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userRiskCalaRespDTO.setStatus("F");
			userRiskCalaRespDTO.setErrorCode("2083");
			userRiskCalaRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userRiskCalaRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			userRiskCalaRespDTO = vrfs.userRiskCalculate(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(userRiskCalaRespDTO).build();	
	}
	
	
	@POST
	@Path("/verification/user-risk-questionnaire")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response userRiskQuestionnaire(@Valid UserRiskQuestainaireRequestDTO remitAPIReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.userRiskQuestionnaire(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/verification/user-doc-upload")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response userDocUpload(@Valid UserDocUploadDTO requestDto) throws Throwable {
		
		UserDocUploadResponseDTO remitAPIRespDTO = new UserDocUploadResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocUploadDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDocUploadDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : user-doc-upload : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.userDocUplaod(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@PermitAll
	@Path("/verification/recv-doc-upload")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response recvDocUpload(@Valid UserDocUploadDTO requestDto, @Context HttpServletRequest httpServletRequest) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocUploadDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDocUploadDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : recv-doc-upload : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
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
			FrontController FCContrl = new FrontController();
			String ipAddress = FCContrl.getIpAddr(httpServletRequest);
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.recvDocUplaod(requestDto, ipAddress);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/user-doc-upload-hdfc")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response userDocUploadForHDFCRegistration(@Valid UserDocUploadDTO requestDto) throws Throwable {
		Logger.log("/verification/user-doc-upload-hdfc : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.INFO, requestDto.getGroupId());
		return userDocUpload(requestDto);
	}	
	
	@POST
	@Path("/verification/update-touch-id")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateTouchId(@Valid TouchIdRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TouchIdRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TouchIdRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-status : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateTouchId(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/update-face-id")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateFaceId(@Valid TouchIdRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TouchIdRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TouchIdRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-status : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateFaceId(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/verification/get-touch-face-id-mpin")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTouchAndFaceId(@Valid RemitAPIRequestDTO requestDto) throws Throwable {
		
		TouchIdResponseDTO remitAPIRespDTO = new TouchIdResponseDTO();		
		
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
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-status : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.getTouchAndFaceId(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/user-doc-upload-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserDocUploadList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO userDocListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2073");
			userDocListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : birth-place-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2083");
			userDocListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDocListRespDTO.getErrorCode())
		{
			Verifications verify = new Verifications();
			userDocListRespDTO = verify.getUserDocUploadLists(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(userDocListRespDTO).build();
	}
	
	@POST
	@Path("/verification/recv-user-doc-upload-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRecvUserDocUploadList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO userDocListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2073");
			userDocListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : birth-place-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2083");
			userDocListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDocListRespDTO.getErrorCode())
		{
			Verifications verify = new Verifications();
			userDocListRespDTO = verify.getRecvUserDocUploadLists(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(userDocListRespDTO).build();
	}
	
	@POST
	@Path("/usr/get-document-repository-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDocumentRepositoryList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO userDocListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2073");
			userDocListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2083");
			userDocListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDocListRespDTO.getErrorCode())
		{
			Verifications verify = new Verifications();
			userDocListRespDTO = verify.getDocumentRepositoryList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(userDocListRespDTO).build();
	}
	
	@POST
	@Path("/verification/user-doc-upload-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response UserDocDetails(@Valid UserDocDetailsRequestDTO requestDto) throws Throwable {
		
		UserDocDetailsResponseDTO remitAPIRespDTO = new UserDocDetailsResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocDetailsRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDocDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-status : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.userDocUploadDetails(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@PermitAll
	@Path("/verification/pre-user-doc-upload-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response preUserDocDetails(@Valid UserDocDetailsRequestDTO requestDto) throws Throwable {
		
		UserDocDetailsResponseDTO remitAPIRespDTO = new UserDocDetailsResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocDetailsRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDocDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-status : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.preUserDocUploadDetails(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/corp-user-doc-upload")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response corpUserDocUpload(@Valid UserDocUploadDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocUploadDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDocUploadDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : user-doc-upload : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.userDocUplaod(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/user-doc-upload-via")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response userDocUpload(@Valid ViAmericaUploadDocRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaUploadDocRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaUploadDocRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : user-doc-upload-via : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.viaUserDocUplaod(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/verification/user-doc-details-by-type")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserDocDetailsUsingDocType(@Valid UserDocDetailsRequestDTO requestDto) throws Throwable {
		
		UserDocDetailsResponseDTO remitAPIRespDTO = new UserDocDetailsResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocDetailsRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDocDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-status : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.getUserDocDetailsUsingDocType(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/update-sofort-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateSofortDetails(@Valid SofotDetailsRequestDTO remitAPIReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateSofortDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/verification/invoice-doc-upload")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response invoiceDocUpload(@Valid UserDocUploadDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocUploadDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDocUploadDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : user-doc-upload : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.invoiceDocUplaod(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/invoice-doc-upload-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getInvoiceUserDocUploadList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO userDocListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2073");
			userDocListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : birth-place-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2083");
			userDocListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDocListRespDTO.getErrorCode())
		{
			Verifications verify = new Verifications();
			userDocListRespDTO = verify.getInvoiceDocUploadLists(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(userDocListRespDTO).build();
	}
	
	@POST
	@Path("/verification/update-txn-doc-detail")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateTxnDocumentData(@Valid UserDocUploadTxnRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocUploadTxnRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDocUploadTxnRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : shufti-pro-status : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.updateTxnDocumentData(requestDto);	
		}		
		//****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/verification/via-jumio-init")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viaJumioInit(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : via-jumio-init : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.viaJumioInit(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/verification/via-jumio-status")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viaJumioStatus(@Valid ViAmericaRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ViAmericaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : via-jumio-status : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.viaJumioStatus(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/user-doc-request")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserDocRequestList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO userDocListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2073");
			userDocListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : birth-place-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDocListRespDTO.setStatus("F");
			userDocListRespDTO.setErrorCode("2083");
			userDocListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDocListRespDTO.getErrorCode())
		{
			Verifications verify = new Verifications();
			userDocListRespDTO = verify.getUserDocRequestList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(userDocListRespDTO).build();
	}

	@POST
	@Path("/verification/wise-address-requirements")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseAddressRequirements(@Valid WiseIntegrationRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<WiseIntegrationRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<WiseIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : wise-address-requirements : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.wiseAddressRequirements(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/verification/user-kyc-redirect")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response userKycRedirect(@Valid NetVerifyInitiateRequestDTO netverifyRequestDto) throws Throwable {
		
		NetVerifyInitiateResponseDTO remitAPIRespDTO = new NetVerifyInitiateResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<NetVerifyInitiateRequestDTO>> violations = validator.validate(netverifyRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<NetVerifyInitiateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : user-kyc-redirect : " + netverifyRequestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, netverifyRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(netverifyRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + netverifyRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, netverifyRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + netverifyRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, netverifyRequestDto.getGroupId());
		}
		else
		{
			netverifyRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.userKycRedirect(netverifyRequestDto);	
		}		
		//****************** Process Request ******************************		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/verification/user-doc-send-mail")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response userDocSendMail(@Valid UserDocUploadDTO requestDto) throws Throwable {
		
		UserDocUploadResponseDTO remitAPIRespDTO = new UserDocUploadResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDocUploadDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDocUploadDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : user-doc-send-mail : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest userDocSendMail : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest userDocSendMail : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Verifications vrfs = new Verifications();
			remitAPIRespDTO = vrfs.userDocSendMail(requestDto);	
		}		
		//****************** Process Request ******************************
			
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
}

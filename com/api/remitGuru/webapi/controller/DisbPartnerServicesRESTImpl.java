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
import com.api.remitGuru.webapi.entity.DisbPartnerRequestDTO;
import com.api.remitGuru.webapi.entity.AlfaNowResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.DisbPartnerService;



//@io.swagger.annotations.Api(value = "Alfa Now Service APIs")
@Path("/")
public class DisbPartnerServicesRESTImpl {

	

	@POST
	@Path("/omneybusiness/get-rate-quote")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPayoutAgents(@Valid DisbPartnerRequestDTO requestDto) throws Throwable {
		
		String callerFileName = "DisbPartnerServicesRESTImpl";
		String logFileName = "DisbPartnerServicesRESTImpl";

		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();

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

			DisbPartnerService recv = new DisbPartnerService();
			responseDTO = recv.getQuoteDetails(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}
}

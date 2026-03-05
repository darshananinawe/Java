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
import com.api.remitGuru.webapi.entity.UPIRequestDTO;
import com.api.remitGuru.webapi.entity.UPIResponseDTO;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.UPIService;

//@io.swagger.annotations.Api(value = "UPI Service APIs")
@Path("/")
public class UPIIntegrationServicesRESTImpl {

	@POST
	@Path("/usr/upi/verify-vpa")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyVPA(@Valid UPIRequestDTO reqDto) throws Throwable {

		UPIResponseDTO recvDataRespDTO = new UPIResponseDTO();
		// String groupId = reqDto.getGroupId();
		String callerFileName = "UPIIntegrationServicesRESTImpl";
		String logFileName = "UPIIntegrationServices";

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UPIRequestDTO>> violations = validator.validate(reqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<UPIRequestDTO> violation : violations) {
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~"
						+ violation.getInvalidValue();
			}

			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2073");
			recvDataRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDto + "\nerrorMessage : "
					+ errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, reqDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(reqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDto, callerFileName, logFileName, t,
					Logger.CRITICAL, reqDto.getGroupId());
		}

		if (insertResult == -1) {
			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2083");
			recvDataRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + reqDto, callerFileName, logFileName, null,
					Logger.ERROR, reqDto.getGroupId());
		} else {
			reqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == recvDataRespDTO.getErrorCode()) {

			UPIService recv = new UPIService();
			recvDataRespDTO = recv.verifyVPA(reqDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(recvDataRespDTO).build();
	}
	
	@POST
	@Path("/usr/upi/verify-vpa-id")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyVPAUsingLastMilesAPI(@Valid UPIRequestDTO reqDto) throws Throwable {

		UPIResponseDTO recvDataRespDTO = new UPIResponseDTO();
		// String groupId = reqDto.getGroupId();
		String callerFileName = "UPIIntegrationServicesRESTImpl";
		String logFileName = "UPIIntegrationServices";

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UPIRequestDTO>> violations = validator.validate(reqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<UPIRequestDTO> violation : violations) {
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~"
						+ violation.getInvalidValue();
			}

			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2073");
			recvDataRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDto + "\nerrorMessage : "
					+ errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, reqDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(reqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDto, callerFileName, logFileName, t,
					Logger.CRITICAL, reqDto.getGroupId());
		}

		if (insertResult == -1) {
			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2083");
			recvDataRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + reqDto, callerFileName, logFileName, null,
					Logger.ERROR, reqDto.getGroupId());
		} else {
			reqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == recvDataRespDTO.getErrorCode()) {

			UPIService recv = new UPIService();
			recvDataRespDTO = recv.verifyVPAUsingLastMilesAPI(reqDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(recvDataRespDTO).build();
	}

}
